package vn.techstore;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;

/**
 * Offline batch importer for photos the operator has already sourced and reviewed.
 * Only an exact, existing SQL product code in the filename may be associated to a product.
 * A filename match is not evidence that the pictured product, rights or license are genuine.
 *
 * Supported names: SKU.jpg (main), SKU_1.png (main), SKU_2.jpg ... SKU_9.png (extra).
 * Files are validated and resized, stored as local assets/products/SKU[_N].jpg;
 * no SQL data, source originals or existing photos are changed.
 */
public final class BulkPhotoImport {
    private BulkPhotoImport() { }
    public record Outcome(int imported, int existing, int rejected, List<String> messages) { }
    private record Candidate(Path source, String sku, int sequence, Path destination) { }
    private static final long MAX_BYTES=14_000_000L;
    private static final long MAX_PIXELS=35_000_000L;

    private static String[] match(String filename, Collection<String> skus) {
        int dot=filename.lastIndexOf('.');
        if(dot<=0)return null;
        String ext=filename.substring(dot+1).toLowerCase(Locale.ROOT);
        if(!Set.of("jpg","jpeg","png").contains(ext))return null;
        String stem=filename.substring(0,dot);
        for(String sku:skus){
            if(!sku.matches("[A-Za-z0-9_-]{1,30}"))continue;
            if(stem.equalsIgnoreCase(sku))return new String[]{sku,"1"};
            String prefix=sku+"_";
            if(stem.regionMatches(true,0,prefix,0,prefix.length())){
                String tail=stem.substring(prefix.length());
                if(tail.matches("[1-9]"))return new String[]{sku,tail};
            }
        }
        return null;
    }

    public static Outcome importFolder(Path inbox,Path output,Collection<String> knownSkus,Consumer<String> progress) throws IOException {
        if(inbox==null||!Files.isDirectory(inbox)||Files.isSymbolicLink(inbox))
            throw new IOException("Thư mục nhập ảnh không tồn tại hoặc là liên kết tượng trưng.");
        if(output==null)throw new IOException("Thiếu thư mục lưu ảnh.");
        if(knownSkus==null||knownSkus.isEmpty())throw new IOException("Danh sách mã sản phẩm từ SQL Server đang trống.");
        List<String> allowed=knownSkus.stream().filter(Objects::nonNull).distinct()
            .sorted(Comparator.comparingInt(String::length).reversed()).toList();
        List<String> messages=new ArrayList<>();
        List<Path> inputs;
        try(var stream=Files.list(inbox)) {
            inputs=stream.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))
                    .filter(p->p.getFileName().toString().toLowerCase(Locale.ROOT).matches(".*\\.(jpg|jpeg|png)"))
                    .sorted(Comparator.comparing(p->p.getFileName().toString().toLowerCase(Locale.ROOT))).toList();
        }
        Map<Path,List<Candidate>> byTarget=new LinkedHashMap<>();
        int rejected=0,imported=0,existing=0;
        for(Path p:inputs){
            String filename=p.getFileName().toString();
            String[] matched=match(filename,allowed);
            if(matched==null){rejected++;messages.add("BỎ QUA "+filename+": tên file không khớp mã SP trong CSDL hoặc định dạng không hỗ trợ");continue;}
            int seq=Integer.parseInt(matched[1]);
            Path target=output.resolve(matched[0]+(seq==1?"":"_"+seq)+".jpg").normalize();
            if(!target.startsWith(output.toAbsolutePath().normalize()) && !target.startsWith(output.normalize())){
                rejected++;messages.add("TỪ CHỐI đường dẫn không hợp lệ: "+filename);continue;
            }
            byTarget.computeIfAbsent(target,k->new ArrayList<>()).add(new Candidate(p,matched[0],seq,target));
        }
        for(var entry:byTarget.entrySet()){
            List<Candidate> group=entry.getValue();
            if(group.size()>1){for(Candidate c:group){rejected++;messages.add("TRÙNG "+c.source.getFileName()+": nhiều file cùng chỉ tới "+c.destination.getFileName());}continue;}
            Candidate c=group.get(0);
            // Skip if an earlier JPG, JPEG or PNG exists; never silently overwrite.
            boolean exists=false;
            String prefix=c.sku+(c.sequence==1?"":"_"+c.sequence);
            for(String ext:List.of(".jpg",".jpeg",".png")){
                if(Files.exists(output.resolve(prefix+ext))) {exists=true;break;}
            }
            if(exists){existing++;messages.add("ĐÃ CÓ "+c.sku+" ảnh "+c.sequence+" — không ghi đè");continue;}
            try{
                if(Files.size(c.source)>MAX_BYTES)throw new IOException("file lớn hơn 14 MB");
                if(Files.isSymbolicLink(c.source))throw new IOException("không chấp nhận liên kết tượng trưng");
                BufferedImage photo=loadSafe(c.source);
                int max=Math.max(photo.getWidth(),photo.getHeight());
                double r=Math.min(1.0,1200.0/max);
                int w=Math.max(1,(int)Math.round(photo.getWidth()*r));
                int h=Math.max(1,(int)Math.round(photo.getHeight()*r));
                BufferedImage resized=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=resized.createGraphics();
                try{
                    g.setColor(Color.WHITE);g.fillRect(0,0,w,h);
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.drawImage(photo,0,0,w,h,null);
                }finally{g.dispose();}
                Files.createDirectories(output);
                Path tmp=Files.createTempFile(output,".photo-import-", ".jpg");
                try{
                    if(!ImageIO.write(resized,"jpg",tmp.toFile()))throw new IOException("không thể mã hóa JPEG");
                    // Never overwrite a concurrently imported image.
                    Files.move(tmp,c.destination);
                }finally{Files.deleteIfExists(tmp);}
                Path credit=c.destination.resolveSibling(c.destination.getFileName()+".origin.txt");
                Files.writeString(credit,"kind=manual\noriginal_filename="+c.source.getFileName()+"\n"
                    +"verified_model=false\nverified_license=false\n"
                    +"note=Operator must verify image model and rights before publishing.\n",
                    java.nio.charset.StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
                ProductImages.clearCache(c.sku);
                imported++;
                messages.add("NHẬP "+c.source.getFileName()+" → "+c.sku+(c.sequence==1?"":" (ảnh "+c.sequence+")"));
            }catch(Exception ex){rejected++;messages.add("LỖI "+c.source.getFileName()+": "+ex.getMessage());}
        }
        messages.add("HOÀN TẤT: mới "+imported+", đã có "+existing+", bỏ qua/lỗi "+rejected);
        if(progress!=null)messages.forEach(progress);
        return new Outcome(imported,existing,rejected,List.copyOf(messages));
    }

    /** Fail early (before SQL commit) for declared photos in product import. */
    static void validatePhoto(Path file)throws IOException{
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(file)||Files.size(file)>MAX_BYTES)
            throw new IOException("Ảnh không tồn tại, là symbolic link hoặc vượt giới hạn 14MB: "+file.getFileName());
        loadSafe(file);
    }
    private static BufferedImage loadSafe(Path file)throws IOException{
        try(ImageInputStream in=ImageIO.createImageInputStream(file.toFile())){
            if(in==null)throw new IOException("không đọc được file ảnh");
            Iterator<ImageReader> it=ImageIO.getImageReaders(in);
            if(!it.hasNext())throw new IOException("file không phải ảnh JPG/PNG hợp lệ");
            ImageReader reader=it.next();
            try{
                reader.setInput(in,true,true);
                int w=reader.getWidth(0),h=reader.getHeight(0);
                if(w<100||h<100||(long)w*h>MAX_PIXELS)throw new IOException("kích thước ảnh không hợp lệ");
                String decodedFormat=reader.getFormatName().toLowerCase(Locale.ROOT);
                String filename=file.getFileName().toString().toLowerCase(Locale.ROOT);
                if(filename.endsWith(".png")?!decodedFormat.equals("png"):!decodedFormat.equals("jpeg"))
                    throw new IOException("định dạng ảnh bên trong không trùng với đuôi file JPG/PNG");
                BufferedImage img=reader.read(0);
                if(img==null)throw new IOException("không thể giải mã ảnh");
                return img;
            }finally{reader.dispose();}
        }
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=3){System.err.println("Usage: BulkPhotoImport <incoming-folder> <assets/products-folder> <sku-list.txt>");System.exit(2);}
        List<String> known=Files.readAllLines(Path.of(args[2]));
        Outcome result=importFolder(Path.of(args[0]),Path.of(args[1]),known,System.out::println);
        System.out.println("QUAN TRỌNG: Tên file theo SKU không xác minh nội dung ảnh hoặc quyền sử dụng. Kiểm tra từng ảnh trước khi demo.");
        if(result.rejected()>0)System.exit(1);
    }
}

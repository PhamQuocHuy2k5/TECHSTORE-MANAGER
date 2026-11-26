package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.security.MessageDigest;
import java.security.DigestInputStream;
import java.security.NoSuchAlgorithmException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wikimedia Commons product photographs under the attribution/share-alike license.
 * Do NOT substitute a visually similar product for an SKU. Unverified product photos
 * are intentionally absent. Only images listed in the verified manifest download.
 *
 * Photographs are not bundled: run DOWNLOAD_REAL_IMAGES.bat on a networked PC,
 * or use the button in the Products page. Downloads are optional and never alter SQL.
 */
public final class ProductImages {
    public record Source(String sku, String product, String imageUrl,
                         String pageUrl, String author, String license, String note) { }
    private static final Map<String, Source> SOURCES;
    private static final Map<String, ImageIcon> THUMBNAILS = new ConcurrentHashMap<>();
    static {
        Map<String,Source> m=new LinkedHashMap<>();
        m.put("MOU001",new Source("MOU001","Logitech G304 LIGHTSPEED",
            "https://upload.wikimedia.org/wikipedia/commons/b/bb/Une_souris_Logitech_G305..jpg",
            "https://commons.wikimedia.org/wiki/File:Une_souris_Logitech_G305..jpg",
            "Julien Sinan","CC BY-SA 4.0","G305 = G304 trên các thị trường khác nhau; ảnh máy G305 màu đen"));
        m.put("MOU005",new Source("MOU005","Logitech G703 LIGHTSPEED",
            "https://upload.wikimedia.org/wikipedia/commons/c/c9/Logitech%28G703%29_mouse.jpg",
            "https://commons.wikimedia.org/wiki/File:Logitech(G703)_mouse.jpg",
            "Slackman12","CC BY-SA 4.0","Ảnh chuột Logitech G703 do tác giả chụp"));
        m.put("MOU006",new Source("MOU006","Logitech G403",
            "https://upload.wikimedia.org/wikipedia/commons/5/5c/Logitech_G403_1_2017-01-01.jpg",
            "https://commons.wikimedia.org/wiki/File:Logitech_G403_1_2017-01-01.jpg",
            "FASTILY","CC BY-SA 4.0","Ảnh chuột G403 chụp tại gian trưng bày"));
        m.put("MOU008",new Source("MOU008","Logitech G502 X PLUS",
            "https://upload.wikimedia.org/wikipedia/commons/5/5d/2026_G502_X_PLUS_%28side_view%29.jpg",
            "https://commons.wikimedia.org/wiki/File:2026_G502_X_PLUS_(side_view).jpg",
            "Stan Lee (provided by Logitech)","CC BY-SA 4.0","Ảnh G502 X PLUS bản 2026, màu trắng/mint; có xác nhận VRT"));
        SOURCES=Map.copyOf(m);
    }
    private ProductImages() { }
    public static Map<String,Source> sources(){return SOURCES;}
    public static void clearCache(String sku){THUMBNAILS.remove(sku);}
    public static String originLabel(Path image){
        if(image==null)return "Chưa có ảnh";
        Path sidecar=image.resolveSibling(image.getFileName()+".origin.txt");
        try{
            if(Files.isRegularFile(sidecar)){
                String text=Files.readString(sidecar);
                if(text.startsWith("kind=approved\n") && verifyApprovedFile(image,text))
                    return "Ảnh đã được duyệt model và quyền sử dụng — xem hồ sơ nguồn";
                if(text.startsWith("kind=commons\n"))return "Ảnh Commons có giấy phép — vẫn cần đối chiếu model/biến thể";
                return "Ảnh nhập thủ công — CHƯA xác minh model và giấy phép";
            }
        }catch(IOException ignored){}
        return "Chưa có hồ sơ nguồn ảnh — CHƯA xác minh";
    }
    public static boolean isVerifiedCommons(String sku){
        Path file=existing(sku);if(file==null)return false;
        Path sidecar=file.resolveSibling(file.getFileName()+".origin.txt");
        try{return Files.isRegularFile(sidecar) && Files.readString(sidecar).startsWith("kind=commons\n");}
        catch(IOException e){return false;}
    }
    /** True only after explicit human approval of both SKU/variant and usage rights. */
    public static boolean isApproved(String sku){
        Path file=existing(sku);if(file==null)return false;
        Path sidecar=file.resolveSibling(file.getFileName()+".origin.txt");
        try{
            if(!Files.isRegularFile(sidecar))return false;
            String text=Files.readString(sidecar);
            return text.startsWith("kind=approved\n") && verifyApprovedFile(file,text);
        }catch(IOException ignored){return false;}
    }
    /** Requires a human-issued approval record and SHA-256 match to prevent replaced images inheriting approval. */
    private static boolean verifyApprovedFile(Path file,String record){
        try{
            Map<String,String> fields=new java.util.HashMap<>();
            for(String line:record.split("\n")){
                int split=line.indexOf('=');
                if(split>0)fields.put(line.substring(0,split),line.substring(split+1).trim());
            }
            if(!"approved".equals(fields.get("kind")) || !"YES".equals(fields.get("modelVerified")))return false;
            if(!fields.getOrDefault("source","").startsWith("https://") ||
               fields.getOrDefault("license","").length()<8 || fields.getOrDefault("approvedBy","").isBlank())return false;
            String digest=fields.getOrDefault("sha256","");
            if(!digest.matches("[a-fA-F0-9]{64}") || Files.size(file)>15_000_000)return false;
            MessageDigest hasher=MessageDigest.getInstance("SHA-256");
            try(InputStream in=Files.newInputStream(file);DigestInputStream hashing=new DigestInputStream(in,hasher)){
                byte[] buffer=new byte[8192];while(hashing.read(buffer)!=-1){}
            }
            byte[] actual=hasher.digest();StringBuilder hex=new StringBuilder();
            for(byte b:actual)hex.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));
            return hex.toString().equalsIgnoreCase(digest);
        }catch(IOException | NoSuchAlgorithmException ex){return false;}
    }
    public static Source source(String sku){return SOURCES.get(sku);}
    public static Path imageDirectory(){return Paths.get("assets","products").toAbsolutePath().normalize();}
    public static Path existing(String sku){
        if(sku==null || !sku.matches("[A-Za-z0-9_-]{1,30}"))return null;
        Path folder=imageDirectory();
        for(String suffix:new String[]{".jpg",".jpeg",".png"}){
            Path f=folder.resolve(sku+suffix);
            if(Files.isRegularFile(f))return f;
        }
        return null;
    }
    public static ImageIcon thumbnail(String sku){
        Path sourceFile=existing(sku);
        if(sourceFile==null)return null;
        return THUMBNAILS.computeIfAbsent(sku,key->{
            try {
                BufferedImage original=ImageIO.read(sourceFile.toFile());
                if(original==null)return null;
                int w=original.getWidth(),h=original.getHeight();
                double ratio=Math.min(72.0/w,54.0/h);
                int dw=Math.max(1,(int)Math.round(w*ratio)),dh=Math.max(1,(int)Math.round(h*ratio));
                Image scaled=original.getScaledInstance(dw,dh,Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }catch(IOException ex){return null;}
        });
    }
    public static java.util.List<Path> allPhotos(String sku){
        java.util.List<Path> paths=new java.util.ArrayList<>();
        Path main=existing(sku);
        if(main==null)return paths;
        paths.add(main);
        for(int n=2;n<=9;n++){
            for(String suffix:new String[]{".jpg",".jpeg",".png"}){
                Path extra=imageDirectory().resolve(sku+"_"+n+suffix);
                if(Files.isRegularFile(extra)){paths.add(extra);break;}
            }
        }
        return paths;
    }
    /** Preserve original photo proportions on an uncluttered neutral canvas. No stretching. */
    public static ImageIcon cardPreview(Path file,int width,int height) throws IOException{
        if(width<10 || height<10 || width>1600 || height>1200)throw new IllegalArgumentException("Kích thước ảnh xem trước không hợp lệ");
        BufferedImage raw=ImageIO.read(file.toFile());
        if(raw==null)throw new IOException("Không đọc được ảnh: "+file.getFileName());
        BufferedImage canvas=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=canvas.createGraphics();
        try{
            g.setColor(new java.awt.Color(247,249,253));g.fillRect(0,0,width,height);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
            double ratio=Math.min((width-14.0)/raw.getWidth(),(height-14.0)/raw.getHeight());
            int w=Math.max(1,(int)(raw.getWidth()*ratio)),h=Math.max(1,(int)(raw.getHeight()*ratio));
            g.drawImage(raw,(width-w)/2,(height-h)/2,w,h,null);
        }finally{g.dispose();}
        return new ImageIcon(canvas);
    }

    public static ImageIcon preview(String sku) throws IOException{
        Path p=existing(sku);if(p==null)return null;
        return previewFile(p);
    }
    public static ImageIcon previewFile(Path p) throws IOException{
        BufferedImage original=ImageIO.read(p.toFile());
        if(original==null)throw new IOException("File ảnh không đọc được: "+p);
        double r=Math.min(640.0/original.getWidth(),440.0/original.getHeight());
        r=Math.min(1,r);
        Image resized=original.getScaledInstance(Math.max(1,(int)(original.getWidth()*r)),Math.max(1,(int)(original.getHeight()*r)),Image.SCALE_SMOOTH);
        return new ImageIcon(resized);
    }
    /** Download one verified Commons source and create a compact CC BY-SA derivative.
     * Return false when image already exists. Does not touch SQL or unknown SKUs.
     */
    public static boolean downloadOne(String sku) throws Exception{
        Source s=SOURCES.get(sku);
        if(s==null)throw new IllegalArgumentException("Không có ảnh được cấp phép đã xác minh cho mã "+sku);
        if(existing(sku)!=null)return false;
        URI url=URI.create(s.imageUrl());
        if(!"https".equalsIgnoreCase(url.getScheme()) || !"upload.wikimedia.org".equalsIgnoreCase(url.getHost()))
            throw new IOException("Nguồn ảnh không nằm trong danh sách máy chủ tin cậy");
        HttpClient client=HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15)).build();
        HttpRequest req=HttpRequest.newBuilder(url).timeout(Duration.ofSeconds(65))
          .header("User-Agent","TechStoreManagerEdu/2.1 (Java desktop classroom project)").GET().build();
        HttpResponse<InputStream> resp=client.send(req,HttpResponse.BodyHandlers.ofInputStream());
        if(resp.statusCode()!=200){try(InputStream ignored=resp.body()){} throw new IOException("HTTP "+resp.statusCode()+" từ Wikimedia Commons");}
        String contentType=resp.headers().firstValue("Content-Type").orElse("");
        if(!contentType.toLowerCase().startsWith("image/")){try(InputStream ignored=resp.body()){}throw new IOException("Máy chủ không trả về ảnh ("+contentType+")");}
        // Stream with a strict size cap, validate decoded dimensions and format before publishing.
        Path temp=Files.createTempFile("techstore-image-",".download");
        try{
            try(InputStream in=resp.body(); OutputStream out=Files.newOutputStream(temp)){
                byte[] bytes=new byte[16384];int n;long total=0;
                while((n=in.read(bytes))!=-1){total+=n;if(total>14_000_000L)throw new IOException("Ảnh vượt giới hạn 14 MB");out.write(bytes,0,n);}
            }
            BufferedImage raw=ImageIO.read(temp.toFile());
            if(raw==null || raw.getWidth()<100 || raw.getHeight()<100 || (long)raw.getWidth()*raw.getHeight()>35_000_000L)
                throw new IOException("Ảnh hỏng, không hợp lệ hoặc kích thước quá lớn");
            double r=Math.min(1,1200.0/Math.max(raw.getWidth(),raw.getHeight()));
            int w=Math.max(1,(int)(raw.getWidth()*r)),h=Math.max(1,(int)(raw.getHeight()*r));
            BufferedImage adjusted=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=adjusted.createGraphics();
            try{g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setColor(java.awt.Color.WHITE);g.fillRect(0,0,w,h);g.drawImage(raw,0,0,w,h,null);}finally{g.dispose();}
            Path folder=imageDirectory();Files.createDirectories(folder);
            Path pending=Files.createTempFile(folder,"."+sku+"-",".jpg");
            try{
                if(!ImageIO.write(adjusted,"jpg",pending.toFile()))throw new IOException("Không hỗ trợ ghi JPEG");
                Path output=folder.resolve(sku+".jpg");
                Files.move(pending,output);
                Files.writeString(output.resolveSibling(output.getFileName()+".origin.txt"),
                    "kind=commons\nsource="+s.pageUrl()+"\nauthor="+s.author()
                    +"\nlicense="+s.license()+"\nnote=Resized JPEG derivative\n");
                THUMBNAILS.remove(sku);
            }finally{Files.deleteIfExists(pending);}
            return true;
        }finally{Files.deleteIfExists(temp);}
    }
    public static void main(String[] args){
        int ok=0,skip=0,fail=0;
        System.out.println("TECHSTORE — 4 ảnh thật có giấy phép CC BY-SA 4.0. Không thay đổi CSDL.");
        for(Source s:SOURCES.values()){
            try {boolean added=downloadOne(s.sku());if(added)ok++;else skip++;
                System.out.println((added?"DOWNLOADED":"EXISTS")+" " + s.sku()+" — "+s.product());
            }catch(Exception e){fail++;System.err.println("FAILED " + s.sku()+": "+e.getMessage());}
        }
        System.out.println("Đã tải: "+ok+" | Có sẵn: "+skip+" | Lỗi: "+fail);
        if(fail>0)System.exit(1);
    }
}

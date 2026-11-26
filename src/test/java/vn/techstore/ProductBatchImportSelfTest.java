package vn.techstore;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

/** Offline validation. Does NOT touch SQL Server or production assets. */
public final class ProductBatchImportSelfTest {
    static int tests=0;
    static void ok(boolean value,String name){tests++;if(!value)throw new AssertionError(name);System.out.println("PASS "+name);}
    static void error(Path p,String expected)throws Exception{
        boolean found=false;try(var ignored=ProductBatchImport.prepare(p)){}catch(Exception ex){found=ex.getMessage().contains(expected);}
        ok(found,"reject input: "+expected);
    }
    public static void main(String[] args)throws Exception {
        if(args.length<1)throw new IllegalArgumentException("Need XLSX fixture path");
        Path fixture=Path.of(args[0]);
        try(var data=ProductBatchImport.prepare(fixture)){
            ok(data.items.size()==2,"XLSX product rows");
            ok(data.items.get(0).sku().equals("NEW001"),"XLSX code");
            ok(data.items.get(0).photoNames().size()==2,"XLSX photo names");
            ok(data.items.get(1).price()==350000L,"XLSX number");
        }
        Path folder=Files.createTempDirectory("ts-batch-test-");
        try {
            List<String> lines=new ArrayList<>();lines.add(String.join(",",ProductBatchImport.HEADERS));
            lines.add("NEW001,Test RAM XYZ 16GB,RAM,Kingston,,100000,200000,10,12,TEST,,,1,DEMO,NEW001.jpg,NEW001_2.png");
            Path csv=folder.resolve("SAN_PHAM.csv");Files.writeString(csv,"\ufeff"+String.join("\r\n",lines),StandardCharsets.UTF_8);
            try(var data=ProductBatchImport.prepare(csv)){ok(data.items.size()==1,"UTF8 BOM CSV");}
            String dup=lines.get(1)+"\n"+lines.get(1);
            Files.writeString(csv,lines.get(0)+"\n"+dup,StandardCharsets.UTF_8);
            error(csv,"xuất hiện nhiều lần");
            String invalid=lines.get(1).replace("NEW001_2.png","NEW002_2.png");
            Files.writeString(csv,lines.get(0)+"\n"+invalid,StandardCharsets.UTF_8);
            error(csv,"không khớp mã");
            Files.writeString(csv,String.join("\n",lines),StandardCharsets.UTF_8);
            BufferedImage img=new BufferedImage(220,220,BufferedImage.TYPE_INT_RGB);Path png=folder.resolve("NEW001.jpg");ImageIO.write(img,"jpg",png.toFile());
            Path zip=folder.resolve("import.zip");
            try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(zip))){
                z.putNextEntry(new ZipEntry("SAN_PHAM.csv"));z.write(Files.readAllBytes(csv));z.closeEntry();
                z.putNextEntry(new ZipEntry("images/NEW001.jpg"));z.write(Files.readAllBytes(png));z.closeEntry();
            }
            try(var data=ProductBatchImport.prepare(zip)){
                ok(data.items.size()==1,"ZIP product rows");
                ok(Files.isRegularFile(data.imageFolder.resolve("NEW001.jpg")),"ZIP photo extracted");
                Path output=folder.resolve("out");
                var res=BulkPhotoImport.importFolder(data.imageFolder,output,List.of("NEW001"),null);
                ok(res.imported()==1,"image copy exact SKU");
                ok(Files.isRegularFile(output.resolve("NEW001.jpg")),"photo stored locally");
                ok(Files.isRegularFile(output.resolve("NEW001.jpg.origin.txt")),"origin warning persisted");
                var res2=BulkPhotoImport.importFolder(data.imageFolder,output,List.of("NEW001"),null);
                ok(res2.existing()==1,"no overwrite existing photo");
            }
            Path attack=folder.resolve("attack.zip");
            try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(attack))){
                z.putNextEntry(new ZipEntry("../escape.csv"));z.write(Files.readAllBytes(csv));z.closeEntry();
            }
            error(attack,"không an toàn");
        }finally{try(var walk=Files.walk(folder)){for(Path f:walk.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
        System.out.println("PASS "+tests+" OFFLINE TESTS");
    }
}

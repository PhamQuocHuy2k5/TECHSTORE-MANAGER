package vn.techstore;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;

/** Filesystem-only integration exercise. Does not require SQL Server or network. */
public final class BulkPhotoImportSelfTest {
    private static void writePhoto(Path dir,String name)throws Exception {
        BufferedImage photo=new BufferedImage(180,130,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<130;y++)for(int x=0;x<180;x++)photo.setRGB(x,y,Color.BLUE.getRGB());
        ImageIO.write(photo,name.toLowerCase().endsWith(".png")?"png":"jpg",dir.resolve(name).toFile());
    }
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        Path root=Files.createTempDirectory("techstore-bulk-test-");
        try{
            Path input=Files.createDirectories(root.resolve("incoming"));
            Path output=root.resolve("photos");
            writePhoto(input,"LT001.jpg");
            writePhoto(input,"LT001_2.png");
            writePhoto(input,"RAM001_1.png");
            writePhoto(input,"UNKNOWN001.jpg");
            Files.writeString(input.resolve("SSD001.jpg"),"not an image");
            List<String> sku=List.of("LT001","RAM001","SSD001");
            BulkPhotoImport.Outcome r=BulkPhotoImport.importFolder(input,output,sku,null);
            check(r.imported()==3,"3 valid photos imported, got "+r);
            check(r.rejected()==2,"reject unknown SKU and corrupt image: "+r);
            check(Files.isRegularFile(output.resolve("LT001.jpg")),"primary image");
            check(Files.isRegularFile(output.resolve("LT001_2.jpg")),"gallery image");
            check(Files.isRegularFile(output.resolve("RAM001.jpg")),"_1 normalized to main");
            check(ProductImages.originLabel(output.resolve("LT001.jpg")).contains("CHƯA"),"not falsely claim license");
            BulkPhotoImport.Outcome again=BulkPhotoImport.importFolder(input,output,sku,null);
            check(again.imported()==0&&again.existing()==3,"idempotent skip existing");
            check(Files.exists(input.resolve("LT001.jpg")),"source intact");
            Path collision=Files.createDirectories(root.resolve("collision"));
            writePhoto(collision,"MOU001.jpg");writePhoto(collision,"MOU001_1.png");
            BulkPhotoImport.Outcome duplicate=BulkPhotoImport.importFolder(collision,output,List.of("MOU001"),null);
            check(duplicate.imported()==0&&duplicate.rejected()==2,"reject ambiguous duplicate primary");
            check(!Files.exists(output.resolve("MOU001.jpg")),"no ambiguous import");
            System.out.println("BulkPhotoImportSelfTest PASS: exact SKU, gallery, corrupt, unknown, duplicate, no overwrite, provenance");
        }finally{
            try(var walk=Files.walk(root)){
                for(Path path:walk.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(path);
            }
        }
    }
}

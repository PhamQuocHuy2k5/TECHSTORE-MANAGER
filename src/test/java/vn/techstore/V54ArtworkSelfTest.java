package vn.techstore;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.*;

/** Deterministic offline illustration smoke tests; does not make any SQL assertion. */
public final class V54ArtworkSelfTest {
    public static void main(String[] args)throws Exception{
        String[] categories={"Chuột","Bàn phím","CPU Intel","CPU AMD","Tai nghe","SSD","RAM","Webcam","Laptop","Màn hình","Mainboard","Card đồ họa","PC","Phụ kiện"};
        String[] expected={"mouse","keyboard","cpu","cpu","headset","ssd","ram","webcam","laptop","monitor","motherboard","gpu","pc","accessory"};
        Set<String> kinds=new HashSet<>();
        BufferedImage montage=new BufferedImage(320*4,164*4,BufferedImage.TYPE_INT_RGB);
        Graphics2D master=montage.createGraphics();master.setColor(Color.WHITE);master.fillRect(0,0,montage.getWidth(),montage.getHeight());
        for(int i=0;i<categories.length;i++){
            if(!ProductArt.type(categories[i]).equals(expected[i]))throw new AssertionError("Incorrect mapping: "+categories[i]);
            kinds.add(expected[i]);
            ProductArt art=new ProductArt(categories[i],"DEMO");art.setSize(320,164);
            BufferedImage im=new BufferedImage(320,164,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=im.createGraphics();art.paint(g);g.dispose();
            if(im.getRGB(160,80)==im.getRGB(5,8))throw new AssertionError("Artwork not visible: "+categories[i]);
            if(art.getToolTipText()==null||!art.getToolTipText().contains("không phải ảnh"))throw new AssertionError("Missing disclosure");
            master.drawImage(im,(i%4)*320,(i/4)*164,null);
        }
        master.dispose();
        if(kinds.size()!=13)throw new AssertionError("Expected 13 unique categories, got "+kinds.size());
        if(args.length>0)ImageIO.write(montage,"png",Path.of(args[0]).toFile());
        System.out.println("V54 OFFLINE ARTWORK PASS: "+categories.length+" renders, "+kinds.size()+" categories. Not product/model images.");
    }
}

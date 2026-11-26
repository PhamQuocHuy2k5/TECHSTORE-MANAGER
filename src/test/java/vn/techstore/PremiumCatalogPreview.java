package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.Path;
import java.util.List;

/** Read-only design QA: source catalog is kept separate from real SQL inventory. */
public final class PremiumCatalogPreview {
    public static void main(String[] args)throws Exception{
        PremiumUI.configure();Main[] ref=new Main[1];
        SwingUtilities.invokeAndWait(()->{
            try{
                Main f=new Main();Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);
                seq.setInt(f,seq.getInt(f)+1);
                Field body=Main.class.getDeclaredField("body");body.setAccessible(true);
                JPanel canvas=(JPanel)body.get(f);canvas.removeAll();
                Method method=Main.class.getDeclaredMethod("buildInlineCatalog",List.class);method.setAccessible(true);
                JPanel catalog=(JPanel)method.invoke(f,List.of());
                canvas.add(catalog,BorderLayout.CENTER);canvas.revalidate();canvas.repaint();
                Field status=Main.class.getDeclaredField("connection");status.setAccessible(true);
                JLabel connection=(JLabel)status.get(f);
                connection.setText("OFFLINE / 128 SKU tham khao • khong co SQL Server");
                connection.setForeground(new Color(190,100,20));
                f.setSize(1440,870);f.setLocation(10,10);f.setVisible(true);ref[0]=f;
            }catch(Exception ex){throw new RuntimeException(ex);}
        });
        Thread.sleep(1100);
        BufferedImage screenshot=new Robot().createScreenCapture(new Rectangle(10,10,1440,870));
        ImageIO.write(screenshot,"png",Path.of(args[0]).toFile());
        System.out.println("CATALOG_PREVIEW_ONLY "+args[0]);
        SwingUtilities.invokeAndWait(()->ref[0].dispose());System.exit(0);
    }
}

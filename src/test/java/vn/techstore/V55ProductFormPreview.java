package vn.techstore;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;

/** Captures the editable two-column product form before any SQL write. Preview only. */
public final class V55ProductFormPreview {
    public static void main(String[] args)throws Exception {
        Path output=Path.of(args.length>0?args[0]:"/mnt/data/TECHSTORE_V55_FORM_THEM_SAN_PHAM.png");
        SwingUtilities.invokeAndWait(()->{
            Main app=new Main();app.setSize(1450,940);app.setLocation(0,0);app.setVisible(true);
            SwingUtilities.invokeLater(()->{
                try{
                    Method method=Main.class.getDeclaredMethod("productForm",String.class);
                    method.setAccessible(true);method.invoke(app,(Object)null);
                }catch(Exception e){throw new RuntimeException(e);}
            });
        });
        Thread.sleep(1300);
        Dimension d=Toolkit.getDefaultToolkit().getScreenSize();
        Rectangle bounds=new Rectangle(0,0,Math.min(d.width,1450),Math.min(d.height,940));
        BufferedImage img=new Robot().createScreenCapture(bounds);
        ImageIO.write(img,"png",output.toFile());
        System.out.println("FORM PREVIEW PASS (not saved to SQL): "+output);
        System.exit(0);
    }
}

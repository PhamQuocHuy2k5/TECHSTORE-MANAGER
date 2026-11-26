package vn.techstore;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.lang.reflect.*;
import java.nio.file.*;
/** Read-only GUI screenshot proof: 128 DEMO SKU displayed as names, with no photos. */
public final class V54InventoryPreview {
 public static void main(String[] args) throws Exception {
    Main[] frames=new Main[1];
    SwingUtilities.invokeAndWait(()->{
       try{
         Main app=new Main();
         Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);
         seq.setInt(app,seq.getInt(app)+1); // prevent async SQL worker overwriting the preview
         Method offline=Main.class.getDeclaredMethod("showOfflineReferenceCatalog");offline.setAccessible(true);offline.invoke(app);
         app.setSize(1440,900);app.setLocation(5,5);app.setVisible(true);frames[0]=app;
       }catch(Exception e){throw new RuntimeException(e);}
    });
    Thread.sleep(850);
    Path out=Path.of(args[0]);Files.createDirectories(out.toAbsolutePath().getParent());
    BufferedImage image=new Robot().createScreenCapture(new Rectangle(5,5,1440,900));
    ImageIO.write(image,"png",out.toFile());
    System.out.println("V54_OFFLINE_TEXT_UI_PREVIEW: "+out);
    SwingUtilities.invokeAndWait(()->frames[0].dispose());System.exit(0);
 }
}

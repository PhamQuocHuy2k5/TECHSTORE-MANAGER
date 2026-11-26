package vn.techstore;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
/** Basic Linux virtual-display GUI boot test WITHOUT SQL Server. */
public final class GuiSmokeTest {
    public static void main(String[] args)throws Exception{
        if(GraphicsEnvironment.isHeadless())throw new IllegalStateException("Display unavailable");
        Main.main(new String[0]);
        Thread.sleep(2200);
        final boolean[] visible={false};
        SwingUtilities.invokeAndWait(()->{
            for(Window w:Window.getWindows()){
                if(w instanceof JFrame f && f.isVisible() && f.getTitle().startsWith("TechStore Manager")){
                    visible[0]=true;
                }
            }
        });
        if(!visible[0])throw new AssertionError("TechStore main window not visible");
        if(args.length>0){
            Robot r=new Robot();
            BufferedImage img=r.createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
            ImageIO.write(img,"png",new File(args[0]));
        }
        System.out.println("GUI BOOT PASS: JFrame visible; no SQL Server or dashboard data verified.");
        System.exit(0);
    }
}

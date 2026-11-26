package vn.techstore;
import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.lang.reflect.Method;
/** Test-only GUI screenshot. Real Java Swing, offline DEMO evaluation, not Windows+SQL integration. */
public class V40GuiCapture {
 public static void main(String[] args)throws Exception{
  if(args.length!=1)throw new IllegalArgumentException("output path required");
  Main[] h=new Main[1];
  SwingUtilities.invokeAndWait(()->{
   h[0]=new Main();h[0].setLocation(30,25);h[0].setSize(1380,850);h[0].setVisible(true);
   try{Method method=Main.class.getDeclaredMethod("showPage",String.class);method.setAccessible(true);method.invoke(h[0],"ml");}
   catch(Exception ex){throw new RuntimeException(ex);}
  });
  Thread.sleep(1800);
  Rectangle r=new Rectangle(h[0].getLocationOnScreen(),h[0].getSize());
  Path out=Path.of(args[0]);Files.createDirectories(out.getParent());
  ImageIO.write(new Robot().createScreenCapture(r),"png",out.toFile());
  SwingUtilities.invokeAndWait(()->h[0].dispose());
  System.out.println("GUI SAVED "+out);
  System.exit(0);
 }
}

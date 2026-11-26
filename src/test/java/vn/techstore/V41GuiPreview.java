package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

/** Captures the actual V4.1 Swing screen with plainly marked synthetic fixture rows.
 * Does not connect to SQL Server; this is a VISUAL SMOKE TEST, not integration PASS.
 */
public final class V41GuiPreview {
 public static void main(String[] args)throws Exception {
  if(args.length!=1)throw new IllegalArgumentException("expected PNG path");
  SwingUtilities.invokeAndWait(()->{
   try {
    Main app=new Main();app.setTitle("TechStore V4.1 – PREVIEW TEST DATA");
    app.setSize(1450,900);app.setLocation(0,0);
    Class<?> pdc=Class.forName("vn.techstore.Main$PageData");
    Constructor<?> ctor=pdc.getDeclaredConstructor();ctor.setAccessible(true);
    Object pd=ctor.newInstance();
    Field rows=pdc.getDeclaredField("rows");rows.setAccessible(true);
    java.util.List<Object[]> balance=new ArrayList<>();
    String[] names={"Laptop ASUS TUF thử nghiệm","RAM Kingston thử nghiệm","SSD Samsung thử nghiệm","Chuột Logitech thử nghiệm","Bàn phím cơ thử nghiệm","Màn hình IPS thử nghiệm","CPU Intel thử nghiệm","Tai nghe gaming thử nghiệm","Ổ cứng di động thử nghiệm","Webcam thử nghiệm"};
    for(int i=0;i<names.length;i++){
     long current=11+i*5;long recorded=i==2?current-3:current;
     balance.add(new Object[]{String.format("DEMO%03d",i+1),names[i],current,recorded,recorded-current});
    }
    rows.set(pd,balance);
    Field ev=pdc.getDeclaredField("ledgerEvents");ev.setAccessible(true);
    ev.set(pd,java.util.List.of(
      new Object[]{221L,Timestamp.from(Instant.parse("2026-11-20T09:15:00Z")),"DEMO003","SALE_DELTA",-2L,"ORDER","DH-DEMO-03","DEMO","test_login"},
      new Object[]{220L,Timestamp.from(Instant.parse("2026-11-20T08:05:00Z")),"DEMO001","SUPPLY_DELTA",10L,"PRODUCT","DEMO001","DEMO","test_login"}
    ));
    Field bodyField=Main.class.getDeclaredField("body");bodyField.setAccessible(true);
    JPanel body=(JPanel)bodyField.get(app);body.removeAll();
    Method render=Main.class.getDeclaredMethod("stockLedgerPage",pdc);render.setAccessible(true);render.invoke(app,pd);
    Field conn=Main.class.getDeclaredField("connection");conn.setAccessible(true);
    ((JLabel)conn.get(app)).setText("● BẢN XEM TRƯỚC • TEST DATA • KHÔNG KẾT NỐI SQL");
    Field buttons=Main.class.getDeclaredField("navigationButtons");buttons.setAccessible(true);
    @SuppressWarnings("unchecked") Map<String,JButton> menu=(Map<String,JButton>)buttons.get(app);
    for(JButton other:menu.values())other.setBackground(new Color(20,40,72));
    JButton led=menu.get("ledger");if(led!=null){led.setBackground(new Color(36,99,235));led.setForeground(Color.WHITE);}
    app.setVisible(true);body.revalidate();body.repaint();
    BufferedImage capture=new BufferedImage(app.getWidth(),app.getHeight(),BufferedImage.TYPE_INT_RGB);
    Graphics2D g=capture.createGraphics();app.printAll(g);g.dispose();
    Path dest=Path.of(args[0]);Files.createDirectories(dest.toAbsolutePath().getParent());
    ImageIO.write(capture,"png",dest.toFile());app.dispose();
   }catch(Exception ex){throw new RuntimeException(ex);}
  });
  System.exit(0);
 }
}

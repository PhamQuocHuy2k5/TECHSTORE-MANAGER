package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/** Generates screenshot from REAL Swing screen with EXPLICIT fixture data, never live SQL. */
public final class V36GuiPreview {
 public static void main(String[] a)throws Exception{
  if(a.length!=1)throw new IllegalArgumentException("Screenshot destination required");
  String dest=a[0];
  SwingUtilities.invokeAndWait(()->{
   try{
    Main app=new Main();
    app.setTitle("TECHSTORE V3.6 PRO – UI PREVIEW (DỮ LIỆU KIỂM THỬ)");
    app.setSize(1500,930);app.setLocation(0,0);
    var product=new ArrayList<InventoryPro.Product>();var sales=new HashMap<String,InventoryPro.Sales>();
    for(int i=0;i<30;i++){
     String sku=String.format("SKU%03d",i+1);
     product.add(new InventoryPro.Product(sku,(i%4==0?"Laptop":i%4==1?"SSD":i%4==2?"RAM":"Chuột")+" thử nghiệm "+(i+1),
         i%4==0?"Laptop":i%4==1?"SSD":i%4==2?"RAM":"Phụ kiện",
         i%2==0?"Nhà sản xuất A":"Nhà sản xuất B",i%5==0?3:i*5+15,
         BigDecimal.valueOf(100_000+i*15_000),BigDecimal.valueOf(150_000+i*20_000),i%3==0,true));
     long[] w=new long[12];Arrays.fill(w,i%5==0?15:i%5==1?0:i%5==2?3:7);
     if(i%5==1){w[0]=20;w[3]=20;w[6]=20;w[9]=20;}
     long count=Arrays.stream(w).sum();
     sales.put(sku,new InventoryPro.Sales(count,BigDecimal.valueOf(count*(150_000+i*20_000L)),
                      BigDecimal.valueOf(count*(100_000+i*15_000L)),w));
    }
    InventoryPro.Result result=InventoryPro.analyze(product,sales,LocalDate.of(2026,11,21),true,7,7);
    Class<?> pageClass=Class.forName("vn.techstore.Main$PageData");
    Constructor<?> constructor=pageClass.getDeclaredConstructor();constructor.setAccessible(true);
    Object pd=constructor.newInstance();Field field=pageClass.getDeclaredField("stockPro");field.setAccessible(true);field.set(pd,result);
    Field bodyField=Main.class.getDeclaredField("body");bodyField.setAccessible(true);
    JPanel body=(JPanel)bodyField.get(app);body.removeAll();
    Method method=Main.class.getDeclaredMethod("stockProPage",pageClass);method.setAccessible(true);
    method.invoke(app,pd);
    body.revalidate();body.repaint();
    app.setVisible(true);
    Field connField=Main.class.getDeclaredField("connection");connField.setAccessible(true);
    ((JLabel)connField.get(app)).setText("CHẾ ĐỘ XEM TRƯỚC · KHÔNG KẾT NỐI SQL");
    // EDT snapshot avoids dependence on real screen compositor or SQL connection.
    BufferedImage img=new BufferedImage(app.getWidth(),app.getHeight(),BufferedImage.TYPE_INT_RGB);
    Graphics2D graphics=img.createGraphics();app.printAll(graphics);graphics.dispose();
    Path output=Path.of(dest);Files.createDirectories(output.toAbsolutePath().getParent());
    ImageIO.write(img,"png",output.toFile());
    app.dispose();
   }catch(Exception ex){throw new RuntimeException(ex);}
  });
 }
}

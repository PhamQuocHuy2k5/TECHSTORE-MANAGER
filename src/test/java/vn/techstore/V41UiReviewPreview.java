package vn.techstore;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

/** Actual Swing screenshots, with explicitly illustrative data and no SQL connection. */
public final class V41UiReviewPreview {
    private static void set(Class<?> c,Object o,String f,Object val)throws Exception{
        Field field=c.getDeclaredField(f);field.setAccessible(true);field.set(o,val);
    }
    public static void main(String[]args)throws Exception{
        String screen=args.length>0?args[0]:"copilot";
        Path output=Path.of(args.length>1?args[1]:"/tmp/techstore-"+screen+".png");
        final Main[] frame=new Main[1];
        SwingUtilities.invokeAndWait(()->{frame[0]=new Main();frame[0].setSize(1366,768);frame[0].setVisible(true);});
        Thread.sleep(900);
        SwingUtilities.invokeAndWait(()->{
            try{
                Main app=frame[0];
                Field statusField=Main.class.getDeclaredField("connection");statusField.setAccessible(true);
                JLabel status=(JLabel)statusField.get(app);
                Method show=Main.class.getDeclaredMethod("showPage",String.class);show.setAccessible(true);
                if(screen.equals("dashboard")){
                    Field body=Main.class.getDeclaredField("body");body.setAccessible(true);JPanel b=(JPanel)body.get(app);
                    b.removeAll();
                    Class<?> pd=Class.forName("vn.techstore.Main$PageData");Constructor<?> ctor=pd.getDeclaredConstructor();ctor.setAccessible(true);
                    Object d=ctor.newInstance();
                    set(pd,d,"year",2026);set(pd,d,"synthetic",true);
                    set(pd,d,"productCount",100L);set(pd,d,"categoryCount",8L);
                    set(pd,d,"revenue",492460000L);set(pd,d,"cost",401170000L);
                    set(pd,d,"orderCount",100L);set(pd,d,"itemsSold",128L);
                    set(pd,d,"stockCount",764L);set(pd,d,"lowStockCount",8L);
                    set(pd,d,"monthDetail",java.util.List.of(
                         new Object[]{1,10L,14L,new BigDecimal("65000000"),new BigDecimal("52500000")},
                         new Object[]{2,12L,15L,new BigDecimal("55000000"),new BigDecimal("44500000")},
                         new Object[]{3,12L,16L,new BigDecimal("76000000"),new BigDecimal("60000000")},
                         new Object[]{4,15L,17L,new BigDecimal("50000000"),new BigDecimal("42000000")},
                         new Object[]{5,13L,15L,new BigDecimal("68000000"),new BigDecimal("56600000")},
                         new Object[]{6,12L,15L,new BigDecimal("74000000"),new BigDecimal("60800000")},
                         new Object[]{7,10L,14L,new BigDecimal("80000000"),new BigDecimal("65000000")}
                    ));
                    set(pd,d,"top",java.util.List.<Object[]>of(new Object[]{"MOU001","Chuột Gaming Logitech",24L,9000000L,1700000L}));
                    set(pd,d,"categoriesSales",java.util.List.<Object[]>of(new Object[]{"Chuột",33L,60L,29000000L,5100000L}));
                    Method dash=Main.class.getDeclaredMethod("dashboard",pd);dash.setAccessible(true);dash.invoke(app,d);
                    status.setText("● UI TEST • SỐ LIỆU MINH HỌA, KHÔNG PHẢI SQL");status.setForeground(new Color(190,86,30));
                    b.revalidate();b.repaint();
                }else{
                    show.invoke(app,screen);
                    status.setText("● UI PREVIEW • CHƯA KẾT NỐI CSDL");status.setForeground(new Color(190,86,30));
                }
            }catch(Exception ex){throw new RuntimeException(ex);}
        });
        Thread.sleep(850);
        Robot robot=new Robot();
        Rectangle rect=new Rectangle(frame[0].getLocationOnScreen(),frame[0].getSize());
        BufferedImage screenshot=robot.createScreenCapture(rect);
        Files.createDirectories(output.getParent());ImageIO.write(screenshot,"png",output.toFile());
        SwingUtilities.invokeAndWait(()->frame[0].dispose());ScheduledReports.stop();
    }
}

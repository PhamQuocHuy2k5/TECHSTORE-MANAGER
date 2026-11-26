package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Offline-only screenshot + paint smoke check. All displayed numbers are simulated fixture data, NOT SQL. */
public final class V55ChartsGuiPreview {
    private static int countCharts(Container c){
        int n=0;for(Component comp:c.getComponents()){
            if(comp instanceof MarketCharts)n++;
            if(comp instanceof Container child)n+=countCharts(child);
        }return n;
    }
    public static void main(String[] args)throws Exception{
        Path result=Path.of(args.length>0?args[0]:"docs/evidence/v55/BIỂU_ĐỒ_2026_DEMO_PREVIEW.png");
        Files.createDirectories(result.toAbsolutePath().getParent());
        SwingUtilities.invokeAndWait(()->{
            try{
                Main app=new Main();app.setSize(1450,950);app.setLocation(0,0);
                Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);seq.setInt(app,seq.getInt(app)+1);
                // Use the name, not an order-dependent nested class index.
                Class<?> pd=Class.forName("vn.techstore.Main$PageData");
                Constructor<?> constructor=pd.getDeclaredConstructor();constructor.setAccessible(true);
                Object data=constructor.newInstance();
                set(pd,data,"synthetic",true);set(pd,data,"year",2026);
                java.util.List<Object[]> months=new ArrayList<>();
                for(int i=1;i<=12;i++)months.add(new Object[]{i,12L,22L+i*2,java.math.BigDecimal.valueOf((22+i*i)*12_000_000L),java.math.BigDecimal.valueOf((22+i*i)*8_000_000L)});
                set(pd,data,"monthDetail",months);
                set(pd,data,"top",java.util.List.<Object[]>of(new Object[]{"LT001","Laptop mẫu",25L},new Object[]{"MOU001","Chuột mẫu",41L},new Object[]{"SSD001","SSD mẫu",36L}));
                set(pd,data,"categoriesInventory",java.util.List.<Object[]>of(new Object[]{"Laptop",17},new Object[]{"Chuột",27},new Object[]{"RAM",24},new Object[]{"SSD",19},new Object[]{"CPU",12}));
                Field body=Main.class.getDeclaredField("body");body.setAccessible(true);JPanel main=(JPanel)body.get(app);main.removeAll();
                Method show=Main.class.getDeclaredMethod("chartCenter",pd);show.setAccessible(true);show.invoke(app,data);
                Field statusField=Main.class.getDeclaredField("connection");statusField.setAccessible(true);
                ((JLabel)statusField.get(app)).setText("● XEM TRƯỚC OFFLINE / BIỂU ĐỒ DEMO / KHÔNG KẾT NỐI SQL");
                Field f=Main.class.getDeclaredField("dashboardSynthetic");f.setAccessible(true);f.set(app,true);
                app.setVisible(true);app.validate();
                if(countCharts(main)<4)throw new AssertionError("Expected four data-driven chart components");
                BufferedImage shot=new BufferedImage(app.getWidth(),app.getHeight(),BufferedImage.TYPE_INT_RGB);
                Graphics2D g=shot.createGraphics();app.paint(g);g.dispose();ImageIO.write(shot,"png",result.toFile());
                System.out.println("CHART GUI PASS: 4 plots rendered; SIMULATED FIXTURE ONLY: "+result);
                app.dispose();
            }catch(Exception ex){throw new RuntimeException(ex);}
        });
        System.exit(0);
    }
    private static void set(Class<?> type,Object instance,String name,Object v)throws Exception{
        Field f=type.getDeclaredField(name);f.setAccessible(true);f.set(instance,v);
    }
}

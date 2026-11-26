package vn.techstore;
import java.awt.*;
import java.lang.reflect.*;
import java.time.*;
import javax.swing.*;

/** Offline UI + deterministic sample plan checks, NO SQL writes. */
public final class V56ScrollAndDemoSelfTest {
    static void ok(boolean condition,String label){if(!condition)throw new AssertionError(label);System.out.println("PASS: "+label);}
    public static void main(String[] args) throws Exception {
        var dates=Demo2026Seeder.plannedDates();
        ok(dates.size()==12000,"12000 synthetic orders in 2026 across the year");
        for(int m=1;m<=12;m++){
            final int month=m;
            ok(dates.stream().filter(d->d.getMonthValue()==month).count()==Demo2026Seeder.plannedOrders(month),
                "Month "+month+" contains simulated orders");
        }
        ok(dates.stream().allMatch(d->d.getYear()==2026),"No accidental date outside 2026");
        ok(Demo2026Seeder.examplePrice("LT001","Laptop").signum()>0,"Synthetically priced models nonzero");
        ok(Demo2026Seeder.examplePrice("SSD001","SSD").signum()>0,"Synthetic components have example prices");
        SwingUtilities.invokeAndWait(()->{
            try {
                JPanel content=new JPanel();content.setPreferredSize(new Dimension(1020,1660));
                Method method=Main.class.getDeclaredMethod("makeVerticalPageScroll",JComponent.class);
                method.setAccessible(true);
                JScrollPane pane=(JScrollPane)method.invoke(null,content);
                pane.setSize(1040,560);pane.doLayout();
                pane.getViewport().doLayout();
                ok(pane.getVerticalScrollBar().isVisible(),"Vertical scrollbar visible on 560px window");
                ok(!pane.getHorizontalScrollBar().isVisible(),"Workspace avoids a horizontal scrollbar");
                pane.getVerticalScrollBar().setValue(350);
                ok(pane.getVerticalScrollBar().getValue()>0,"Dashboard scroll can reach lower content");
                ok(pane.isWheelScrollingEnabled(),"Mouse wheel scrolling enabled");
            }catch(Exception e){throw new RuntimeException(e);}
        });
        System.out.println("V56 offline UI + DEMO plan: COMPLETE");
    }
}

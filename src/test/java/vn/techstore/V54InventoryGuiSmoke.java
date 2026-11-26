package vn.techstore;
import javax.swing.*;
import javax.swing.table.*;
import java.util.*;
import java.lang.reflect.*;
/** Swing interaction smoke test with explicit synthetic fixtures; NO live SQL access. */
public class V54InventoryGuiSmoke {
 public static void main(String[] args)throws Exception {
   SwingUtilities.invokeAndWait(()->{
    Main app=new Main();
    try{
        Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);seq.setInt(app,seq.getInt(app)+1);
        Field body=Main.class.getDeclaredField("body");body.setAccessible(true);((JPanel)body.get(app)).removeAll();
        Class<?> dt=Class.forName("vn.techstore.Main$PageData");Constructor<?> constructor=dt.getDeclaredConstructor();constructor.setAccessible(true);
        Object page=constructor.newInstance();Field rows=dt.getDeclaredField("rows");rows.setAccessible(true);
        rows.set(page,List.<Object[]>of(
            new Object[]{"LIVE-001","SSD Samsung 990 Pro 2TB","SSD","Samsung",100000L,200000L,7L,"",null,36,true,false},
            new Object[]{"LIVE-002","Laptop Lenovo ThinkPad X1","Laptop","Lenovo",300000L,500000L,1L,"",null,24,true,false},
            new Object[]{"DEMO-01","CPU Intel Core i5","CPU","Intel",0L,0L,0L,"",null,0,false,true}));
        Method products=Main.class.getDeclaredMethod("products",dt);products.setAccessible(true);products.invoke(app,page);
        Field selected=Main.class.getDeclaredField("currentTable");selected.setAccessible(true);
        JTable table=(JTable)selected.get(app);
        if(table.getColumnCount()!=11||table.getRowCount()!=3)throw new AssertionError("inventory table dimensions");
        if(table.getColumnName(0).contains("Ảnh"))throw new AssertionError("unexpected photo col");
        TableRowSorter<?> sorter=(TableRowSorter<?>)table.getRowSorter();
        sorter.toggleSortOrder(3);sorter.toggleSortOrder(5);
        for(int r=0;r<table.getRowCount();r++){table.getValueAt(r,4);table.prepareRenderer(table.getCellRenderer(r,4),r,4);}
        System.out.println("PASS V54 GUI: real + demo product rows, mixed-type sorting, stock render, no photo column");
    }catch(Exception ex){throw new RuntimeException(ex);}finally{app.dispose();}
   });
   System.exit(0);
 }
}

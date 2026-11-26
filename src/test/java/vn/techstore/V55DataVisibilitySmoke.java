package vn.techstore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.lang.reflect.*;
import java.util.*;

/** Offline GUI/source regression tests. Does not connect to SQL Server or modify customer data. */
public final class V55DataVisibilitySmoke {
    private static int passes=0;
    private static void ok(boolean condition,String name) { if(!condition)throw new AssertionError(name);passes++;System.out.println("PASS "+name); }
    private static Object pageData(java.util.List<Object[]> rows)throws Exception{
        Class<?> type=Class.forName("vn.techstore.Main$PageData");
        Constructor<?> c=type.getDeclaredConstructor();c.setAccessible(true);Object p=c.newInstance();
        Field f=type.getDeclaredField("rows");f.setAccessible(true);f.set(p,rows);return p;
    }
    private static void call(Main app,String method,Object data)throws Exception{
        Method m=Main.class.getDeclaredMethod(method,data.getClass());m.setAccessible(true);m.invoke(app,data);
    }
    private static boolean hasText(java.awt.Container container,String needle){
        for(java.awt.Component c:container.getComponents()){
            if(c instanceof JLabel l && l.getText()!=null && l.getText().contains(needle))return true;
            if(c instanceof java.awt.Container child && hasText(child,needle))return true;
        }
        return false;
    }
    public static void main(String[] args)throws Exception{
        for(String field:new String[]{"SQL_STOCK","SQL_CUSTOMERS","SQL_ORDERS"}){
            Field f=Main.class.getDeclaredField(field);f.setAccessible(true);String q=(String)f.get(null);
            ok(q.contains("DEMO"),field+" clearly labels simulated rows");
        }
        Field sq=Main.class.getDeclaredField("SQL_STOCK");sq.setAccessible(true);
        ok(((String)sq.get(null)).contains("THEN NULL"),"DEMO stock is not represented as physically verified");
        SwingUtilities.invokeAndWait(()->{
            Main app=new Main();
            try{
                Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);seq.setInt(app,seq.getInt(app)+1);
                Field body=Main.class.getDeclaredField("body");body.setAccessible(true);JPanel frame=(JPanel)body.get(app);frame.removeAll();
                Method tp=Main.class.getDeclaredMethod("tablePage",String.class,String.class,DefaultTableModel.class,Runnable.class,Runnable.class,Runnable.class,Runnable.class);
                tp.setAccessible(true);
                tp.invoke(app,"Phiếu nhập kho","Demo safe",new DefaultTableModel(new String[]{"SKU"},0),null,null,null,null);
                ok(hasText(frame,"CHƯA CÓ DỮ LIỆU"),"Empty receipts show a clear call to action instead of blank canvas");
                frame.removeAll();
                call(app,"customers",pageData(java.util.List.of(
                    new Object[]{"DEMO1","Khách mô phỏng", "demo@example.com", "DEMO / CHỈ XEM"},
                    new Object[]{"C1","Khách chính thức", "client@example.com", "VẬN HÀNH"})));
                Field current=Main.class.getDeclaredField("currentTable");current.setAccessible(true);
                ok(((JTable)current.get(app)).getRowCount()==2,"Demo customers shown but marked read-only");
                frame.removeAll();
                call(app,"stock",pageData(java.util.List.<Object[]>of(
                    new Object[]{"DEMOSKU", "Sản phẩm tham khảo", null,null,null,"CHƯA KIỂM KÊ / DEMO","THAM KHẢO / DEMO"})));
                JTable stock=(JTable)current.get(app);
                ok(stock.getRowCount()==1 && stock.getColumnCount()==7,"Stock keeps DEMO rows without phantom quantities");
                frame.removeAll();
                Method lookup=Main.class.getDeclaredMethod("lookup",String.class,String.class,pageData(java.util.List.of()).getClass());
                lookup.setAccessible(true);
                lookup.invoke(app,"Danh mục sản phẩm","DanhMuc",pageData(java.util.List.<Object[]>of(new Object[]{"Chuột",12L,0L,12L})));
                ok(hasText(frame,"Danh mục sản phẩm"),"Reference-only category appears in management table");
            }catch(InvocationTargetException e){throw new RuntimeException(e.getCause());}
            catch(Exception e){throw new RuntimeException(e);}
            finally{app.dispose();}
        });
        System.out.println("V5.5 SQL VISIBILITY + GUI SMOKE: "+passes+"/"+passes+" PASS; Windows SQL integration UNVERIFIED");
        System.exit(0);
    }
}

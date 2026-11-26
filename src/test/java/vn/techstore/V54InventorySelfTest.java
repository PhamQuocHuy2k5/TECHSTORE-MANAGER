package vn.techstore;
import java.util.*;
import java.lang.reflect.*;
/** Offline tests for text-only warehouse view; no SQL or Windows is contacted. */
public final class V54InventorySelfTest {
    private static int n=0;
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);n++;System.out.println("PASS "+name);}
    private static Object[] row(String code,long stock,long buy,long sell,boolean active,boolean demo){
        return new Object[]{code,"Laptop Lenovo ThinkPad X1","Laptop","Lenovo",buy,sell,stock,"",null,12,active,demo};
    }
    public static void main(String[] args)throws Exception{
        try(var prepared=ProductBatchImport.prepare(java.nio.file.Path.of("src/main/resources/templates/SAN_PHAM_128_KHONG_CAN_ANH.csv"))){
            check(prepared.items.size()==128,"128 names import without image columns");
            check(prepared.items.stream().allMatch(x->x.photoNames().isEmpty()),"no images required for import");
        }
        check(InventoryView.COLUMNS.length==11,"11 columns without photo");
        check(Arrays.stream(InventoryView.COLUMNS).noneMatch(s->s.toLowerCase().contains("ảnh")),"no image columns");
        check(InventoryView.displayRow(row("SKU1",9,120,200,true,false))[4].equals("CÒN HÀNG"),"available stock");
        check(InventoryView.displayRow(row("SKU2",4,120,200,true,false))[4].equals("SẮP HẾT"),"low stock");
        check(InventoryView.displayRow(row("SKU3",0,120,200,true,false))[4].equals("HẾT HÀNG"),"empty stock");
        check(InventoryView.displayRow(row("SKU4",-2,120,200,true,false))[4].toString().contains("ĐỐI SOÁT"),"negative stock flagged");
        check(InventoryView.displayRow(row("SKU5",300,0,0,true,true))[3].equals("Chưa kiểm kê"),"demo quantities are never accepted as real");
        check(InventoryView.displayRow(row("SKU5",300,0,0,true,true))[5].equals("Chưa xác minh"),"demo prices not represented as true money");
        check(InventoryView.displayRow(row("SKU6",8,0,0,false,false))[4].equals("NGỪNG KINH DOANH"),"inactive warehouse item");
        InventoryView.Summary summary=InventoryView.summarize(List.of(row("SKU1",9,12,20,true,false),row("SKU2",4,12,20,true,false),row("SKU3",0,12,20,true,false),row("SKU5",900,0,0,true,true)));
        check(summary.official()==3 && summary.demo()==1,"real and demo SKU separated");
        check(summary.low()==1 && summary.out()==1 && summary.units()==13,"only real quantities in KPI");
        check(ReadinessGate.classify(false,5,0).contains("GIÁ"),"no prices -> audit");
        check(ReadinessGate.classify(false,0,20000).contains("KIỂM KÊ"),"zero initial stock -> audit");
        check(ReadinessGate.classify(true,0,0).contains("NGUỒN HÀNG"),"demo -> audit");
        Class<?> c=Class.forName("vn.techstore.Main");
        Field query=c.getDeclaredField("SQL_PRODUCTS");query.setAccessible(true);
        check(((String)query.get(null)).contains("p.IsDemo FROM DemoProducts"),"SQL still loads DEMO without pretending official");
        System.out.println("V5.4 INVENTORY OFFLINE TESTS: "+n+"/"+n+" PASS. SQL NOT TESTED");
    }
}

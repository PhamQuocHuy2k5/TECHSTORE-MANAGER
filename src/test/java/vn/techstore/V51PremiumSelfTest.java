package vn.techstore;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;
/** Offline-only tests; cannot substitute for SQL Server integration. */
public class V51PremiumSelfTest {
  static int count=0;
  static void ok(boolean pass,String msg){if(!pass)throw new AssertionError(msg);count++;System.out.println("PASS "+msg);}
  static void shouldFail(Runnable action,String msg){boolean fail=false;try{action.run();}catch(IllegalArgumentException ex){fail=true;}ok(fail,msg);}
  public static void main(String[] args) throws Exception {
    Object[] head={"NEW2026A","2026-11-25","Nguyen & <script>alert(1)</script>","HOAN_THANH"};
    List<Object[]> lines=List.<Object[]>of(new Object[]{"MOU001","Logitech G304 <img src=x>",2,new BigDecimal("350000")});
    String html=InvoiceHtml.render(head,lines);
    ok(html.contains("700,000"),"invoice correct total");
    ok(html.contains("Nguyen &amp; &lt;script&gt;alert(1)&lt;/script&gt;"),"HTML escape customer");
    ok(!html.contains("Logitech G304 <img src=x>"),"HTML escape product");
    ok(html.contains("không phải hóa đơn thuế"),"not a tax invoice");
    ok(html.contains("window.print()"),"browser print support");
    shouldFail(()->InvoiceHtml.render(head,List.of()),"no empty invoice");
    shouldFail(()->InvoiceHtml.render(head,List.<Object[]>of(new Object[]{"x","item",0,9})),"invalid quantity");
    shouldFail(()->InvoiceHtml.render(head,List.<Object[]>of(new Object[]{"x","item",1,-9})),"negative price");
    Path temp=Files.createTempDirectory("techstore-v51-invoice-");
    try{
      Path out=InvoiceHtml.write(head,lines,temp);
      ok(Files.exists(out)&&Files.readString(out).contains("700,000"),"receipt exported to HTML");
      boolean rejected=false;
      try{InvoiceHtml.write(new Object[]{"../../evil","date","customer","status"},lines,temp);}
      catch(java.io.IOException ex){rejected=true;}
      ok(rejected,"path traversal rejected");
    }finally{try(var stream=Files.list(temp)){stream.forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}Files.deleteIfExists(temp);}
    ok(CatalogReference.load().size()==128,"reference catalog contains 128 candidates");
    java.lang.reflect.Field field=Main.class.getDeclaredField("SQL_PRODUCTS");
    field.setAccessible(true);String productSql=(String)field.get(null);
    ok(productSql.contains("p.IsDemo FROM DemoProducts") && !productSql.contains("WHERE p.IsDemo=0"),"catalog visibly distinguishes DEMO and real records");
    ok(productSql.contains("o.IsSynthetic=0"),"operational product stock excludes synthetic sales");
    java.lang.reflect.Field stockField=Main.class.getDeclaredField("SQL_STOCK");
    stockField.setAccessible(true);
    ok(((String)stockField.get(null)).contains("p.IsDemo=1 THEN NULL") && ((String)stockField.get(null)).contains("o.IsSynthetic=0"),"legacy DEMO SKUs visible but never counted as audited stock");
    // Regression: verified Excel import must be able to promote existing SKU explicitly.
    String importerSource=Files.readString(Path.of("src/main/java/vn/techstore/ProductBatchImport.java"));
    ok(importerSource.contains("DangKinhDoanh=?,IsDemo=? WHERE MaSP=?"),"explicit verified re-import can reclassify an existing SKU");
    ok(ReadinessGate.classify(true,0,0).contains("XÁC MINH"),"legacy SKU not automatically official");
    ok(ReadinessGate.classify(false,4,0).contains("GIÁ"),"no price flagged for warehouse");
    ok(ReadinessGate.classify(false,0,200000).contains("KIỂM KÊ"),"zero stock requires inventory check");
    ok(SalesService.normalize(Map.of("SKU123",2)).get("SKU123")==2,"cart normalization");
    shouldFail(()->SalesService.normalize(Map.of("SKU123",-1)),"negative cart rejected");
    System.out.println("V5.1 OFFLINE RELEASE TESTS: "+count+"/"+count+" PASS; SQL Server not contacted");
  }
}

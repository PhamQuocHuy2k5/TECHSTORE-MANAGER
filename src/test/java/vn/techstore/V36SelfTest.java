package vn.techstore;

import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.zip.ZipFile;

/** Pure repeatable tests, no live SQL Server, no external image fetching. */
public final class V36SelfTest {
 private static int passed=0;
 private static void ok(boolean condition,String label){if(!condition)throw new AssertionError(label);passed++;}
 private static InventoryPro.Product product(String sku,long stock,long purchase,boolean hasImage){
  return new InventoryPro.Product(sku,"Sản phẩm "+sku,"Chuột","Logitech",stock,
      BigDecimal.valueOf(purchase),BigDecimal.valueOf(purchase+250),hasImage,true);
 }
 private static InventoryPro.Sales sales(long units,long revenue,long... weeks){
  if(weeks.length!=12)throw new IllegalArgumentException("test fixture");
  return new InventoryPro.Sales(units,BigDecimal.valueOf(revenue),BigDecimal.valueOf(revenue*7/10),weeks);
 }
 private static InventoryPro.Line line(InventoryPro.Result result,String sku){
  return result.lines().stream().filter(a->a.product().sku().equals(sku)).findFirst().orElseThrow();
 }
 public static void main(String[] ignored)throws Exception{
  var products=List.of(product("A001",5,120,true),product("B001",120,140,true),
      product("C001",3,110,false),product("D001",5,150,false));
  var data=new HashMap<String,InventoryPro.Sales>();
  data.put("A001",sales(120,8000,10,10,10,10,10,10,10,10,10,10,10,10));
  data.put("B001",sales(120,1500,30,0,0,30,0,0,30,0,0,30,0,0));
  data.put("C001",sales(5,500,0,0,0,0,0,0,0,0,2,0,2,1));
  var r=InventoryPro.analyze(products,data,LocalDate.of(2026,11,21),true,7,7);
  ok(r.lines().size()==4,"four SKUs");
  ok(r.totalRevenue().compareTo(BigDecimal.valueOf(10000))==0,"revenue sum");
  ok(line(r,"A001").abc().equals("A"),"ABC A");
  ok(line(r,"B001").abc().equals("B"),"ABC B");
  ok(line(r,"C001").abc().equals("C"),"ABC C");
  ok(line(r,"D001").abc().equals("N/A"),"zero sales not forced into C");
  ok(line(r,"A001").xyz().equals("X"),"stable weekly sales X");
  ok(line(r,"B001").xyz().equals("Z"),"volatile weekly sales Z");
  ok(line(r,"C001").xyz().equals("N/A"),"too few weeks/units do not assign XYZ");
  ok(line(r,"A001").status().equals("NGUY CƠ THIẾU"),"inventory risk");
  ok(line(r,"B001").status().equals("TỒN CAO"),"overstock classification");
  ok(line(r,"C001").status().equals("THIẾU MẪU DỰ BÁO"),"insufficient sample");
  ok(line(r,"D001").status().equals("KHÔNG CÓ DOANH SỐ KỲ"),"no sales is not market forecast");
  ok(line(r,"A001").reorderQuantity()==14,"suggested reorder formula");
  ok(line(r,"C001").reorderQuantity()==null,"no recommendation with thin history");
  ok(r.atRisk()==2,"risk count excludes unknown");
  ok(r.qualityWarnings()==0,"photos do not create inventory quality warnings");
  ok(r.inventoryValue().compareTo(BigDecimal.valueOf(5*120+120*140+3*110+5*150))==0,"inventory estimate");
  var report=InventoryPro.workbook(r);
  ok(report.size()==4,"four Excel sheets");
  ok(report.get(1).rows().size()==4,"detail lines");
  ok(report.get(2).rows().isEmpty(),"no photo-dependent quality warnings");
  Path file=Files.createTempFile("techstore-v36-test-",".xlsx");
  try{
   XlsxExport.write(file,report,true);
   try(ZipFile z=new ZipFile(file.toFile())){
    ok(z.getEntry("xl/worksheets/sheet4.xml")!=null,"fourth sheet in OOXML");
    ok(z.getEntry("xl/charts/chart1.xml")!=null,"chart in exported workbook");
   }
  }finally{Files.deleteIfExists(file);}
  boolean rejects=false;
  try{InventoryPro.analyze(List.of(product("A001",1,1,true),product("A001",1,1,true)),Map.of(),LocalDate.now(),true,7,7);}
  catch(IllegalArgumentException ex){rejects=true;}ok(rejects,"duplicate product SKU rejected");
  rejects=false;
  try{InventoryPro.analyze(products,data,LocalDate.now(),true,0,7);}
  catch(IllegalArgumentException ex){rejects=true;}ok(rejects,"invalid lead time rejected");
  rejects=false;
  try{InventoryPro.analyze(List.of(product("T001",0,1,true)),Map.of("T001",sales(-1,0,new long[12])),LocalDate.now(),true,7,7);}
  catch(IllegalArgumentException ex){rejects=true;}ok(rejects,"negative sales rejected");
  rejects=false;
  try{SalesService.normalize(Map.of("SKU123",1," SKU123 ",2));}
  catch(IllegalArgumentException ex){rejects=true;}ok(rejects,"duplicate normalized cart SKU rejected");
  ok(SalesService.normalize(Map.of("SKU123",2)).get("SKU123")==2,"valid cart remains supported");
  System.out.println("V3.6 PRO OFFLINE TEST PASS "+passed+"/"+passed);
 }
}

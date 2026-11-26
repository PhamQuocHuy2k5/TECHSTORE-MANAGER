package vn.techstore;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
public final class V32SelfTest {
 private static int ok=0;
 static void require(boolean test,String name){if(!test)throw new AssertionError("FAIL "+name);ok++;}
 public static void main(String[] args)throws Exception{
  require(PeriodReports.start(LocalDate.of(2026,11,21),PeriodReports.Grain.WEEK).equals(LocalDate.of(2026,11,16)),"iso Monday week");
  require(PeriodReports.start(LocalDate.of(2027,1,1),PeriodReports.Grain.WEEK).equals(LocalDate.of(2026,12,28)),"cross year week");
  require(PeriodReports.next(LocalDate.of(2026,12,28),PeriodReports.Grain.WEEK).equals(LocalDate.of(2027,1,4)),"cross year next week");
  require(PeriodReports.start(LocalDate.of(2026,11,21),PeriodReports.Grain.QUARTER).equals(LocalDate.of(2026,10,1)),"q4 start");
  require(PeriodReports.previous(LocalDate.of(2026,1,1),PeriodReports.Grain.QUARTER).equals(LocalDate.of(2025,10,1)),"previous q4");
  require(PeriodReports.next(LocalDate.of(2026,12,1),PeriodReports.Grain.MONTH).equals(LocalDate.of(2027,1,1)),"month next");
  require(PeriodReports.start(LocalDate.of(2024,2,29),PeriodReports.Grain.YEAR).equals(LocalDate.of(2024,1,1)),"leap year");
  require(PeriodReports.label(LocalDate.of(2026,4,1),PeriodReports.Grain.QUARTER).equals("Quý 2/2026"),"label quarter");
  var daily=new ArrayList<Object[]>();
  daily.add(new Object[]{LocalDate.of(2026,11,2),new BigDecimal("200000"),new BigDecimal("90000"),1,2});
  daily.add(new Object[]{LocalDate.of(2026,11,4),new BigDecimal("100000"),new BigDecimal("40000"),2,3});
  var buckets=PeriodReports.aggregate(daily,PeriodReports.Grain.WEEK,LocalDate.of(2026,11,2),LocalDate.of(2026,11,16));
  require(buckets.size()==2,"two weeks");
  require(buckets.get(0).revenue().equals(new BigDecimal("300000")),"sum revenue");
  require(buckets.get(0).profit().equals(new BigDecimal("170000")),"profit revenue-cost");
  require(buckets.get(0).orders()==3 && buckets.get(0).items()==5,"aggregate orders and units");
  require(buckets.get(1).revenue().signum()==0,"empty bucket zero");
  int[] empty=new int[84]; var no=InventoryAdvisor.evaluate("RAM001","RAM",8,empty,7,7);
  require(no.suggestedReorder()==null && no.mae()==null,"no data no recommendation");
  int[] history=new int[84];Arrays.fill(history,1);
  var enough=InventoryAdvisor.evaluate("RAM001","RAM",5,history,7,7);
  require(enough.suggestedReorder()!=null && enough.suggestedReorder()==9L,"replenishment 14 less 5");
  require(enough.coverageDays()==5L,"days cover");
  require(enough.mae()==0.0 && enough.wape()==0.0,"zero error constant demand");
  var over=InventoryAdvisor.evaluate("RAM001","RAM",80,history,7,7);
  require(over.suggestedReorder()==0,"no reorder when stocked");
  int[] stale=new int[84];stale[0]=2;stale[1]=2;stale[2]=2;
  require(InventoryAdvisor.evaluate("RAM001","RAM",0,stale,7,7).suggestedReorder()==null,"stale data guarded");
  try{InventoryAdvisor.evaluate("RAM001","RAM",-1,history,7,7);throw new AssertionError("negative stock accepted");}
  catch(IllegalArgumentException expected){ok++;}
  try{InventoryAdvisor.evaluate("RAM001","RAM",5,history,0,7);throw new AssertionError("bad lead accepted");}
  catch(IllegalArgumentException expected){ok++;}
  var b=new PeriodReports.Bucket(LocalDate.of(2026,11,1),LocalDate.of(2026,12,1),"11/2026",new BigDecimal("123000"),new BigDecimal("90000"),2,5);
  var prev=new PeriodReports.Bucket(LocalDate.of(2026,10,1),LocalDate.of(2026,11,1),"10/2026",new BigDecimal("99000"),new BigDecimal("70000"),1,2);
  var report=new PeriodReports.Result(PeriodReports.Grain.MONTH,LocalDate.of(2026,11,21),true,List.of(prev,b),b,prev,List.of());
  var reportSheets=PeriodReports.workbook(report);
  require(reportSheets.size()==3 && reportSheets.get(0).rows().size()==2,"period Excel has three sheets");
  var aiSheets=InventoryAdvisor.workbook(new InventoryAdvisor.Result(LocalDate.of(2026,11,21),7,7,List.of(enough,no)));
  require(aiSheets.size()==2 && aiSheets.get(0).rows().size()==2,"AI Excel has two sheets");
  java.nio.file.Path reportPath=java.nio.file.Files.createTempFile("ts-v32-report-",".xlsx");
  java.nio.file.Path aiPath=java.nio.file.Files.createTempFile("ts-v32-ai-",".xlsx");
  try{
   XlsxExport.write(reportPath,reportSheets,true);
   XlsxExport.write(aiPath,aiSheets,false);
   try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(reportPath.toFile())){
    require(z.getEntry("xl/charts/chart1.xml")!=null,"report XLSX chart embedded");
    require(z.getEntry("xl/worksheets/sheet3.xml")!=null,"report XLSX summary sheet");
   }
   try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(aiPath.toFile())){
    require(z.getEntry("xl/worksheets/sheet2.xml")!=null,"AI XLSX method notes");
   }
  } finally {java.nio.file.Files.deleteIfExists(reportPath);java.nio.file.Files.deleteIfExists(aiPath);}
  System.out.println("V3.2 pure-period + inventory adviser checks: "+ok+" PASS");
 }
}

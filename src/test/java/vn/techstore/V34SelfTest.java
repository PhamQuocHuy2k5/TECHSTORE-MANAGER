package vn.techstore;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.zip.*;

/** Independent offline tests: excludes SQL Server acceptance. */
public final class V34SelfTest {
    static int count=0;
    private static void ok(boolean predicate,String reason){count++;if(!predicate)throw new AssertionError("FAIL "+count+" "+reason);}
    public static void main(String[]args)throws Exception{
        ok(ManagerAssistant.intent("Doanh thu theo tháng này") == ManagerAssistant.Intent.REVENUE,"revenue intent");
        ok(ManagerAssistant.intent("Sản phẩm bán chạy nhất tuần") == ManagerAssistant.Intent.TOP,"top intent");
        ok(ManagerAssistant.intent("Tồn kho còn bao nhiêu") == ManagerAssistant.Intent.INVENTORY,"stock intent");
        ok(ManagerAssistant.intent("Cần nhập thêm sản phẩm nào?") == ManagerAssistant.Intent.RESTOCK,"replenishment intent");
        ok(ManagerAssistant.intent("Kế hoạch marketing đẩy tồn") == ManagerAssistant.Intent.MARKETING,"marketing intent");
        ok(ManagerAssistant.intent("Nhóm tuổi khách hàng") == ManagerAssistant.Intent.AGE,"age intent");
        ok(ManagerAssistant.intent("Báo cáo tự động theo ngày") == ManagerAssistant.Intent.REPORTS,"report intent");
        ok(ManagerAssistant.intent("Có bao nhiêu sản phẩm?") == ManagerAssistant.Intent.PRODUCTS,"products intent");
        ok(ManagerAssistant.intent("Câu hỏi không hợp lệ?")==ManagerAssistant.Intent.HELP,"unknown intent fallback");
        ok(PeriodReports.Grain.valueOf("QUARTER")==PeriodReports.Grain.QUARTER,"quarter grain");
        ok(ScheduledReports.lastCompletedPeriod(LocalDate.of(2026,11,21),PeriodReports.Grain.DAY).equals(LocalDate.of(2026,11,20)),"previous day");
        ok(ScheduledReports.lastCompletedPeriod(LocalDate.of(2026,11,21),PeriodReports.Grain.WEEK).equals(LocalDate.of(2026,11,9)),"previous completed monday");
        ok(ScheduledReports.lastCompletedPeriod(LocalDate.of(2026,11,21),PeriodReports.Grain.MONTH).equals(LocalDate.of(2026,10,1)),"previous month");
        ok(ScheduledReports.lastCompletedPeriod(LocalDate.of(2026,11,21),PeriodReports.Grain.QUARTER).equals(LocalDate.of(2026,7,1)),"previous quarter");
        ok(ScheduledReports.lastCompletedPeriod(LocalDate.of(2026,11,21),PeriodReports.Grain.YEAR).equals(LocalDate.of(2025,1,1)),"previous year");
        boolean bad=false;try{new ScheduledReports.Settings(true,LocalTime.NOON,true,EnumSet.noneOf(PeriodReports.Grain.class));}catch(IllegalArgumentException ex){bad=true;}
        ok(bad,"empty schedule must reject");
        bad=false;try{ManagerAssistant.answer("x".repeat(501),true);}catch(IllegalArgumentException ex){bad=true;}
        ok(bad,"query length control");
        ok(ManagerAssistant.answer("help",true).contains("KHÔNG phải chatbot LLM"),"transparency");
        Path dir=Files.createTempDirectory("techstore-v34-test-");
        try{
            Path workbook=dir.resolve("period.xlsx");
            XlsxExport.write(workbook,List.of(new XlsxExport.Sheet("Xu hướng",new String[]{"Kỳ","Doanh thu"},List.<Object[]>of(new Object[]{"11/2026",12000L}))),true);
            try(ZipFile z=new ZipFile(workbook.toFile())){
                ok(z.getEntry("xl/workbook.xml")!=null,"workbook present");
                ok(z.getEntry("xl/worksheets/sheet1.xml")!=null,"sheet present");
                ok(z.getEntry("xl/charts/chart1.xml")!=null,"chart present");
            }
        }finally{try(var stream=Files.list(dir)){for(Path p:stream.toList())Files.deleteIfExists(p);}Files.deleteIfExists(dir);}
        System.out.println("V34 OFFLINE SELF TEST PASS "+count+"/"+count);
    }
}

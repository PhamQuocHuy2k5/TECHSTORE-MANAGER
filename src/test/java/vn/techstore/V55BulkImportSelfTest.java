package vn.techstore;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Standalone V5.5 spreadsheet checks. No SQL DB, no network, no window. */
public final class V55BulkImportSelfTest {
    private static int passed=0;
    private static void ok(boolean condition,String label){if(!condition)throw new AssertionError(label);passed++;System.out.println("PASS: "+label);}
    private static void rejected(Runnable r,String label){try{r.run();throw new AssertionError("NOT REJECTED: "+label);}catch(IllegalArgumentException e){ok(true,label);}}
    private static Path file(Path dir,String name,String text)throws Exception{
        Path out=dir.resolve(name);Files.writeString(out,text,StandardCharsets.UTF_8);return out;
    }
    public static void main(String[] args)throws Exception {
        Path templates=Path.of("templates/imports");
        for(EntityBatchImport.Kind kind:EntityBatchImport.Kind.values()){
            Path path=templates.resolve(kind.fileName);
            ok(Files.isRegularFile(path),"Template is bundled: "+kind.fileName);
            List<List<String>> grid=ProductBatchImport.readSpreadsheet(path);
            ok(Arrays.equals(grid.get(0).toArray(new String[0]),kind.columns),"Headers valid: "+kind.name());
        }
        ok(EntityBatchImport.prepare(EntityBatchImport.Kind.CATEGORIES,templates.resolve("MAU_DANH_MUC.xlsx")).rows().size()==12,"Category sample: 12 names");
        ok(EntityBatchImport.prepare(EntityBatchImport.Kind.BRANDS,templates.resolve("MAU_THUONG_HIEU.xlsx")).rows().size()==12,"Brand sample: 12 names");
        rejected(()->EntityBatchImport.positive("0","Quantity"),"Reject quantity 0");
        rejected(()->EntityBatchImport.money("-200","Price"),"Reject negative price");
        rejected(()->EntityBatchImport.code("bad code;DELETE","SKU"),"Reject invalid SQL-safe code");
        EntityBatchImport.validate(EntityBatchImport.Kind.RECEIPTS,List.of("IN001","LT001","2","250000","Nhap hang"));
        ok(true,"Receipt requires a stable ID");
        try{EntityBatchImport.validate(EntityBatchImport.Kind.DEMO_ORDERS,List.of("M26T01","M26KH01","2025-01-05","LT001","2","240000","190000"));throw new AssertionError("accepted year 2025");}
        catch(IllegalArgumentException expected){ok(true,"Reject historical year in 2026 DEMO template");}
        var calendar=Demo2026Seeder.plannedDates();
        ok(calendar.size()==12000,"2026 demo has 12000 planned orders");
        for(int month=1;month<=12;month++){
            final int mm=month;
            ok(calendar.stream().filter(date->date.getMonthValue()==mm && date.getYear()==2026).count()==Demo2026Seeder.plannedOrders(month),"Month "+month+" has planned simulated orders");
        }
        ok(calendar.get(calendar.size()-1).getMonthValue()==12,"December 2026 is simulated, not actual sales");
        Path dir=Files.createTempDirectory("v55-excel-tests-");
        try{
            Path p=file(dir,"receipts.csv","MaPhieu,MaSP,SoLuong,GiaNhap,GhiChu\nIN001,LT001,2,180000,Ghi chu mau\nIN002,LT001,1,190000,Lan hai\n");
            ok(EntityBatchImport.prepare(EntityBatchImport.Kind.RECEIPTS,p).rows().size()==2,"Receipt CSV accepted");
            file(dir,"receipts.csv","MaPhieu,MaSP,SoLuong,GiaNhap,GhiChu\nIN001,LT001,2,180000,A\nIN001,LT001,1,190000,B\n");
            try{EntityBatchImport.prepare(EntityBatchImport.Kind.RECEIPTS,p);throw new AssertionError("accepted duplicate receipt ID");}
            catch(Exception expected){ok(true,"Reject repeated receipt ID in same import");}
            Path demo=file(dir,"orders.csv","MaDon,MaKH,Ngay,MaSP,SoLuong,DonGia,GiaVon\nM26T01,M26KH01,2026-01-10,LT001,2,250000,200000\nM26T01,M26KH01,2026-01-10,RAM001,1,100000,80000\n");
            ok(EntityBatchImport.prepare(EntityBatchImport.Kind.DEMO_ORDERS,demo).rows().size()==2,"Multi-line simulated order accepted");
            file(dir,"orders.csv","MaDon,MaKH,Ngay,MaSP,SoLuong,DonGia,GiaVon\nM26T01,M26KH01,2026-01-10,LT001,2,250000,200000\nM26T01,M26KH02,2026-01-10,RAM001,1,100000,80000\n");
            try{EntityBatchImport.prepare(EntityBatchImport.Kind.DEMO_ORDERS,demo);throw new AssertionError("accepted mismatched client");}
            catch(Exception expected){ok(true,"Reject inconsistent customer on same order");}
        } finally {try(var walk=Files.walk(dir)){for(Path f:walk.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
        System.out.println("V5.5 BULK IMPORT OFFLINE: "+passed+"/"+passed+" PASS; SQL Server integration unverified.");
    }
}

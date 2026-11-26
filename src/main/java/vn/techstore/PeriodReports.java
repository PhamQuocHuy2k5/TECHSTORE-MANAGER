package vn.techstore;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/** SQL-backed chronological reports. Half-open boundaries avoid datetime off-by-one bugs. */
public final class PeriodReports {
    private PeriodReports() {}
    public enum Grain {
        DAY("Ngày",30), WEEK("Tuần (T2–CN)",12), MONTH("Tháng",12), QUARTER("Quý",8), YEAR("Năm",5);
        public final String label; public final int count;
        Grain(String label,int count){this.label=label;this.count=count;}
        @Override public String toString(){return label;}
    }
    public record Bucket(LocalDate start, LocalDate end, String label,
                         BigDecimal revenue, BigDecimal cost, long orders, long items) {
        public BigDecimal profit(){return revenue.subtract(cost);}
    }
    public record Result(Grain grain, LocalDate anchor, boolean synthetic, List<Bucket> trend,
                         Bucket selected, Bucket previous, List<Object[]> top) {}
    public static LocalDate start(LocalDate day, Grain grain){
        return switch(grain){
            case DAY -> day;
            case WEEK -> day.with(java.time.DayOfWeek.MONDAY);
            case MONTH -> day.withDayOfMonth(1);
            case QUARTER -> day.withMonth(((day.getMonthValue()-1)/3)*3+1).withDayOfMonth(1);
            case YEAR -> day.withDayOfYear(1);
        };
    }
    public static LocalDate next(LocalDate start, Grain grain){
        return switch(grain){case DAY -> start.plusDays(1);case WEEK -> start.plusWeeks(1);case MONTH -> start.plusMonths(1);case QUARTER -> start.plusMonths(3);case YEAR -> start.plusYears(1);};
    }
    public static LocalDate previous(LocalDate start, Grain grain){
        return switch(grain){case DAY -> start.minusDays(1);case WEEK -> start.minusWeeks(1);case MONTH -> start.minusMonths(1);case QUARTER -> start.minusMonths(3);case YEAR -> start.minusYears(1);};
    }
    public static String label(LocalDate start,Grain grain){
        return switch(grain){
            case DAY -> String.format("%02d/%02d/%04d",start.getDayOfMonth(),start.getMonthValue(),start.getYear());
            case WEEK -> "Từ "+start.getDayOfMonth()+"/"+start.getMonthValue()+"/"+start.getYear();
            case MONTH -> String.format("%02d/%04d",start.getMonthValue(),start.getYear());
            case QUARTER -> "Quý "+((start.getMonthValue()-1)/3+1)+"/"+start.getYear();
            case YEAR -> ""+start.getYear();
        };
    }
    static Bucket zero(LocalDate start,Grain grain){return new Bucket(start,next(start,grain),label(start,grain),BigDecimal.ZERO,BigDecimal.ZERO,0,0);}
    /** Pure bucketing helper; input rows are {day, revenue, cost, distinct orders, sold units}. */
    public static List<Bucket> aggregate(List<Object[]> daily, Grain grain, LocalDate first, LocalDate until){
        TreeMap<LocalDate,BigDecimal[]> values=new TreeMap<>();
        for(LocalDate day=first;day.isBefore(until);day=next(day,grain))
            values.put(day,new BigDecimal[]{BigDecimal.ZERO,BigDecimal.ZERO,BigDecimal.ZERO,BigDecimal.ZERO});
        for(Object[] row:daily){
            LocalDate day=toDate(row[0]); LocalDate bucket=start(day,grain);
            BigDecimal[] target=values.get(bucket); if(target==null)continue;
            for(int i=0;i<4;i++) if(row[i+1]!=null)target[i]=target[i].add(asDecimal(row[i+1]));
        }
        List<Bucket> result=new ArrayList<>();
        for(var entry:values.entrySet()){
            BigDecimal[] v=entry.getValue();LocalDate start=entry.getKey();
            result.add(new Bucket(start,next(start,grain),label(start,grain),v[0],v[1],v[2].longValueExact(),v[3].longValueExact()));
        }
        return result;
    }
    public static LocalDate toDate(Object value){
        if(value instanceof java.sql.Date d)return d.toLocalDate();
        if(value instanceof LocalDate d)return d;
        if(value instanceof java.sql.Timestamp t)return t.toLocalDateTime().toLocalDate();
        return LocalDate.parse(String.valueOf(value).substring(0,10));
    }
    public static BigDecimal asDecimal(Object value){return value instanceof BigDecimal bd?bd:new BigDecimal(value.toString());}
    public static Result load(Grain grain,LocalDate anchor,boolean demo)throws Exception{
        LocalDate selectedStart=start(anchor,grain),selectedEnd=next(selectedStart,grain);
        LocalDate first=selectedStart;for(int i=0;i<grain.count-1;i++)first=previous(first,grain);
        LocalDate from=previous(first,grain); // previous interval for comparison even if outside trend
        List<Object[]> daily=Db.query("SELECT o.Ngay,COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),0),"+
             "COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon),0),"+
             "COUNT(DISTINCT o.MaDon),COALESCE(SUM(CAST(d.SoLuong AS bigint)),0) "+
             "FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon "+
             "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? "+
             "GROUP BY o.Ngay ORDER BY o.Ngay",demo,Date.valueOf(from),Date.valueOf(selectedEnd));
        List<Bucket> trend=aggregate(daily,grain,first,selectedEnd);
        List<Bucket> lastTwo=aggregate(daily,grain,previous(selectedStart,grain),selectedEnd);
        Bucket selected=trend.get(trend.size()-1),previous=lastTwo.get(0);
        List<Object[]> top=Db.query("SELECT TOP 10 p.MaSP,p.TenSanPham,"+
             "SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),"+
             "SUM(CAST(d.SoLuong AS decimal(28,0))*(d.DonGia-d.GiaVon)) "+
             "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
             "JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP "+
             "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? "+
             "GROUP BY p.MaSP,p.TenSanPham ORDER BY SUM(CAST(d.SoLuong AS bigint)) DESC,p.MaSP",
             demo,Date.valueOf(selectedStart),Date.valueOf(selectedEnd));
        return new Result(grain,anchor,demo,List.copyOf(trend),selected,previous,top);
    }
    public static List<XlsxExport.Sheet> workbook(Result r){
        List<Object[]> trend=new ArrayList<>();
        for(Bucket b:r.trend)trend.add(new Object[]{b.label,b.revenue,b.cost,b.profit(),b.orders,b.items});
        String source=r.synthetic?"MÔ PHỎNG":"KHÔNG MÔ PHỎNG";
        List<Object[]> summary=List.of(
           new Object[]{"Loại dữ liệu",source},new Object[]{"Kỳ",r.grain.label},
           new Object[]{"Từ ngày",r.selected.start.toString()},new Object[]{"Đến trước",r.selected.end.toString()},
           new Object[]{"Doanh thu kỳ",r.selected.revenue},new Object[]{"Giá vốn kỳ",r.selected.cost},
           new Object[]{"Lợi nhuận gộp",r.selected.profit()},new Object[]{"Số đơn",r.selected.orders},
           new Object[]{"Số lượng bán",r.selected.items},new Object[]{"Doanh thu kỳ trước",r.previous.revenue});
        return List.of(new XlsxExport.Sheet("Xu hướng",new String[]{"Kỳ","Doanh thu","Giá vốn","Lãi gộp","Số đơn","Số lượng"},trend),
           new XlsxExport.Sheet("Top sản phẩm",new String[]{"SKU","Tên sản phẩm","Đã bán","Doanh thu","Lãi gộp"},r.top),
           new XlsxExport.Sheet("Tổng quan",new String[]{"Chỉ số","Giá trị"},summary));
    }
}

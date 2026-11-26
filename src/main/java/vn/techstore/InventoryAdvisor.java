package vn.techstore;

import java.sql.Date;
import java.time.*;
import java.util.*;

/** Explainable statistical demand baseline, no LLM, no external API, no unverified promises. */
public final class InventoryAdvisor {
    private InventoryAdvisor(){}
    public static final String MODEL_VERSION="TS-WMA-1.0";
    public record Advice(String sku,String name,long onHand,int units28,int activeDays56,
                         double dailyForecast,Double mae,Double wape,Long coverageDays,
                         Long suggestedReorder,String status,String reason){}
    public record Result(LocalDate analysisDate,int leadDays,int safetyDays,List<Advice> advice,boolean synthetic){
        public Result(LocalDate date,int lead,int safety,List<Advice> rows){this(date,lead,safety,rows,false);}
    }
    public static Advice evaluate(String sku,String name,long stock,int[] daily,int lead,int buffer){
        if(daily.length!=84)throw new IllegalArgumentException("Cần chính xác 84 ngày dữ liệu");
        if(stock<0)throw new IllegalArgumentException("Tồn kho âm không hợp lệ");
        if(lead<1||lead>90||buffer<0||buffer>90)throw new IllegalArgumentException("Thời gian bổ sung ngoài giới hạn");
        int unitsRecent=0,unitsPrior=0,distinct=0;
        for(int i=28;i<56;i++){unitsPrior+=daily[i];if(daily[i]>0)distinct++;}
        for(int i=56;i<84;i++){unitsRecent+=daily[i];if(daily[i]>0)distinct++;}
        if(distinct<3||unitsRecent<3){
            return new Advice(sku,name,stock,unitsRecent,distinct,0,null,null,null,null,
              "THIẾU DỮ LIỆU","<3 ngày có bán trong 56 ngày hoặc <3 sản phẩm bán 28 ngày gần nhất; không dự báo/đặt hàng tự động");
        }
        double recentRate=unitsRecent/28.0,priorRate=unitsPrior/28.0;
        // Weighted moving averages: recent period 70%, previous period 30%.
        double forecast=0.7*recentRate+0.3*priorRate;
        double errors=0,totalObserved=0;
        for(int i=70;i<84;i++){
            int recentWindow=0, previousWindow=0;
            for(int j=i-28;j<i;j++)recentWindow+=daily[j];
            for(int j=i-56;j<i-28;j++)previousWindow+=daily[j];
            double predicted=0.7*(recentWindow/28.0)+0.3*(previousWindow/28.0);
            errors+=Math.abs(predicted-daily[i]);totalObserved+=daily[i];
        }
        double mae=errors/14.0;Double wape=totalObserved>0?errors/totalObserved:null;
        long days=Math.max(0,(long)Math.floor(stock/forecast));
        long desired=(long)Math.ceil(forecast*(lead+buffer));
        long reorder=Math.max(0,desired-stock);
        String status=reorder>0?"CẦN XEM XÉT NHẬP":days<=lead+buffer+7?"THEO DÕI SÁT":"ỔN ĐỊNH";
        String reason="Bán 28 ngày: "+unitsRecent+"; 28 ngày trước: "+unitsPrior+
          "; nhu cầu/ngày=70% kỳ gần + 30% kỳ trước; tồn hiện tại="+stock+
          "; mức mục tiêu=ceil(nhu cầu/ngày × ("+lead+"+"+buffer+" ngày)). Đề xuất cần nhân viên duyệt.";
        return new Advice(sku,name,stock,unitsRecent,distinct,forecast,mae,wape,days,reorder,status,reason);
    }
    public static Result load(int leadDays,int safetyDays)throws Exception{return load(leadDays,safetyDays,false);}
    public static Result load(int leadDays,int safetyDays,boolean demo)throws Exception{
        if(leadDays<1||leadDays>90||safetyDays<0||safetyDays>90)throw new IllegalArgumentException("Giới hạn: giao hàng 1–90 ngày, an toàn 0–90 ngày");
        LocalDate today=demo?Demo2026Seeder.AS_OF.plusDays(1):LocalDate.now(); LocalDate from=today.minusDays(84);
        List<Object[]> stock=demo?Demo2026View.products().stream().map(r->new Object[]{r[0],r[1],r[4]}).toList():Db.query("SELECT p.MaSP,p.TenSanPham,"+
            "CASE WHEN p.IsDemo=1 THEN CAST(0 AS bigint) ELSE CAST(p.TonDau AS bigint)-COALESCE(s.sold,0) END "+
            "FROM dbo.DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) sold "+
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? GROUP BY d.MaSP) s ON s.MaSP=p.MaSP "+
            "WHERE (p.DangKinhDoanh=1 OR ?=1) AND p.IsDemo=? ORDER BY p.MaSP",demo,demo,demo);
        List<Object[]> sales=Db.query("SELECT d.MaSP,o.Ngay,SUM(d.SoLuong) FROM dbo.DemoOrderDetails d "+
            "JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH' "+
            "AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? GROUP BY d.MaSP,o.Ngay",
            demo,Date.valueOf(from),Date.valueOf(today));
        Map<String,int[]> series=new HashMap<>();
        for(Object[] row:sales){
            String sku=row[0].toString();LocalDate day=PeriodReports.toDate(row[1]);
            int idx=(int)java.time.temporal.ChronoUnit.DAYS.between(from,day);
            if(idx>=0&&idx<84)series.computeIfAbsent(sku,k->new int[84])[idx]=((Number)row[2]).intValue();
        }
        List<Advice> all=new ArrayList<>();
        for(Object[] row:stock){
            String sku=row[0].toString();long remaining=((Number)row[2]).longValue();
            if(remaining<0)throw new IllegalStateException("Tồn kho âm với SKU "+sku+" — cần đối soát trước khi phân tích");
            Advice advice=evaluate(sku,Objects.toString(row[1],""),remaining,series.getOrDefault(sku,new int[84]),leadDays,safetyDays);
            if(demo)advice=new Advice(advice.sku(),advice.name(),remaining,advice.units28(),advice.activeDays56(),
                advice.dailyForecast(),advice.mae(),advice.wape(),null,null,"DEMO - KHÔNG ĐỀ XUẤT NHẬP",
                "Chỉ số liệu mô phỏng. Tồn kho chưa kiểm kê; không thể đề xuất nhập thật. "+advice.reason());
            all.add(advice);
        }
        all.sort(Comparator.comparingInt((Advice a)->a.suggestedReorder!=null&&a.suggestedReorder>0?0:a.suggestedReorder==null?2:1)
                 .thenComparing(a->a.coverageDays==null?Long.MAX_VALUE:a.coverageDays).thenComparing(Advice::sku));
        return new Result(demo?Demo2026Seeder.AS_OF:today,leadDays,safetyDays,List.copyOf(all),demo);
    }
    public static List<XlsxExport.Sheet> workbook(Result r){
        List<Object[]> rows=new ArrayList<>();
        for(Advice a:r.advice)rows.add(new Object[]{a.sku,a.name,a.onHand,a.units28,a.activeDays56,
             a.suggestedReorder==null?"Không đủ dữ liệu":Math.round(a.dailyForecast*1000)/1000.0,
             a.coverageDays==null?"—":a.coverageDays,
             a.suggestedReorder==null?"Chưa có":a.suggestedReorder,
             a.mae==null?"—":Math.round(a.mae*1000)/1000.0,
             a.wape==null?"—":Math.round(a.wape*10000)/100.0,a.status,a.reason});
        return List.of(new XlsxExport.Sheet("AI tồn kho",new String[]{"SKU","Sản phẩm","Tồn hiện tại","Bán 28 ngày","Ngày có bán 56 ngày","Dự báo/ngày","Số ngày đủ hàng","Đề xuất nhập","MAE","WAPE (%)","Trạng thái","Giải thích"},rows),
             new XlsxExport.Sheet("Phương pháp",new String[]{"Tham số","Giá trị"},List.of(
                new Object[]{"Nguồn dự báo",r.synthetic()?"DEMO / MÔ PHỎNG - KHÔNG CÓ KHUYẾN NGHỊ NHẬP THẬT":
                    "Chỉ đơn vận hành đã hoàn thành; tồn theo sổ cần đối chiếu kiểm kê"},
                new Object[]{"Ngày phân tích",r.analysisDate.toString()},
                new Object[]{"Thời gian giao hàng (ngày)",r.leadDays},
                new Object[]{"Dự phòng an toàn (ngày)",r.safetyDays},
                new Object[]{"Phiên bản mô hình",MODEL_VERSION},
                new Object[]{"Thuật toán","Weighted Moving Average: 70% doanh số 28 ngày gần + 30% 28 ngày trước"},
                new Object[]{"Sai số MAE","Walk-forward 14 ngày; mỗi ngày đánh giá cùng WMA 70/30 của hai cửa sổ 28 ngày trước"},
                new Object[]{"Sai số WAPE","Tổng sai số tuyệt đối / tổng nhu cầu 14 ngày; không xác định nếu mẫu số = 0"},
                new Object[]{"Đề xuất nhập","max(0, ceil(dự báo/ngày × (thời gian giao hàng + dự phòng)) - tồn)"},
                new Object[]{"Quy trình","Chỉ hỗ trợ quyết định; nhân viên phải duyệt, không tự tạo phiếu nhập"})));
    }
}

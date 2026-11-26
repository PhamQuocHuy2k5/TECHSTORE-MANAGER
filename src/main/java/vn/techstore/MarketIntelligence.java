package vn.techstore;

import java.math.*;
import java.sql.Date;
import java.time.*;
import java.util.*;
import java.util.stream.*;

/** Transparent business rules and opt-in research. Does NOT infer actual market demand from demo sales. */
public final class MarketIntelligence {
    private MarketIntelligence(){}
    public static final String VERSION="TS-BI-RULES-1.0";
    public static final int MIN_GROUP=5;
    public static final String[] AGE_GROUPS={"18-24","25-34","35-44","45+"};
    private static final MathContext MC=new MathContext(16);
    public record Product(String sku,String name,String category,String brand,long stock,
       long sold,BigDecimal revenue,BigDecimal cost,BigDecimal unitPrice,BigDecimal unitCost,
       Long daysSinceSale,Double coverageDays,Long reorderSuggestion,String classification,
       String priority,String marketing,String explanation,Double safeDiscountPct){}
    public record Segment(String label,long buyers,long units,BigDecimal revenue){}
    public record Survey(String category,long responses,double meanInterest){}
    public record AgeCategory(String group,String category,long buyers,long units,BigDecimal revenue){}
    public record Week(LocalDate start,long units,BigDecimal revenue){}
    public record Result(int days,boolean synthetic,LocalDate end,List<Product> products,
       List<Segment> categories,List<Segment> ageGroups,List<AgeCategory> ageCategories,List<Survey> surveys,
       List<Week> weeks,long customersWithConsent,long buyersTotal,long surveyResponses){}

    public static boolean validAgeGroup(String age){return Arrays.asList(AGE_GROUPS).contains(age);}
    public static String classification(long stock,long sold30,long soldPeriod,int days,Double coverage,int leadDays){
        if(stock<0)throw new IllegalArgumentException("Tồn âm phải đối chiếu trước khi phân tích");
        if(days<30||leadDays<1)throw new IllegalArgumentException("Kỳ và thời gian giao hàng không hợp lệ");
        if(stock==0&&sold30>=3)return "HẾT HÀNG / ƯU TIÊN NHẬP";
        if(stock>=10&&sold30==0)return "ĐẨY TỒN - KIỂM TRA";
        if(stock>=10&&sold30<=2&&soldPeriod<=Math.max(3,days/30*2))return "BÁN CHẬM";
        if(coverage!=null&&sold30>=3&&coverage<=leadDays+7)return "ƯU TIÊN NHẬP";
        if(stock>0&&soldPeriod>=10)return "CÓ NHU CẦU - THEO DÕI";
        return "CHƯA ĐỦ BẰNG CHỨNG";
    }
    /** Safe ceiling to preserve 5% merchandise gross margin BEFORE fees, freight, tax. Never automatic discount. */
    public static Double safeDiscount(BigDecimal price,BigDecimal cost){
        if(price==null||cost==null||price.signum()<=0||cost.signum()<=0||price.compareTo(cost)<=0)return null;
        BigDecimal minSellingPrice=cost.divide(new BigDecimal("0.95"),8,RoundingMode.HALF_UP);
        BigDecimal fraction=BigDecimal.ONE.subtract(minSellingPrice.divide(price,8,RoundingMode.HALF_UP));
        if(fraction.signum()<=0)return 0.0;
        return Math.min(10.0,fraction.multiply(new BigDecimal("100")).doubleValue());
    }
    public static Product evaluate(String sku,String name,String category,String brand,long stock,long sold,
        long sold30,BigDecimal revenue,BigDecimal cost,BigDecimal unitPrice,BigDecimal unitCost,
        Long daysSinceSale,int days,InventoryAdvisor.Advice forecast){
        Double cover=null;Long suggested=null;
        if(forecast!=null&&forecast.suggestedReorder()!=null){
            cover=forecast.coverageDays()==null?null:(double)forecast.coverageDays();
            suggested=forecast.suggestedReorder();
        }
        String cls=classification(stock,sold30,sold,days,cover,7);
        String priority=cls.contains("ƯU TIÊN NHẬP")?"CAO":cls.contains("ĐẨY TỒN")?"CAO":
               cls.contains("BÁN CHẬM")?"TRUNG BÌNH":"THEO DÕI";
        Double discount=safeDiscount(unitPrice,unitCost);
        String idea=switch(cls){
            case "ĐẨY TỒN - KIỂM TRA" -> "Rà soát sai lệch dữ liệu/khả năng bán; thử combo phụ kiện, trưng bày nổi bật, nội dung hướng dẫn sử dụng; đo tỷ lệ bán tăng sau chiến dịch.";
            case "BÁN CHẬM" -> "Chạy chiến dịch thử nghiệm nhỏ, ghép combo với hàng bán chạy; đánh giá tồn và biên lợi nhuận sau 2 tuần.";
            case "ƯU TIÊN NHẬP", "HẾT HÀNG / ƯU TIÊN NHẬP" -> "Kiểm tra nguồn cung và thời gian giao; ưu tiên bổ sung sau duyệt, tránh quảng cáo khi chưa có hàng.";
            case "CÓ NHU CẦU - THEO DÕI" -> "Theo dõi nhu cầu và chuẩn bị kế hoạch bổ sung; thử giới thiệu sản phẩm liên quan.";
            default -> "Chưa nên quyết định tồn kho/marketing dựa riêng trên dữ liệu hiện tại; thu thập thêm giao dịch và khảo sát.";
        };
        String reason="Trong "+days+" ngày: bán "+sold+"; 30 ngày gần: "+sold30+
            "; tồn hiện tại "+stock+"; "+(daysSinceSale==null?"không có bán trong kỳ":
            "lần bán gần nhất cách "+daysSinceSale+" ngày")+". "+
            (forecast==null||forecast.suggestedReorder()==null?"Dự báo chưa đủ dữ liệu; không tự đề nghị nhập.":
            "Đề xuất tham khảo "+forecast.suggestedReorder()+" chiếc dựa trên dự báo TS-WMA-1.0 và lead time 7+7 ngày.")+
            " Không phải khảo sát thị trường ngoài cửa hàng.";
        return new Product(sku,name,category,brand,stock,sold,revenue,cost,unitPrice,unitCost,
            daysSinceSale,cover,suggested,cls,priority,idea,reason,discount);
    }
    private static long num(Object o){return o==null?0:((Number)o).longValue();}
    private static BigDecimal dec(Object o){return o==null?BigDecimal.ZERO:PeriodReports.asDecimal(o);}
    private static String txt(Object o){return Objects.toString(o,"");}
    /** Queries never mix synthetic/non-synthetic sales for estimates. Stock is physical aggregate for all orders. */
    public static Result load(int days,boolean demo)throws Exception{
        if(days!=30&&days!=90&&days!=180)throw new IllegalArgumentException("Chỉ hỗ trợ 30, 90, 180 ngày");
        LocalDate today=demo?Demo2026Seeder.AS_OF:LocalDate.now(),start=today.minusDays(days-1),forecastFrom=today.minusDays(83);
        LocalDate from=start.isBefore(forecastFrom)?start:forecastFrom;
        List<Object[]> items=demo?Demo2026View.products().stream().map(r->new Object[]{r[0],r[1],r[2],r[3],r[4],r[6],r[5]}).toList():Db.query("SELECT p.MaSP,p.TenSanPham,p.DanhMuc,p.ThuongHieu,"+
            "CAST(p.TonDau AS bigint)-COALESCE(x.sold,0),p.GiaBan,p.GiaNhap "+
            "FROM dbo.DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) sold "+
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? GROUP BY d.MaSP) x ON x.MaSP=p.MaSP "+
            "WHERE (p.DangKinhDoanh=1 OR ?=1) AND p.IsDemo=? ORDER BY p.MaSP",demo,demo,demo);
        List<Object[]> sales=Db.query("SELECT d.MaSP,o.Ngay,SUM(CAST(d.SoLuong AS bigint)),"+
            "SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),"+
            "SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) "+
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? "+
            "GROUP BY d.MaSP,o.Ngay",demo,Date.valueOf(from),Date.valueOf(today.plusDays(1)));
        Map<String,List<Object[]>> perSku=new HashMap<>();
        TreeMap<LocalDate,Object[]> perWeek=new TreeMap<>();
        for(Object[] row:sales){
            String sku=txt(row[0]);LocalDate date=PeriodReports.toDate(row[1]);
            perSku.computeIfAbsent(sku,k->new ArrayList<>()).add(row);
            if(!date.isBefore(start)){
                LocalDate monday=date.with(java.time.DayOfWeek.MONDAY);
                Object[] w=perWeek.computeIfAbsent(monday,k->new Object[]{0L,BigDecimal.ZERO});
                w[0]=num(w[0])+num(row[2]);w[1]=dec(w[1]).add(dec(row[3]));
            }
        }
        List<Product> products=new ArrayList<>();Map<String,long[]> catUnits=new HashMap<>();Map<String,BigDecimal> catRev=new HashMap<>();
        for(Object[] item:items){
            String sku=txt(item[0]);long stock=num(item[4]);
            if(stock<0)throw new IllegalStateException("Tồn kho âm với SKU "+sku+"; dừng phân tích để đối soát");
            int[] daily84=new int[84];long sold=0,sold30=0;BigDecimal revenue=BigDecimal.ZERO,cost=BigDecimal.ZERO;
            Long age=null;
            for(Object[] s:perSku.getOrDefault(sku,List.of())){
                LocalDate date=PeriodReports.toDate(s[1]);long q=num(s[2]);
                long diff=java.time.temporal.ChronoUnit.DAYS.between(date,today);
                if(diff>=0&&diff<84){int idx=83-(int)diff;daily84[idx]=Math.toIntExact(Math.addExact(daily84[idx],q));}
                if(!date.isBefore(start)){
                    sold+=q;revenue=revenue.add(dec(s[3]));cost=cost.add(dec(s[4]));
                    if(age==null||diff<age)age=diff;
                }
                if(diff>=0&&diff<30)sold30+=q;
            }
            InventoryAdvisor.Advice fc=InventoryAdvisor.evaluate(sku,txt(item[1]),stock,daily84,7,7);
            Product p=evaluate(sku,txt(item[1]),txt(item[2]),txt(item[3]),stock,sold,sold30,revenue,cost,dec(item[5]),dec(item[6]),age,days,fc);
            products.add(p);catUnits.computeIfAbsent(p.category,k->new long[1])[0]+=sold;
            catRev.merge(p.category,revenue,BigDecimal::add);
        }
        products.sort(Comparator.comparing((Product p)->"CAO".equals(p.priority)?0:"TRUNG BÌNH".equals(p.priority)?1:2)
            .thenComparing(Comparator.comparingLong(Product::stock).reversed()).thenComparing(Product::sku));
        List<Segment> categories=catUnits.entrySet().stream().map(e->new Segment(e.getKey(),0,e.getValue()[0],catRev.get(e.getKey())))
            .sorted(Comparator.comparing(Segment::revenue).reversed()).toList();
        // Only age groups voluntarily supplied with explicit consent; suppression for groups with <5 distinct buyers.
        List<Object[]> age=Db.query("SELECT s.AgeGroup,COUNT(DISTINCT o.MaKH),"+
            "SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) "+
            "FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon "+
            "JOIN dbo.DemoCustomerSegments s ON s.MaKH=o.MaKH AND s.Consent=1 AND s.AgeGroup IS NOT NULL "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? "+
            "GROUP BY s.AgeGroup",demo,Date.valueOf(start),Date.valueOf(today.plusDays(1)));
        List<Segment> ageGroups=new ArrayList<>();long buyerTotal=0;
        for(Object[] a:age){buyerTotal+=num(a[1]);if(num(a[1])>=MIN_GROUP)
            ageGroups.add(new Segment(txt(a[0]),num(a[1]),num(a[2]),dec(a[3])));}
        ageGroups.sort(Comparator.comparing(Segment::revenue).reversed());
        List<Object[]> ageCategoryRows=Db.query("SELECT s.AgeGroup,p.DanhMuc,COUNT(DISTINCT o.MaKH),"+
            "SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) "+
            "FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon "+
            "JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP "+
            "JOIN dbo.DemoCustomerSegments s ON s.MaKH=o.MaKH AND s.Consent=1 AND s.AgeGroup IS NOT NULL "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? "+
            "GROUP BY s.AgeGroup,p.DanhMuc",demo,Date.valueOf(start),Date.valueOf(today.plusDays(1)));
        List<AgeCategory> ageCategories=new ArrayList<>();
        for(Object[] a:ageCategoryRows)if(num(a[2])>=MIN_GROUP)
            ageCategories.add(new AgeCategory(txt(a[0]),txt(a[1]),num(a[2]),num(a[3]),dec(a[4])));
        ageCategories.sort(Comparator.comparing(AgeCategory::revenue).reversed());
        long consents=Db.scalarLong("SELECT COUNT(*) FROM dbo.DemoCustomerSegments WHERE Consent=1 AND AgeGroup IS NOT NULL");
        List<Object[]> surveyRows=Db.query("SELECT Category,COUNT(*),AVG(CAST(InterestScore AS float)) "+
            "FROM dbo.DemoMarketSurveys WHERE Consent=1 AND IsSynthetic=? AND RecordedAt>=? AND RecordedAt<? GROUP BY Category",demo,Date.valueOf(start),Date.valueOf(today.plusDays(1)));
        List<Survey> surveys=new ArrayList<>();long surveyTotal=0;
        for(Object[] a:surveyRows){surveyTotal+=num(a[1]);if(num(a[1])>=MIN_GROUP)
            surveys.add(new Survey(txt(a[0]),num(a[1]),((Number)a[2]).doubleValue()));}
        surveys.sort(Comparator.comparingDouble(Survey::meanInterest).reversed());
        List<Week> weeks=perWeek.entrySet().stream().map(e->new Week(e.getKey(),num(e.getValue()[0]),dec(e.getValue()[1]))).toList();
        return new Result(days,demo,today,List.copyOf(products),categories,List.copyOf(ageGroups),List.copyOf(ageCategories),List.copyOf(surveys),weeks,consents,buyerTotal,surveyTotal);
    }
    public static List<XlsxExport.Sheet> workbook(Result r){
        List<Object[]> products=new ArrayList<>();
        for(Product p:r.products)products.add(new Object[]{p.sku,p.name,p.category,p.stock,p.sold,p.revenue,p.cost,p.revenue.subtract(p.cost),p.classification,p.priority,p.reorderSuggestion==null?"Không đủ dữ liệu":p.reorderSuggestion,p.marketing,p.explanation,p.safeDiscountPct==null?"Chưa tính":Math.round(p.safeDiscountPct*10)/10.0});
        List<Object[]> cat=new ArrayList<>();for(Segment s:r.categories)cat.add(new Object[]{s.label,s.units,s.revenue});
        List<Object[]> ages=new ArrayList<>();for(Segment s:r.ageGroups)ages.add(new Object[]{s.label,s.buyers,s.units,s.revenue});
        List<Object[]> weeks=new ArrayList<>();int weekNo=0;
        for(Week w:r.weeks)weeks.add(new Object[]{++weekNo,w.revenue,w.start.toString(),w.units});
        List<Object[]> ageCategoryRows=new ArrayList<>();for(AgeCategory a:r.ageCategories)
           ageCategoryRows.add(new Object[]{a.group,a.category,a.buyers,a.units,a.revenue});
        List<Object[]> survey=new ArrayList<>();for(Survey s:r.surveys)survey.add(new Object[]{s.category,s.responses,s.meanInterest});
        List<Object[]> explanations=List.of(
          new Object[]{"Phiên bản quy tắc",VERSION},new Object[]{"Nguồn",r.synthetic?"Dữ liệu DEMO (mô phỏng)":"IsSynthetic=0; chưa xác nhận nguồn độc lập"},
          new Object[]{"Ngày phân tích",r.end.toString()},new Object[]{"Khoảng thời gian (ngày)",r.days},
          new Object[]{"Đề xuất marketing","Thử nghiệm; không thực hiện giảm giá hoặc liên hệ tự động"},
          new Object[]{"Chiết khấu an toàn","Trần tham khảo tối đa 10% và còn >=5% biên lợi nhuận gộp trước vận chuyển, phí, thuế; phải duyệt"},
          new Object[]{"Khảo sát thị trường","Chỉ phản hồi tự nguyện được lưu; không đại diện thị trường bên ngoài"},
          new Object[]{"Số phản hồi khảo sát",r.surveyResponses},
          new Object[]{"Nhóm tuổi","Chỉ hiển thị nhóm có >=5 người mua khác nhau đã tự khai và đồng ý"},
          new Object[]{"Không suy luận độ tuổi","Không dự đoán từ tên hoặc mã khách hàng"},
          new Object[]{"Đề xuất nhập","Phụ thuộc mô hình WMA với điều kiện đủ dữ liệu; cần phê duyệt"});
        return List.of(
           new XlsxExport.Sheet("Doanh thu tuần",new String[]{"STT tuần","Doanh thu","Tuần bắt đầu","Số lượng"},weeks),
           MarketingPlanner.worksheet(MarketingPlanner.propose(r)),
           new XlsxExport.Sheet("Hành động theo SKU",new String[]{"SKU","Sản phẩm","Danh mục","Tồn","Bán trong kỳ","Doanh thu","Giá vốn","Lãi gộp","Phân loại","Ưu tiên","Đề xuất nhập","Kế hoạch marketing","Giải thích","Trần giảm (%)"},products),
           new XlsxExport.Sheet("Danh mục",new String[]{"Danh mục","SL bán","Doanh thu"},cat),
           new XlsxExport.Sheet("Nhóm tuổi có đồng ý",new String[]{"Nhóm tuổi","Số khách","Số lượng bán","Doanh thu"},ages),
           new XlsxExport.Sheet("Tuổi theo danh mục",new String[]{"Nhóm tuổi","Danh mục","Số khách","Số lượng","Doanh thu"},ageCategoryRows),
           new XlsxExport.Sheet("Khảo sát tự nguyện",new String[]{"Danh mục quan tâm","Số phản hồi","Mức quan tâm trung bình (1-5)"},survey),
           new XlsxExport.Sheet("Giới hạn và phương pháp",new String[]{"Nội dung","Giải thích"},explanations)
        );
    }
}

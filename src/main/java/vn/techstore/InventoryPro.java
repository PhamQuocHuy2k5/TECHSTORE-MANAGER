package vn.techstore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** Read-only ABC/XYZ/stock-quality report. Analysis is decision support, never an automatic order. */
public final class InventoryPro {
    private InventoryPro(){}
    public static final String VERSION="TS-ABCXYZ-1.0";
    public record Product(String sku,String name,String category,String brand,long stock,
                          BigDecimal purchasePrice,BigDecimal salePrice,boolean hasLocalImage,boolean active){}
    public record Sales(long units90,BigDecimal revenue90,BigDecimal cost90,long[] weeks){
        public Sales { if(weeks==null || weeks.length!=12)throw new IllegalArgumentException("Cần 12 tuần (84 ngày) thống kê");
            weeks=weeks.clone(); }
        @Override public long[] weeks(){return weeks.clone();}
    }
    public record Line(Product product,long units90,BigDecimal revenue90,BigDecimal profit90,
                       String abc,String xyz,int activeWeeks,Double coverageDays,Long reorderQuantity,
                       String status,List<String> warnings){}
    public record Result(LocalDate asOf,boolean synthetic,int leadDays,int reserveDays,List<Line> lines,
                         BigDecimal totalRevenue,BigDecimal inventoryValue,long atRisk,long qualityWarnings){}
    public static Sales emptySales(){return new Sales(0,BigDecimal.ZERO,BigDecimal.ZERO,new long[12]);}
    private static String variability(long[] weeks,long units){
        int active=0;for(long n:weeks)if(n>0)active++;
        if(active<4 || units<8)return "N/A";
        double mean=Arrays.stream(weeks).average().orElse(0);
        if(mean<=0)return "N/A";
        double ss=0;for(long n:weeks)ss+=(n-mean)*(n-mean);
        double cv=Math.sqrt(ss/weeks.length)/mean;
        return cv<=0.50?"X":cv<=1.0?"Y":"Z";
    }
    public static Result analyze(List<Product> products,Map<String,Sales> sales,
                                 LocalDate asOf,boolean synthetic,int lead,int reserve){
        if(asOf==null||products==null||sales==null)throw new IllegalArgumentException("Thiếu dữ liệu phân tích");
        if(lead<1||lead>90||reserve<0||reserve>90)throw new IllegalArgumentException("Thời gian dự phòng không hợp lệ");
        Set<String> seen=new HashSet<>();
        for(Product p:products){
            if(p==null||p.sku()==null||!seen.add(p.sku()))throw new IllegalArgumentException("SKU trùng hoặc thiếu trong tập phân tích");
        }
        List<Product> sorted=new ArrayList<>(products);
        sorted.sort((a,b)->{
            BigDecimal ar=sales.getOrDefault(a.sku(),emptySales()).revenue90();
            BigDecimal br=sales.getOrDefault(b.sku(),emptySales()).revenue90();
            int compare=br.compareTo(ar);return compare!=0?compare:a.sku().compareTo(b.sku());
        });
        BigDecimal total=BigDecimal.ZERO;
        for(Product p:sorted){Sales s=sales.getOrDefault(p.sku(),emptySales());
            if(s.units90()<0||s.revenue90().signum()<0||s.cost90().signum()<0||Arrays.stream(s.weeks()).anyMatch(n->n<0))
                throw new IllegalArgumentException("Số liệu bán hàng âm: "+p.sku());
            total=total.add(s.revenue90());
        }
        BigDecimal cumulative=BigDecimal.ZERO, inventoryValue=BigDecimal.ZERO;
        long risk=0,issues=0;
        List<Line> result=new ArrayList<>();
        for(Product p:sorted){
            Sales s=sales.getOrDefault(p.sku(),emptySales());
            String abc="N/A";
            if(total.signum()>0&&s.revenue90().signum()>0){
                BigDecimal before=cumulative.divide(total,8,RoundingMode.HALF_UP);
                abc=before.compareTo(new BigDecimal("0.80"))<0?"A":before.compareTo(new BigDecimal("0.95"))<0?"B":"C";
                cumulative=cumulative.add(s.revenue90());
            }
            long[] weeks=s.weeks();int activeWeeks=0;
            for(long n:weeks)if(n>0)activeWeeks++;
            String xyz=variability(weeks,s.units90());
            List<String> warnings=new ArrayList<>();
            if(p.stock()<0)warnings.add("Tồn kho âm: phải đối soát trước khi nhập/bán");
            if(p.purchasePrice()==null||p.salePrice()==null||p.purchasePrice().signum()<0||p.salePrice().signum()<0)
                warnings.add("Giá nhập hoặc bán thiếu/âm");
            if(p.active()&&p.salePrice()!=null&&p.purchasePrice()!=null&&p.salePrice().compareTo(p.purchasePrice())<0)
                warnings.add("Giá bán thấp hơn giá nhập hiện tại (cần xác minh)");
            if(!p.active())warnings.add("Sản phẩm đang ngừng kinh doanh");
            Double cover=null;Long reorder=null;String status;
            if(p.stock()<0)status="LỖI DỮ LIỆU";
            else if(!p.active())status="NGỪNG KINH DOANH";
            else if(activeWeeks<4||s.units90()<8){
                status=s.units90()==0?"KHÔNG CÓ DOANH SỐ KỲ":"THIẾU MẪU DỰ BÁO";
            }else{
                cover=p.stock()*90.0/s.units90();
                long target=(long)Math.ceil(s.units90()*(lead+reserve)/90.0);
                reorder=Math.max(0,target-p.stock());
                status=p.stock()==0?"HẾT HÀNG":cover<=14?"NGUY CƠ THIẾU":cover>=90?"TỒN CAO":"THEO DÕI";
                if(status.equals("HẾT HÀNG")||status.equals("NGUY CƠ THIẾU")||status.equals("TỒN CAO"))risk++;
            }
            if(p.stock()>=0&&p.purchasePrice()!=null&&p.purchasePrice().signum()>=0)
                inventoryValue=inventoryValue.add(p.purchasePrice().multiply(BigDecimal.valueOf(p.stock())));
            issues+=warnings.size();
            result.add(new Line(p,s.units90(),s.revenue90(),s.revenue90().subtract(s.cost90()),abc,xyz,
                         activeWeeks,cover,reorder,status,List.copyOf(warnings)));
        }
        return new Result(asOf,synthetic,lead,reserve,List.copyOf(result),total,inventoryValue,risk,issues);
    }
    /** All SQL is fixed, parameterized, and read-only; synthetic and non-synthetic must never be mixed in revenue. */
    public static Result load(boolean synthetic,int lead,int reserve)throws Exception{
        LocalDate today=synthetic?Demo2026Seeder.AS_OF.plusDays(1):LocalDate.now();
        List<Object[]> products=synthetic?Demo2026View.products():Db.query("SELECT p.MaSP,p.TenSanPham,p.DanhMuc,p.ThuongHieu,"+
            "CAST(p.TonDau AS bigint)-COALESCE(s.sold,0),p.GiaNhap,p.GiaBan,p.DangKinhDoanh "+
            "FROM dbo.DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) sold "+
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? GROUP BY d.MaSP) s ON s.MaSP=p.MaSP WHERE p.IsDemo=? ORDER BY p.MaSP",synthetic,synthetic);
        LocalDate from90=today.minusDays(90),from84=today.minusDays(84);
        List<Object[]> sales90=Db.query("SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)),"+
            "SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) "+
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon " +
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? " +
            "GROUP BY d.MaSP",synthetic,Date.valueOf(from90),Date.valueOf(today));
        List<Object[]> weekly=Db.query("SELECT d.MaSP,o.Ngay,SUM(CAST(d.SoLuong AS bigint)) " +
            "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon " +
            "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR (o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101')) AND o.Ngay>=? AND o.Ngay<? " +
            "GROUP BY d.MaSP,o.Ngay",synthetic,Date.valueOf(from84),Date.valueOf(today));
        Map<String,long[]> weeks=new HashMap<>();
        for(Object[] row:weekly){int days=(int)java.time.temporal.ChronoUnit.DAYS.between(
                from84,PeriodReports.toDate(row[1]));int idx=days/7;
            if(days>=0&&idx<12)weeks.computeIfAbsent(row[0].toString(),k->new long[12])[idx]+=((Number)row[2]).longValue();
        }
        Map<String,Sales> merged=new HashMap<>();
        for(Object[] row:sales90){String sku=row[0].toString();
            merged.put(sku,new Sales(((Number)row[1]).longValue(),(BigDecimal)row[2],(BigDecimal)row[3],
                weeks.getOrDefault(sku,new long[12])));
        }
        List<Product> catalog=new ArrayList<>();
        for(Object[] row:products){String sku=row[0].toString();
            catalog.add(new Product(sku,Objects.toString(row[1],""),Objects.toString(row[2],""),
                Objects.toString(row[3],""),((Number)row[4]).longValue(),
                (BigDecimal)row[5],(BigDecimal)row[6],ProductImages.existing(sku)!=null,
                Boolean.TRUE.equals(row[7])||row[7] instanceof Number n&&n.intValue()==1));
        }
        return analyze(catalog,merged,synthetic?Demo2026Seeder.AS_OF:today,synthetic,lead,reserve);
    }
    public static List<XlsxExport.Sheet> workbook(Result r){
        List<Object[]> top=new ArrayList<>(),detail=new ArrayList<>(),warnings=new ArrayList<>(),summary=new ArrayList<>();
        for(Line line:r.lines()){
            Product p=line.product();
            if(top.size()<25)top.add(new Object[]{p.sku(),line.revenue90(),line.units90(),line.abc(),line.xyz()});
            detail.add(new Object[]{p.sku(),p.name(),p.category(),p.brand(),p.stock(),p.purchasePrice(),p.salePrice(),
                line.units90(),line.revenue90(),line.profit90(),line.abc(),line.xyz(),line.activeWeeks(),
                line.coverageDays()==null?"—":Math.round(line.coverageDays()*10)/10.0,
                line.reorderQuantity()==null?"Chưa đủ dữ liệu":line.reorderQuantity(),line.status(),
                p.active()?"Đang kinh doanh":"Ngừng kinh doanh"});
            for(String warn:line.warnings())warnings.add(new Object[]{p.sku(),p.name(),warn});
        }
        summary.add(new Object[]{"Ngày phân tích",r.asOf().toString()});
        summary.add(new Object[]{"Nguồn doanh số",r.synthetic()?"DỮ LIỆU MÔ PHỎNG":"IsSynthetic=0 — chưa xác minh nguồn"});
        summary.add(new Object[]{"Số SKU",r.lines().size()});
        summary.add(new Object[]{"Doanh thu 90 ngày",r.totalRevenue()});
        summary.add(new Object[]{"Giá trị tồn ước tính (giá nhập hiện tại)",r.inventoryValue()});
        summary.add(new Object[]{"Số SKU rủi ro đủ mẫu",r.atRisk()});
        summary.add(new Object[]{"Số cảnh báo chất lượng",r.qualityWarnings()});
        summary.add(new Object[]{"Phiên bản",VERSION});
        summary.add(new Object[]{"ABC","Phân nhóm theo tỷ lệ doanh thu tích lũy 80%/95% trong 90 ngày"});
        summary.add(new Object[]{"XYZ","Hệ số biến thiên theo 12 tuần; chỉ xét ≥8 sản phẩm và ≥4 tuần có bán"});
        summary.add(new Object[]{"Phân tích tồn","Số ngày đủ hàng = tồn hiện tại / (số lượng bán 90 ngày/90), chỉ khi đủ mẫu"});
        summary.add(new Object[]{"Đề xuất nhập","max(0, ceil(bán 90 ngày/90 × (lead+safety)) - tồn), chỉ để xem xét"});
        summary.add(new Object[]{"Điều kiện sử dụng","Không tự tạo đơn, không thay cho quyết định người quản lý"});
        return List.of(new XlsxExport.Sheet("Top doanh thu",new String[]{"SKU","Doanh thu 90 ngày","Đã bán","ABC","XYZ"},top),
            new XlsxExport.Sheet("ABC XYZ và Tồn",new String[]{"SKU","Sản phẩm","Danh mục","Hãng","Tồn","Giá nhập hiện tại","Giá bán hiện tại","Bán 90 ngày","Doanh thu","Lãi gộp giao dịch","ABC","XYZ","Tuần có bán","Ngày đủ hàng","Đề xuất nhập","Trạng thái","Kinh doanh"},detail),
            new XlsxExport.Sheet("Cảnh báo dữ liệu",new String[]{"SKU","Sản phẩm","Cảnh báo"},warnings),
            new XlsxExport.Sheet("Phương pháp",new String[]{"Chỉ tiêu","Giá trị"},summary));
    }
}

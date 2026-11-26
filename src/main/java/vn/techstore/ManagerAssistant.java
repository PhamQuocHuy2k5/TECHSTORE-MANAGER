package vn.techstore;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.*;

/** Read-only Vietnamese management Q&A. Fixed, parameterized database queries; never SQL from chat input. */
public final class ManagerAssistant {
    private ManagerAssistant(){}
    public enum Intent { HELP, REVENUE, TOP, INVENTORY, RESTOCK, MARKETING, AGE, PRODUCTS, REPORTS }
    public static final String VERSION="TS-COPILOT-RULES-1.0";
    private static final NumberFormat VND=NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
    public static Intent intent(String q){
        if(q==null||q.isBlank())return Intent.HELP;
        String s=normalize(q);
        // Specific report commands win over generic words such as "hướng dẫn".
        if(contains(s,"bao cao tu dong","bao cao dinh ky","lap lich","xuat bao cao"))return Intent.REPORTS;
        if(contains(s,"huong dan","lam duoc gi","giup gi","help"))return Intent.HELP;
        if(contains(s,"bao cao","thong ke doanh so"))return Intent.REVENUE;
        if(contains(s,"nhom tuoi","do tuoi","tuoi","khach tre"))return Intent.AGE;
        if(contains(s,"marketing","khuyen mai","day ton","ban cham","giam gia","chien dich","combo"))return Intent.MARKETING;
        if(contains(s,"nen nhap","nhap them","du bao","uu tien nhap","dat hang"))return Intent.RESTOCK;
        if(contains(s,"top","ban chay","ban nhieu"))return Intent.TOP;
        if(contains(s,"ton kho","sap het","het hang","con bao nhieu","tinh trang kho","trong kho"))return Intent.INVENTORY;
        if(contains(s,"doanh thu","doanh so","loi nhuan","lai gop","don hang","ban ra duoc bao nhieu tien","gia von"))return Intent.REVENUE;
        if(contains(s,"san pham","danh muc","thuong hieu","sku"))return Intent.PRODUCTS;
        return Intent.HELP;
    }
    private static String normalize(String x){
        String n=java.text.Normalizer.normalize(x.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}","").replace('đ','d').replaceAll("\\s+"," ").trim();
    }
    private static boolean contains(String s,String... fragments){for(String f:fragments)if(s.contains(f))return true;return false;}
    private static PeriodReports.Grain grain(String x){String s=normalize(x);
        if(contains(s,"hom nay","ngay","today"))return PeriodReports.Grain.DAY;
        if(contains(s,"tuan","week"))return PeriodReports.Grain.WEEK;
        if(contains(s,"quy","quarter"))return PeriodReports.Grain.QUARTER;
        if(contains(s,"nam","year"))return PeriodReports.Grain.YEAR;
        return PeriodReports.Grain.MONTH;
    }
    public static String answer(String question,boolean demo)throws Exception{return answer(question,demo,LocalDate.now());}
    static String answer(String question,boolean demo,LocalDate today)throws Exception{
        if(question==null||question.length()>500)throw new IllegalArgumentException("Câu hỏi quá dài (tối đa 500 ký tự)");
        Intent intent=intent(question);
        String source=demo?"DỮ LIỆU DEMO (MÔ PHỎNG)":"CÁC BẢN GHI IsSynthetic=0 (CHƯA XÁC MINH NGUỒN)";
        String title="Nguồn: "+source+" | Ngày tham chiếu kỳ báo cáo: "+today+"\n\n";
        switch(intent){
            case HELP -> {return "Trợ lý truy vấn dữ liệu nội bộ, KHÔNG phải chatbot LLM.\n\nHãy hỏi thử:\n"+
                "• Doanh thu tháng này và so với kỳ trước?\n• Top 5 bán chạy tuần này?\n• Hàng nào sắp hết?\n"+
                "• Nên nhập thêm sản phẩm nào?\n• Gợi ý marketing đẩy tồn?\n• Nhu cầu theo nhóm tuổi có đủ dữ liệu không?\n"+
                "• Có bao nhiêu sản phẩm?\n• Cách lập báo cáo tự động?\n\n"+
                "Mọi chỉ số được truy vấn từ SQL Server; không tự đặt số hoặc thực hiện thay đổi kho.";}
            case REPORTS -> {return "Vào mục 'Báo cáo tự động' → chọn kỳ Ngày/Tuần/Tháng/Quý/Năm, giờ chạy và nguồn vận hành. " +
                 "Chọn Bật lịch để đồng ý cho xuất Excel vào thư mục cá nhân.\n"+
                 "Lịch trong ứng dụng chỉ chạy khi ứng dụng mở. Khi đóng ứng dụng, cần cấu hình Windows Task Scheduler theo hướng dẫn kèm dự án.";}
            case PRODUCTS -> {
                long products=Db.scalarLong("SELECT COUNT(*) FROM dbo.DemoProducts WHERE IsDemo=?",demo);
                long active=Db.scalarLong("SELECT COUNT(*) FROM dbo.DemoProducts WHERE DangKinhDoanh=1 AND IsDemo=?",demo);
                long categories=Db.scalarLong("SELECT COUNT(DISTINCT DanhMuc) FROM dbo.DemoProducts WHERE IsDemo=?",demo);
                return title+"Thống kê danh mục sản phẩm (bao gồm hồ sơ sản phẩm chưa kiểm duyệt):\n• Tổng SKU: "+products+"\n• Đang kinh doanh: "+active+"\n• Danh mục: "+categories+"\nNguồn: bảng sản phẩm và danh mục trong SQL Server.";
            }
            case REVENUE, TOP -> {
                PeriodReports.Grain g=grain(question);
                PeriodReports.Result r=PeriodReports.load(g,today,demo);
                PeriodReports.Bucket b=r.selected(),previous=r.previous();
                StringBuilder out=new StringBuilder(title).append("Kỳ ").append(b.label()).append("\n")
                    .append("• Doanh thu: ").append(vnd(b.revenue())).append("\n")
                    .append("• Giá vốn: ").append(vnd(b.cost())).append("\n")
                    .append("• Lãi gộp: ").append(vnd(b.profit())).append("\n")
                    .append("• Đơn hoàn thành: ").append(b.orders()).append("\n")
                    .append("• Sản phẩm đã bán: ").append(b.items()).append("\n")
                    .append("• Doanh thu kỳ trước: ").append(vnd(previous.revenue())).append("\n");
                if(previous.revenue().signum()>0){BigDecimal pct=b.revenue().subtract(previous.revenue())
                    .multiply(BigDecimal.valueOf(100)).divide(previous.revenue().abs(),1,java.math.RoundingMode.HALF_UP);
                    out.append("• Thay đổi: ").append(pct).append("%\n");
                } else out.append("• Chưa đủ doanh thu kỳ trước để tính tỷ lệ thay đổi.\n");
                if(intent==Intent.TOP){
                    out.append("\nTOP SẢN PHẨM TRONG KỲ:\n");
                    if(r.top().isEmpty())out.append("Không có giao dịch phù hợp.\n");
                    else for(int i=0;i<Math.min(5,r.top().size());i++){
                        Object[] row=r.top().get(i);
                        out.append(i+1).append(". ").append(row[0]).append(" – ").append(row[1])
                           .append(" | SL ").append(row[2]).append(" | ").append(vnd(new BigDecimal(row[3].toString()))).append("\n");
                    }
                }
                return out.append("\nPhạm vi: đơn HOÀN THÀNH, giới hạn thời gian nửa mở, phân biệt IsSynthetic.").toString();
            }
            case INVENTORY -> {
                List<Object[]> rows=demo?Demo2026View.products().stream().sorted(Comparator.comparingLong(r->((Number)r[4]).longValue())).limit(10).map(r->new Object[]{r[0],r[1],r[4]}).toList():Db.query("SELECT TOP 10 p.MaSP,p.TenSanPham,"+
                    "CAST(p.TonDau AS bigint)-COALESCE(s.sold,0) AS ConLai FROM dbo.DemoProducts p "+
                    "LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) sold "+
                    "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
                    "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 GROUP BY d.MaSP) s ON p.MaSP=s.MaSP WHERE p.IsDemo=0 "+
                    "ORDER BY ConLai ASC,p.MaSP");
                StringBuilder out=new StringBuilder(title).append("Tồn kho theo nguồn đã chọn:\n");
                if(rows.isEmpty())return out+"Không có sản phẩm.";
                for(Object[] row:rows)out.append("• ").append(row[0]).append(" – ").append(row[1]).append(": ")
                    .append(row[2]).append(" chiếc").append(((Number)row[2]).longValue()<=5?" [CẢNH BÁO]":"").append("\n");
                return out.append("\nSố tồn được tính theo công thức của ứng dụng; cần đối chiếu phiếu nhập/xuất trên SQL Server.").toString();
            }
            case RESTOCK -> {
                if(demo)return title+"DEMO: xem dự báo trong AI Tồn kho; không đề xuất nhập hàng thật từ dữ liệu mô phỏng.";
                InventoryAdvisor.Result data=InventoryAdvisor.load(7,7);
                StringBuilder out=new StringBuilder("Đề xuất nhập hàng — WMA 70/30 từ giao dịch vận hành đã ghi nhận:\n");
                int n=0;for(InventoryAdvisor.Advice a:data.advice())if(a.suggestedReorder()!=null&&a.suggestedReorder()>0){
                    out.append("• ").append(a.sku()).append(" — ").append(a.name()).append(": xem xét nhập ")
                      .append(a.suggestedReorder()).append(" | tồn ").append(a.onHand()).append(" | MAE ")
                      .append(String.format(Locale.ROOT,"%.2f",a.mae())).append("\n");if(++n==5)break;
                }
                if(n==0)out.append("Không có SKU đủ dữ liệu để khuyến nghị nhập hoặc chưa có nhu cầu.\n");
                return out.append("\nChỉ là dự báo tham khảo, KHÔNG tự tạo phiếu nhập. Chỉ dùng lịch sử bán IsSynthetic=0; chưa đủ mẫu thì không phát sinh đề xuất.").toString();
            }
            case MARKETING -> {
                MarketIntelligence.Result r=MarketIntelligence.load(90,demo);
                StringBuilder out=new StringBuilder(title).append("Gợi ý giải phóng tồn kho (90 ngày):\n");
                int n=0;
                for(MarketIntelligence.Product p:r.products()) if(p.classification().contains("ĐẨY TỒN")||p.classification().contains("BÁN CHẬM")){
                    out.append("• ").append(p.sku()).append(" – ").append(p.name()).append(" | tồn ").append(p.stock()).append(" | bán ").append(p.sold())
                       .append(" | ").append(p.marketing()).append("\n");if(++n==4)break;
                }
                if(n==0)out.append("Chưa có sản phẩm đáp ứng quy tắc bán chậm/đẩy tồn trong bộ lọc này.\n");
                return out.append("\nKế hoạch cần kiểm duyệt, không tự giảm giá hoặc gửi quảng cáo.").toString();
            }
            case AGE -> {
                MarketIntelligence.Result r=MarketIntelligence.load(90,demo);
                if(r.ageGroups().isEmpty())return title+"Chưa có nhóm tuổi đủ tối thiểu "+MarketIntelligence.MIN_GROUP+
                     " người mua có đồng ý xử lý dữ liệu. Không suy đoán tuổi từ tên, không khẳng định nhu cầu thị trường ngoài cửa hàng.";
                StringBuilder out=new StringBuilder(title).append("Phân tích nhóm tuổi đủ mẫu (90 ngày):\n");
                for(MarketIntelligence.Segment s:r.ageGroups())out.append("• ").append(s.label()).append(": ")
                    .append(s.buyers()).append(" khách; doanh thu ").append(vnd(s.revenue())).append("\n");
                return out.append("\nChỉ mô tả mẫu khách tự nguyện, không đại diện cho thị trường tổng thể.").toString();
            }
            default -> {return "Mình chưa hỗ trợ câu hỏi này; hãy thử 'doanh thu tháng này' hoặc 'hàng nào sắp hết'.";}
        }
    }
    static String vnd(BigDecimal n){return VND.format(n)+" đ";}
}

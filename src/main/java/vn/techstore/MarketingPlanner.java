package vn.techstore;

import java.util.*;

/** Draft campaign experiments; recommendations are never executed, priced, or emailed automatically. */
public final class MarketingPlanner {
    private MarketingPlanner(){}
    public record Campaign(String sku,String name,String objective,String experiment,String channel,
        String audience,String duration,String kpi,String discountLimit,String budget,String evidence,String approval){}
    public static List<Campaign> propose(MarketIntelligence.Result data){
        Map<String,MarketIntelligence.AgeCategory> audienceByCategory=new HashMap<>();
        for(var row:data.ageCategories())audienceByCategory.putIfAbsent(row.category(),row);
        List<Campaign> output=new ArrayList<>();
        for(var p:data.products()){
            String cls=p.classification();
            if(!(cls.contains("ĐẨY TỒN")||cls.contains("BÁN CHẬM")||cls.contains("ƯU TIÊN NHẬP")))continue;
            String goal,experiment,channel,kpi,duration;
            if(cls.contains("ƯU TIÊN NHẬP")){
                goal="Tránh mất doanh số do thiếu hàng";
                experiment="Kiểm tra dự báo, giá nhập và lead time; yêu cầu phê duyệt đặt bổ sung";
                channel="Nhà cung cấp / điều phối kho";
                duration="Kiểm tra hằng tuần";
                kpi="Số ngày hết hàng; đơn không đáp ứng; tỷ lệ giao đúng hạn";
            }else if(cls.contains("ĐẨY TỒN")){
                goal="Tăng tốc độ bán SKU tồn nhiều";
                experiment="Thử combo phụ kiện tương thích và trưng bày nổi bật; A/B thông điệp tại quầy nếu đủ mẫu";
                channel="Kệ hàng / trang giới thiệu / bài đăng cửa hàng";
                duration="Thử 14 ngày";
                kpi="Số lượng bán, tồn cuối kỳ, lãi gộp sau ưu đãi, so với 14 ngày trước";
            }else{
                goal="Khơi gợi nhu cầu SKU bán chậm";
                experiment="Thử nội dung hướng dẫn sử dụng hoặc combo; chỉ giảm giá sau khi kiểm tra biên lợi nhuận";
                channel="Nội dung sản phẩm / kệ hàng / trang giới thiệu";
                duration="Thử 14 ngày";
                kpi="Số lượng bán, tỷ lệ bán trên tồn, lãi gộp, so với 14 ngày trước";
            }
            var group=audienceByCategory.get(p.category());
            String audience=group==null?"Chưa đủ dữ liệu nhóm tuổi đồng ý":
                "Tham khảo "+group.group()+" ("+group.buyers()+" khách; chỉ thống kê nội bộ, không tự nhắm quảng cáo)";
            String discount=p.safeDiscountPct()==null?"Không xác định":String.format(Locale.ROOT,"<= %.1f%% (trần kỹ thuật, cần duyệt)",p.safeDiscountPct());
            output.add(new Campaign(p.sku(),p.name(),goal,experiment,channel,audience,duration,kpi,discount,
                "Chưa phê duyệt; cần nhập ngân sách",p.explanation(),"DỰ THẢO — CẦN DUYỆT"));
        }
        return List.copyOf(output);
    }
    public static XlsxExport.Sheet worksheet(List<Campaign> plans){
        List<Object[]> rows=new ArrayList<>();
        for(Campaign c:plans)rows.add(new Object[]{c.sku,c.name,c.objective,c.experiment,c.channel,c.audience,
             c.duration,c.kpi,c.discountLimit,c.budget,c.evidence,c.approval});
        return new XlsxExport.Sheet("Kế hoạch marketing",new String[]{"SKU","Sản phẩm","Mục tiêu","Chiến dịch thử nghiệm","Kênh","Phân khúc dữ liệu","Thời gian","Chỉ số đánh giá","Trần giảm giá","Ngân sách","Căn cứ","Phê duyệt"},rows);
    }
}

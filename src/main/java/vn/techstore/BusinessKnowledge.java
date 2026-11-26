package vn.techstore;

import java.text.Normalizer;
import java.util.*;

/** Curated, offline, keyword-retrieved documentation. No embeddings, external requests or hidden data. */
final class BusinessKnowledge {
    record Note(String title,String source,String content,String[] terms) {}
    private static final List<Note> NOTES=List.of(
        new Note("Tồn kho và phiếu nhập","docs/HUONG_DAN_AI_BAO_CAO_V32.md",
            "Tồn hiện tại dựa trên tổng nguồn hàng tích lũy trừ số lượng bán hoàn thành. Phiếu nhập tăng nguồn hàng trong giao dịch SQL; phải kiểm tra kiểm toán điều chỉnh thủ công.",
            new String[]{"ton kho","phieu nhap","kiem ke","hang hoa","nhap kho"}),
        new Note("Dự báo nhu cầu","docs/HUONG_DAN_AI_BAO_CAO_V32.md",
            "TS-WMA là dự báo thống kê dựa trên lịch sử bán theo 2 khoảng 28 ngày, đánh giá MAE và WAPE. Khi lịch sử thiếu không được khẳng định dự báo đáng tin cậy.",
            new String[]{"du bao","mae","wape","nhap hang","nhu cau"}),
        new Note("Bán chậm và Marketing","docs/HUONG_DAN_AI_KINH_DOANH_V33.md",
            "Gợi ý marketing chỉ là đề xuất có KPI, thời gian thử nghiệm và trạng thái chờ duyệt. Không tự giảm giá hoặc thực hiện chiến dịch. Cần dùng giá vốn lịch sử để kiểm soát lợi nhuận.",
            new String[]{"marketing","ban cham","day ton","combo","chien dich"}),
        new Note("Phân tích nhóm tuổi","docs/HUONG_DAN_AI_KINH_DOANH_V33.md",
            "Chỉ tổng hợp nhóm tuổi do khách tự khai và đồng ý; số mẫu dưới ngưỡng được ẩn. Dữ liệu khách của cửa hàng không đại diện nghiên cứu thị trường bên ngoài.",
            new String[]{"do tuoi","nhom tuoi","khach hang","khao sat","thi truong"}),
        new Note("Báo cáo định kỳ","docs/HUONG_DAN_V34_UI_COPILOT_BAO_CAO.md",
            "Xuất Excel theo ngày, tuần, tháng, quý, năm cho kỳ đã kết thúc. Lịch trong app chạy khi app mở; khi tắt cần cấu hình Windows Task Scheduler và máy vẫn phải bật.",
            new String[]{"bao cao","dinh ky","excel","lich","tu dong"}),
        new Note("Nhập sản phẩm và ảnh","docs/HUONG_DAN_NHAP_EXCEL_ANH_V31.md",
            "Chọn ZIP gồm Excel và ảnh đặt tên đúng SKU, xem trước trước khi nhập. Trùng SKU không đồng nghĩa ảnh đúng model: phải xác minh bằng mắt và quyền sử dụng.",
            new String[]{"hinh anh","anh","excel","sku","san pham","nhap loat"})
    );
    private BusinessKnowledge(){}
    static String retrieve(String question){
        String q=normalize(question);List<Note> ranked=new ArrayList<>(NOTES);
        ranked.sort(Comparator.comparingInt((Note n)->-score(q,n)));
        StringBuilder out=new StringBuilder();int n=0;
        for(Note note:ranked)if(score(q,note)>0 && n++<2)
            out.append("\nKiến thức nghiệp vụ: ").append(note.title()).append("\n")
               .append(note.content()).append("\nTài liệu: ").append(note.source()).append("\n");
        return out.toString();
    }
    private static int score(String q,Note n){int score=0;for(String t:n.terms())if(q.contains(t))score+=t.length()>5?2:1;return score;}
    private static String normalize(String text){String x=Normalizer.normalize(Objects.toString(text,"").toLowerCase(Locale.ROOT),Normalizer.Form.NFD);
        return x.replaceAll("\\p{M}","").replace('đ','d').trim();}
}

# TECHSTORE MANAGER V3.2 — Báo cáo đa kỳ + hỗ trợ phân tích tồn kho

## 1. Báo cáo theo 5 kỳ

Vào sidebar **Báo cáo đa kỳ**; chọn Ngày / Tuần (thứ hai–chủ nhật) / Tháng / Quý / Năm; điền ngày tham chiếu `yyyy-MM-dd`; chọn nguồn `DEMO (mô phỏng)` hoặc `Khác (IsSynthetic=0)`; bấm **Lọc báo cáo**.

- **Ngày:** 30 ngày gần nhất tính đến ngày chọn; **Tuần:** 12 tuần; **Tháng:** 12 tháng; **Quý:** 8 quý; **Năm:** 5 năm.
- Kỳ hiện tại gồm mốc bắt đầu và không gồm mốc đầu kỳ kế tiếp `[start,end)`; ví dụ tuần bắt đầu thứ hai.
- Doanh thu: Σ (số lượng × giá bán lưu tại chi tiết hóa đơn hoàn thành).
- Giá vốn: Σ (số lượng × giá vốn lưu tại chi tiết hóa đơn hoàn thành).
- Lãi gộp = Doanh thu − Giá vốn, chưa trừ chi phí khác/thuế/khuyến mãi ngoài schema.
- Số đơn: đếm mã đơn **không trùng**; số lượng: tổng số sản phẩm bán.
- Nếu kỳ không có đơn hoàn thành, hiển thị 0, không tự tạo doanh thu. Nếu kỳ trước = 0, % tăng/giảm không xác định và không hiện % ảo.
- **Top sản phẩm** truy vấn SQL đúng phạm vi thời gian và cờ DEMO.
- **Xuất Excel theo kỳ** tạo 3 sheet: Xu hướng (biểu đồ cột), Top sản phẩm, Tổng quan.
- Giá sản phẩm / tồn kho Demo không đại diện cho giá thị trường; không được trộn cờ IsSynthetic để trình bày như doanh thu thật.

## 2. Hỗ trợ phân tích tồn kho (AI-lite)

Trang sidebar **AI Tồn kho** sử dụng mô hình `TS-WMA-1.0` thống kê có khả năng giải thích, hoàn toàn chạy **offline**, không gọi API trả phí hoặc LLM; không phải mô hình máy học đã huấn luyện trên dữ liệu lớn.

- Lấy **84 ngày lịch sử** từ `DemoOrders`/`DemoOrderDetails` đã hoàn thành có `IsSynthetic=1`.
- Cửa sổ 28 ngày gần nhất + 28 ngày trước: dự báo nhu cầu một ngày theo trung bình có trọng số `0,7×(SL gần/28)+0,3×(SL trước/28)`.
- Yêu cầu có >=3 ngày phát sinh bán trong 56 ngày và >=3 sản phẩm trong 28 ngày gần nhất. Không đủ sẽ hiển thị **THIẾU DỮ LIỆU**, không đưa ra đề xuất nhập.
- Tồn hiện tại = `TonDau − số lượng đơn hoàn thành` trên **mọi đơn của database**. Đây là thiết kế cũ của V3.1; không nên vận hành trên CSDL trộn DEMO và đơn thật. Nếu có tồn âm, chức năng trả lỗi để đối soát.
- Số ngày đủ hàng = `floor(tồn/dự báo theo ngày)`.
- Ngưỡng mong muốn = `ceil(dự báo/ngày×(số ngày chờ nhập hàng+số ngày dự phòng))`.
- Gợi ý nhập = `max(0, ngưỡng mong muốn−tồn hiện tại)`; là **gợi ý cần duyệt thủ công**, không ghi phiếu nhập hoặc thay đổi tồn.
- MAE: kiểm thử bước tiến 14 ngày cuối; mỗi ngày đánh giá WMA 70/30 bằng hai cửa sổ 28 ngày trước, so với nhu cầu thực tế.
- WAPE: tổng sai số tuyệt đối / tổng lượng bán 14 ngày; nếu mẫu số bằng 0 thì chưa xác định.
- Chỉ báo dữ liệu DEMO, không gọi đây là AI dự báo kinh doanh chính xác, không có độ tin cậy cao mặc định.
- Bấm vào SKU rồi **Giải thích SKU đã chọn** để xem quy tắc + sai số. **Xuất AI ra Excel** tạo sheet phân tích và phương pháp.

## 3. Trạng thái nghiệm thu

**Đã kiểm tra ngoại tuyến:** biên dịch bằng Java 21, ca kiểm thử chu kỳ (kể cả tuần giao năm/quý) và AI (thiếu dữ liệu, cảnh báo nhập, sai số, tồn âm), xuất XLSX có nhiều sheet và biểu đồ; kiểm thử chức năng V3.0 và bộ nhập Excel/ảnh V3.1.

**CHƯA kiểm thử:** SQL Server Windows thực tế, CRUD, tích hợp truy vấn trên máy người dùng, thao tác UI FlatLaf Windows, dữ liệu bán hàng thật và tiêu chuẩn dự báo ngoài mẫu DEMO.

## 4. Kịch bản demo

1. Cài SQL Server, chạy 01–06 lần đầu (backup trước); cấu hình `config.properties`.
2. Mở NetBeans hoặc `RUN_APP.bat` sau build.
3. Chọn Báo cáo đa kỳ → Tháng → `2026-10-01` → DEMO → Lọc, quan sát số liệu tháng 10, so với tháng 9.
4. Chọn Quý → `2026-10-01`, lọc, xuất Excel và kiểm tra 3 sheet + biểu đồ.
5. Chọn AI Tồn kho, nhập lead time 7 ngày, dự phòng 7 ngày; giải thích model và các SKU THIẾU DỮ LIỆU.
6. Kiểm tra bảng `DemoOrders` trực tiếp trên SSMS để đối chiếu chỉ số. Không dùng dữ liệu minh họa để chứng minh kết quả thật.

> Lưu ý: `IsSynthetic=0` là nhãn do dữ liệu lưu, **không tự chứng minh đơn hàng là giao dịch có thật**. Nên vận hành DEMO ở cơ sở dữ liệu riêng.

# Nội dung bổ sung cho báo cáo Kỹ năng nghề nghiệp (chưa chèn vào PDF 38 trang)

## Đề xuất bổ sung Chương 3 – Thiết kế giải pháp
Bổ sung mục: AI hỗ trợ quyết định kinh doanh và phân tích khách hàng.
Gồm ba luồng: (1) tổng hợp dữ liệu đơn hàng phân tách DEMO/không DEMO; (2) phân tích tồn kho và đề xuất marketing/nhập hàng theo quy tắc rõ ràng; (3) khảo sát tự nguyện, tính chỉ số theo nhóm tuổi có consent và ngưỡng tối thiểu 5 khách/5 phản hồi.
Bảng DemoCustomerSegments và DemoMarketSurveys nằm trong migration 07, cần cập nhật ERD khi bổ sung ảnh báo cáo.

## Đề xuất bổ sung Chương 4 – Kết quả và kiểm thử
Trình bày ảnh chụp 4 tab AI Kinh doanh **sau khi chạy thật trong NetBeans với SQL Server**; chụp trang biểu đồ 5 dạng, Excel 8 sheet, hộp thoại giải thích SKU, form khảo sát đồng ý. Không dùng ảnh mockup/ảnh thất bại kết nối làm minh chứng tính năng SQL đã hoàn thiện.

Phương pháp: quy tắc TS-BI-RULES-1.0; forecast TS-WMA-1.0; không tự tạo khách/tuổi thật; cảnh báo mâu thuẫn nguồn số liệu. V3.3 đã kiểm thử ngoại tuyến 37 phép nhưng cần chạy trên Windows/SQL Server và kiểm thử CRUD các bảng mới.

## Kịch bản demo với cô Trinh
1. Chạy 07-market-intelligence.sql sau sao lưu DB.
2. Mở TechStore Manager và chọn AI Kinh doanh → DEMO → 90 ngày.
3. Chọn sản phẩm, xem lý do phân loại, giải thích giá ưu đãi tối đa (nếu có đủ dữ liệu).
4. Mở tab biểu đồ, so sánh line/do-nut/bar/tuổi/khảo sát; các khối thiếu dữ liệu phải hiển thị trung thực.
5. Nhập một khảo sát **thật có sự đồng ý** hoặc minh họa bằng bản DEMO được gắn nhãn; dữ liệu mẫu từ báo cáo cũ không có tuổi.
6. Xuất Excel, giải thích 8 sheet và biểu đồ Excel hiện có; không được nói đã kết nối API quảng cáo ngoài.

## Hạn chế
Dữ liệu hiện tại mô phỏng nên không có cơ sở kết luận nhu cầu thị trường thực. Không có crawler thị trường, không đo xu hướng Google, không lấy nhân khẩu học mạng xã hội. Không tự chạy chiến dịch quảng cáo, không gửi tin theo nhóm tuổi, không tự đặt hàng. Đây là hệ hỗ trợ quyết định, cần người duyệt cuối cùng.

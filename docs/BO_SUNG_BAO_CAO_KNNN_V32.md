# Nội dung bổ sung báo cáo học phần Kỹ năng nghề nghiệp — TechStore Manager V3.2

> Dùng để chèn vào Chương 3 và Chương 4 **sau khi** đã chạy thật trên Windows/SQL Server. Không thay ảnh triển khai thật bằng ảnh mô phỏng.

## 3.x. Thiết kế báo cáo theo chu kỳ

Ứng dụng cung cấp báo cáo linh hoạt theo ngày, tuần (thứ hai đến chủ nhật), tháng, quý và năm. Dữ liệu lấy từ các đơn hoàn thành trong `DemoOrders` và `DemoOrderDetails`, lọc theo ngày tham chiếu và nhãn nguồn mô phỏng. Kết quả tính doanh thu, giá vốn, lợi nhuận gộp, số đơn không trùng và tổng số lượng bán. Người dùng được xem xu hướng, so sánh kỳ trước, top sản phẩm và xuất Excel. SQL sử dụng tham số và khoảng ngày đóng–mở `[start, end)` nhằm tránh lặp đơn ở ranh giới kỳ. Không tự tạo kết quả giả nếu thiếu dữ liệu.

**Hình cần bổ sung:** màn hình Báo cáo đa kỳ thực tế có chọn đủ 5 loại kỳ, biểu đồ và bảng xu hướng; file Excel thực tế 3 sheet và biểu đồ. Cần ghi số liệu DEMO đúng bản chất.

## 3.y. Thiết kế mô hình hỗ trợ quyết định nhập kho

Mô hình `TS-WMA-1.0` là giải pháp thống kê có khả năng giải thích, không phải mạng nơ-ron hay chatbot LLM. Từ 84 ngày lịch sử, hệ thống tạo chuỗi nhu cầu theo ngày, áp dụng trung bình có trọng số 70% của 28 ngày gần và 30% của 28 ngày trước. Dữ liệu không đủ sẽ không tạo dự báo. Với số ngày cung ứng và dự phòng do người dùng chọn, phần mềm ước lượng số ngày đủ tồn và đưa ra lượng nhập đề xuất (chưa tự động lập phiếu). Sai số dự báo được đối chiếu bằng MAE và WAPE trên tập kiểm tra bước tiến 14 ngày cuối. Kết quả có giải thích, giới hạn, và nhãn DEMO rõ ràng.

**Hình cần bổ sung:** màn hình AI Tồn kho thực tế, bảng cảnh báo, hộp giải thích một SKU và Excel xuất hai sheet. Khi dữ liệu chưa đủ, chụp thông báo thiếu dữ liệu thay vì giả mạo dự báo.

## 4.x. Kiểm thử

Đã chạy 26 ca offline cho tính toán kỳ (cả tuần qua năm và quý) và mô hình (gợi ý nhập, không đủ dữ liệu, sai số, tồn âm), đã biên dịch bằng JDK 21. Chưa kiểm thử hệ thống hoàn chỉnh với SQL Server hoặc NetBeans trên Windows; không ghi các mục này là PASS trước khi thực hiện.

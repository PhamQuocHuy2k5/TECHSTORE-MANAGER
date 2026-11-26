# TECHSTORE MANAGER V3.4 — Hướng dẫn chức năng mới

## 1. Phạm vi

Đây là mã nguồn nâng cấp TRỰC TIẾP từ V3.3. Các chức năng cũ CRUD, nhập Excel + ảnh, AI tồn kho, AI kinh doanh và 7 biểu đồ V3.3 được giữ nguyên. V3.4 bổ sung dashboard chi tiết, trợ lý truy vấn và lập báo cáo theo lịch.

- Java 21; Java Swing + FlatLaf; SQL Server/JDBC; NetBeans/Maven.
- Không thay SQL Server bằng dữ liệu giả khi kết nối thất bại.
- Kiểm thử Java ngoại tuyến không đồng nghĩa đã nghiệm thu trên Windows hoặc SQL Server thực.

## 2. Dashboard chi tiết

Năm & nguồn có thể lọc, phân biệt `IsSynthetic=1` (DEMO) và `IsSynthetic=0` (chưa xác minh tính thực tế). Chỉ tính đơn HOAN_THANH.

Có 8 KPI: doanh thu, lãi gộp, số đơn hoàn thành, sản lượng bán, biên gộp, giá trị đơn trung bình, tồn kho tổng và SKU sắp/hết. Các tab: biểu đồ doanh thu/lãi theo tháng, chi tiết 12 tháng (doanh thu/giá vốn/lãi/biên), top 10 SKU, hiệu quả theo danh mục. Xuất Excel 4 sheet. **Lãi gộp không phải lãi ròng**. Tồn kho hiện dựa trên tính toán của schema và cần kiểm thử/đối chiếu nghiệp vụ thực tế.

## 3. Trợ lý quản lý

Vào menu `Trợ lý quản lý`. Hỏi tiếng Việt như:

- Doanh thu tháng này so với tháng trước?
- Top sản phẩm bán chạy quý này?
- Hàng nào sắp hết?
- Nên nhập thêm mặt hàng nào?
- Marketing đẩy tồn như thế nào?
- Khách hàng nhóm tuổi nào có mẫu đủ tin cậy?

Trợ lý hiện là **AI-lite: phân loại ý định bằng quy tắc và truy vấn SQL cố định qua PreparedStatement**. KHÔNG phải chatbot LLM, không dùng API trả phí, không suy luận câu hỏi ngoài các nhóm hỗ trợ. Mọi câu trả lời hiển thị rõ nguồn DEMO/IsSynthetic. Nhận định marketing cần người quản lý phê duyệt; không tự sửa đơn hàng, tồn, giá hoặc nhắn khách.

Trợ lý không yêu cầu cấu hình Ollama. Nếu cần LLM thật có RAG/SQL tool-call phải thêm mô hình cục bộ, quy trình cấp quyền và kiểm thử riêng; chưa thuộc V3.4.

## 4. Tự động xuất Excel định kỳ

Vào `Báo cáo tự động` → chọn các kỳ Ngày/Tuần/Tháng/Quý/Năm → điền giờ HH:mm → chọn nguồn → **Bật** và **Lưu cấu hình**.

- Chế độ tự động **TẮT mặc định**, chỉ chạy khi bạn cho phép.
- Theo kỳ **đã hoàn tất**, ví dụ ngày 21/11 thì báo cáo Ngày của 20/11, tháng 11 thì Tháng 10.
- Đường dẫn mặc định Windows: `%USERPROFILE%\TechStoreReports\` (không lưu trong source/ZIP).
- Khi app đang chạy: kiểm tra lịch mỗi 5 phút. Không tự gửi email/Zalo, không truyền dữ liệu ra Internet.
- Cơ chế idempotency: `completed.properties` ghi kỳ cuối đã xuất, tránh trùng nếu mở lại app hay Task Scheduler chạy lại.
- Giao diện có `Tạo báo cáo ngay` để xuất thử kỳ vừa hoàn tất khi có SQL Server.
- Cần lưu ý: nếu không khởi động hệ thống trong vài kỳ, bản hiện tại chỉ bù lại **kỳ gần nhất** cho mỗi loại, không tự xuất toàn bộ kỳ đã bỏ lỡ.

### Khi tắt phần mềm

Ứng dụng Desktop KHÔNG tự chạy nền khi Windows tắt hoặc khi app đã đóng. Để xuất khi app đóng và Windows vẫn đang bật / tài khoản đăng nhập:

1. Chạy build Maven thành công.
2. Mở mục Báo cáo tự động và **bật lịch** bằng tay.
3. Trong PowerShell ở thư mục dự án, chạy:

   `powershell -NoProfile -ExecutionPolicy Bypass -File .\SETUP_REPORT_SCHEDULE.ps1`

4. Lịch Windows mặc định 07:05 mỗi ngày (phụ thuộc giờ và timezone máy), dùng lệnh `--report-job`, không mở GUI.
5. Mở Windows Task Scheduler để kiểm tra tác vụ `TechStoreManagerPeriodicReports`, bật `Run task as soon as possible after a scheduled start is missed` nếu cần.
6. Lệnh gỡ lịch: `Unregister-ScheduledTask -TaskName TechStoreManagerPeriodicReports -Confirm:$false`.

Script Windows CHƯA được chạy kiểm thử trên Windows của bạn, vì vậy chỉ xác nhận sau khi chạy thử trên máy.

## 5. Kiểm tra bắt buộc trên Windows

1. Build trên NetBeans (`mvn clean verify` / `BUILD_AND_TEST.bat`), cấu hình SQL trong `config.properties`.
2. CRUD Thêm/Sửa/Xóa/Xem trên dữ liệu thử, kiểm tra lại bằng SSMS, đặc biệt sau tắt mở.
3. Dashboard theo năm/nguồn: đối chiếu SUM từng nhóm bằng SQL Server; kiểm tra lãi và giá trị đơn trung bình.
4. Trợ lý: hỏi doanh thu một kỳ có giao dịch, so với báo cáo Excel cùng kỳ.
5. Thử truy vấn lúc mất SQL và kiểm tra thông báo lỗi, không xuất số bịa.
6. Bật lịch, chọn một kỳ, dùng `Tạo báo cáo ngay`, mở Excel, so sánh từng sheet và số liệu SQL.
7. Nếu dùng Windows Task Scheduler, chạy thử thủ công từ Task Scheduler, kiểm tra file và log `job.log`.
8. Chụp ảnh giao diện Windows khi đã kết nối SQL, thay ảnh minh họa trước khi nộp chính thức.

## 6. Ảnh trong docs/evidence/v34

- `dashboard-offline-preview.png`: mã GUI thực chạy trong Linux ảo với **số liệu MINH HỌA** được nạp vào các component. KHÔNG phải dữ liệu SQL.
- `copilot-offline-preview.png`, `schedule-offline-preview.png`: ảnh thực của hai màn hình Java Desktop, chưa kết nối SQL Server.

## 7. Chưa hoàn tất

Chưa có nghiệm thu SQL Server trên Windows, lịch Task Scheduler thực tế, ảnh thật đầy đủ cho 100 sản phẩm, trò chuyện LLM, gửi email định kỳ hoặc báo cáo PDF tự động. Nêu rõ hạn chế này trong báo cáo môn Kỹ năng nghề nghiệp.

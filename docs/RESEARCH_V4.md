# RESEARCH_V4 — Internet / nguồn chính thức (21/11/2026)

## Phạm vi
Đọc các hướng dẫn công khai về quản lý tồn kho, báo cáo, thiết kế Java Swing, JDBC và mô hình thống kê. Nghiên cứu tài liệu; KHÔNG sao chép giao diện, assets hoặc mã nguồn của sản phẩm khác. Các ý tưởng dưới đây là tham khảo, không phải bằng chứng đã triển khai đủ tính năng.

| Nguồn chính thức | Nội dung có thể học hỏi | Quyết định đối với TechStore | Đã thực hiện V4 |
|---|---|---|---|
| Odoo Inventory — Replenishment Report: https://www.odoo.com/documentation/master/applications/inventory_and_mrp/inventory/warehouses_storage/replenishment/report.html | Forecasted quantity, lead time, ngưỡng đặt hàng | Giữ cảnh báo số ngày đủ hàng; đề xuất không được tự mua | V3.6 giữ nguyên; chưa đối chiếu thực tế |
| ERPNext — Stock Ledger: https://docs.frappe.io/erpnext/stock-ledger | Ledger ghi từng biến động kho | Cần nhật ký stock movement và reconciliation riêng thay vì chỉ TonDau - sold | Chưa triển khai; ưu tiên P1 |
| Zoho Inventory — Inventory Reports: https://www.zoho.com/us/inventory/help/reports/inventory-reports.html | Aging/reorder level và báo cáo | Đề xuất báo cáo tồn 30/60/90 ngày có cơ sở ngày nhập | Chưa triển khai vì thiếu dữ liệu lô nhập |
| FlatLaf — Customizing: https://www.formdev.com/flatlaf/customizing/ | Font, component.arc, rounded buttons | Áp dụng arc/row colors, làm rõ nhãn | Có cải thiện trên Swing |
| FlatLaf — Tables: https://www.formdev.com/flatlaf/components/table/ | JTable styling, selection, alternating rows | Kích thước cột và bảng phân tích | Có trang ML Lab mới |
| Scikit-learn — TimeSeriesSplit: https://scikit-learn.org/stable/modules/generated/sklearn.model_selection.TimeSeriesSplit | Tránh chia ngẫu nhiên chuỗi thời gian | Chia train/validation/test theo ngày, dùng lag quá khứ | Có Python pipeline |
| Ollama — API Structured Outputs: https://docs.ollama.com/api | LLM có thể trả về cấu trúc; cần hậu kiểm | Đề xuất structured tool-calling + quyền truy cập read-only | V3.5 vẫn dùng SQL cố định, chưa làm tool calling tự động |
| Microsoft — JDBC Driver: https://learn.microsoft.com/en-us/sql/connect/jdbc/microsoft-jdbc-driver-for-sql-server | Kết nối SQL/TLS | Giữ PreparedStatement/timeout; yêu cầu test Windows | V3.6 giữ nguyên |
| Microsoft — Backup & Restore: https://learn.microsoft.com/en-us/sql/relational-databases/backup-restore/back-up-and-restore-of-sql-server-databases/ | Backup trước migration và diễn tập restore | Chỉ có công cụ thủ công; chưa có bằng chứng restore | Chưa nghiệm thu |

## Ý tưởng UI/UX ưu tiên (không bê nguyên thiết kế)
- Dashboard phải chia nguồn số liệu DEMO/THỰC rõ, không tô số 0 thành doanh thu nếu không thể kết nối SQL.
- Mọi KPI có tiêu đề, đơn vị, kỳ, định nghĩa, nguồn SQL và khả năng đối soát.
- AI Evaluation Lab thêm đường đo trước khi tuyên bố "AI đã cải thiện".
- Biểu đồ Actual/Predicted chỉ hiển thị khi đã sinh từ kết quả huấn luyện thật của pipeline. Không làm ảnh giả.
- Để tối ưu laptop 16GB, không train LLM; ưu tiên Qwen cục bộ và RandomForest demo có giới hạn.

## Đánh giá tính khả thi
- **P0**: Build Maven, chạy SQL trên Windows, thử giao dịch thật; đây là điểm chưa được xác minh.
- **P1**: Stock ledger; nhập ảnh có xét bản quyền và chống lỗi; audit thao tác.
- **P2**: RAG, forecast mô hình ngoài dữ liệu DEMO; cần dataset được phép và đánh giá mẫu độc lập.
- **P3**: hiệu ứng giao diện, nhiều chart nếu không tăng giá trị phân tích.

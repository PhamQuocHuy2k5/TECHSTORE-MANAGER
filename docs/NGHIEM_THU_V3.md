# Nghiệm thu V3.0 — 20/11/2026

| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| Biên dịch Java 21 toàn bộ mã chính | PASS | TEST_V3.sh |
| DomainRules/CsvUtil | PASS 19 assertions | offline.log |
| Danh mục nguồn ảnh | PASS kiểm tra chuỗi, không tải ảnh | offline.log |
| Bulk import SKU, ảnh lỗi, trùng, ghi đè | PASS mẫu kiểm thử cục bộ | offline.log |
| XLSX nhiều sheet, chart, số, text an toàn | PASS đọc lại bằng openpyxl | xlsx-readback.log |
| Normalize giỏ hàng, SKU | PASS kiểm thử offline | offline.log |
| Seed 12/30/100/128, doanh thu 492460000, lãi gộp 91290000 | PASS tĩnh | offline.log |
| GUI Java (Swing fallback, lỗi thiếu JDBC) | PASS khởi động | gui.log, gui-no-database.png |
| Maven, JDBC driver, FlatLaf | BLOCKED thiếu Maven/dependency | cần Windows |
| Migration 06 và toàn bộ CRUD SQL | BLOCKED thiếu SQL Server | cần chạy SSMS |
| Đơn nhiều sản phẩm / nhập kho / rollback | BLOCKED tích hợp | cần chạy TC23–28 |
| Ảnh thật | BLOCKED tải; 0 ảnh SP trong ZIP | DNS fail upload.wikimedia.org |
| PDF nộp cuối kỳ / CD | Chưa đạt | PDF nháp, thiếu thông tin và bằng chứng Windows |

## Kịch bản nghiệm thu bổ sung (chưa chạy)
- TC23: Tạo 2 SKU trong cùng giỏ. Kiểm tra 1 header/2 detail, tồn giảm đúng từng SKU, giá lịch sử được lưu.
- TC24: Tạo giỏ 2 SKU, một SKU vượt tồn. Phải không tạo header/details và tồn cả hai không đổi.
- TC25: Nhập 5 đơn vị, tồn khả dụng tăng 5, có một phiếu nhập; doanh thu không đổi. Kiểm tra lịch sử giá nhập không làm giá vốn đơn cũ đổi.
- TC26: Nhập số lượng 0, âm hoặc quá giới hạn; không ghi phiếu và không tăng tồn.
- TC27: Chọn năm không có đơn: doanh thu/lãi/số đơn bằng 0; tổng sản phẩm và tồn hiện tại không thay đổi. Đối chiếu năm 2026 với `SQL_VERIFY_V3.sql`.
- TC28: Xuất Excel thật từ Dashboard SQL Server, xác nhận 3 sheet, biểu đồ, VND số, tổng doanh thu khớp SQL.
- TC29: Bấm Sửa khi chưa chọn dòng, không được mở form Thêm; kiểm tra Xóa sản phẩm đã có phiếu nhập không làm hỏng lịch sử.
- TC30: Kiểm tra ảnh từng SKU, ghi nguồn và giấy phép, thử dùng offline sau khi tải. 12/12 ảnh đúng model là mục tiêu, chưa đạt.
- TC31: Windows 1366x768, 1920x1080 và 125% scale: không tràn form/không ẩn nút; dùng cuộn khi cần. Kiểm tra các form CRUD khi SQL chậm.

V3.0 chưa phải bản FINAL đã nghiệm thu; không chấm điểm 90/100 khi chưa chạy được các mục P0 SQL/CRUD.

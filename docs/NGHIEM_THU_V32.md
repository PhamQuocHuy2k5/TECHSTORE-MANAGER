# TECHSTORE MANAGER V3.2 — Biên bản kiểm tra trong môi trường hiện tại

Ngày thực hiện: 21/11/2026. Căn cứ: mã nguồn V3.1 đã cung cấp trong cuộc trò chuyện, nâng cấp cục bộ trên JDK 21 Linux.

## Đã thực hiện

1. Thêm `PeriodReports.java`, dùng SQL có tham số, tính báo cáo theo Ngày/Tuần/Tháng/Quý/Năm, so sánh kỳ trước, top sản phẩm, xuất XLSX; thêm điều hướng/trang trong `Main.java`.
2. Thêm `InventoryAdvisor.java` (mô hình thống kê minh bạch TS-WMA-1.0), dự báo theo hai cửa sổ 28 ngày, giới hạn dữ liệu, MAE/WAPE, gợi ý nhập được duyệt thủ công; thêm trang `AI Tồn kho`.
3. Không thay đổi CSDL và dữ liệu seed, không phá hủy file hay chỉnh sửa lịch sử tồn kho. Sử dụng schema từ phiên bản V3.1 đã có.
4. Chỉnh `pom.xml` phiên bản 3.2.0, `RUN_APP.bat` phiên bản JAR 3.2.0, `BUILD_AND_TEST.bat` chạy thêm `TEST_V32.bat`.
5. Khảo sát rủi ro: lịch sử DEMO thưa, AI có thể từ chối dự báo nhiều SKU — đây là hoạt động đúng theo tiêu chí kiểm chứng, không phải lỗi dữ liệu giả.

## Kết quả kiểm thử đã chạy

| Hạng mục | Lệnh / bằng chứng | Trạng thái |
|---|---|---|
| Biên dịch Java 21 và V3.2 | `bash scripts/TEST_V32.sh` | PASS |
| Phép kiểm tra V3.2 | `V32SelfTest` | 26 PASS |
| Bộ kiểm thử V3.0 | `bash scripts/TEST_V3.sh` | PASS (19 assertions + image/import tests + XLSX) |
| Bộ nhập Excel/ảnh V3.1 | `bash scripts/TEST_IMPORT_V31.sh` | PASS (14 offline) |
| Khởi động cửa sổ GUI Linux ảo | `xvfb-run ... GuiSmokeTest` | PASS (không có SQL) |
| XLSX có chart + sheet | Kiểm tra ZIP OOXML trong self test | PASS |
| SQL Server trên Windows | Chưa có phiên SQL Server Windows trong môi trường này | BLOCKED |
| Chạy thao tác báo cáo/AI SQL thực | Chưa kết nối được SQL Server | BLOCKED |
| Test toàn bộ giao diện FlatLaf trên Windows | Không có máy Windows để chạy | BLOCKED |
| Kiểm tra sai số trên bộ dữ liệu bán hàng thật | Chưa có dữ liệu giao dịch thực tế | BLOCKED |

**Không đánh dấu sản phẩm FINAL khi chưa kiểm thử Windows/SQL và đối chiếu report với truy vấn SQL thực trên máy người dùng.**

## Kịch bản nghiệm thu trên laptop Windows

1. Sao lưu DB `TechStoreManagerDemo` trước khi chạy. Với DB V3.1 đã cài đủ script 01–06, không cần chạy thêm script SQL.
2. Copy `config.example.properties` thành `config.properties`, cấu hình SQL Server, kiểm tra bằng SSMS.
3. Chạy `BUILD_AND_TEST.bat`, `RUN_APP.bat`; ghi nhật ký (nếu SQL lỗi, không gắn PASS).
4. Vào Báo cáo đa kỳ → chọn **Tháng** `2026-10-21` / DEMO, so sánh tổng doanh thu và số đơn bằng SQL từ `DemoOrders`/`DemoOrderDetails` lọc `[2026-10-01,2026-11-01)`.
5. Kiểm tra tuần cắt năm `2027-01-01` (bắt đầu thứ hai `2026-12-28`), Quý IV 2026 và so sánh kỳ trước.
6. Xuất Excel, mở bằng Microsoft Excel kiểm tra 3 sheet, biểu đồ và số liệu kiểu số.
7. Vào AI Tồn kho, xác minh SKU không đủ lịch sử hiển thị "THIẾU DỮ LIỆU", không tự tạo phiếu nhập; với dữ liệu phù hợp đối chiếu 84 ngày, công thức và MAE/WAPE.
8. Test lại Thêm/Sửa/Xóa, nhập sản phẩm+ảnh V3.1, tồn kho, phiếu nhập và hóa đơn sau khi nâng cấp.

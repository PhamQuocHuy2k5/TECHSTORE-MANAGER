# BÁO CÁO KIỂM THỬ TECHSTORE MANAGER V3.6 PRO
Ngày: 21/11/2026 — Chỉ tính kết quả đã chạy trong môi trường Linux offline.

| Mã | Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|---|
| B01 | Biên dịch Java 21 | PASS | `javac -encoding UTF-8` |
| B02 | Self-test V3.6 (ABC, XYZ, tồn, cảnh báo, Excel, giỏ) | PASS 28/28 | `scripts/TEST_V36.sh` |
| B03 | Self-test quy tắc V1/V2 | PASS 19/19 | `SelfTest` |
| B04 | Nhập Excel/ảnh V3.1 | PASS 14 | `ProductBatchImportSelfTest` |
| B05 | AI Tồn kho/Báo cáo V3.2 | PASS 26 | `V32SelfTest` |
| B06 | AI Kinh doanh V3.3 | PASS 37 | `V33SelfTest` |
| B07 | Báo cáo định kỳ/Chat V3.4 | PASS 21/21 | `V34SelfTest` |
| B08 | Copilot Ollama giả lập trên loopback V3.5 | PASS 27/27 | `V35SelfTest` |
| B09 | Đối chiếu bộ dữ liệu DEMO tĩnh | PASS | `scripts/check_seed_static.py` |
| B10 | Render giao diện Kho thông minh PRO trên Linux ảo | PASS offline | `docs/evidence/v36/stockpro-preview-test-data.png` |
| B11 | Chạy với SQL Server trên Windows | BLOCKED | Chưa có kết nối đến máy của người dùng |
| B12 | Test Ollama thật / Qwen tiếng Việt | BLOCKED | Chưa chạy model thật ở môi trường này |
| B13 | Build Maven đầy đủ / NetBeans Windows | BLOCKED | Máy kiểm tra không có Maven/Windows |
| B14 | Sao lưu SQL Server, VERIFYONLY trên Windows | BLOCKED | Chưa có instance SQL Server |
| B15 | Nhập và kiểm tra 100 ảnh thật hợp lệ | CHƯA ĐẠT | Chưa có bộ ảnh đầy đủ trong source |

**Không lấy kết quả kiểm thử offline thay cho nghiệm thu tích hợp.**

## Ca nghiệm thu trên Windows bắt buộc
1. Khởi động từ `RUN_APP.bat` thành công với file config đã tạo trên máy.
2. Thêm, sửa, xóa, xem, tìm kiếm sản phẩm; mở SSMS đối chiếu dữ liệu thật trước/sau.
3. Chạy `Kho thông minh PRO`, lọc DEMO và IsSynthetic=0, đối chiếu doanh thu 90 ngày bằng SQL.
4. Kiểm chứng 4 nhóm ma trận ABC × XYZ cộng đúng tổng SKU.
5. Cho một SKU chỉ có 1–2 lần bán: hệ thống phải từ chối gợi ý lượng nhập.
6. Xuất Excel: sheet Top doanh thu, ABC/XYZ, Cảnh báo và Phương pháp phải hiện đủ, số tiền là kiểu số.
7. Nhập Excel + ảnh theo SKU, kiểm tra ảnh chính/phụ cùng sản phẩm, không ghép nhầm model.
8. Kiểm tra công cụ sao lưu trên thư mục dịch vụ SQL Server có quyền truy cập; thử restore ở database riêng nếu muốn nghiệm thu khôi phục.
9. Đóng/mở app, kiểm tra dữ liệu không mất; chạy lại lịch báo cáo để chắc chắn tránh xuất trùng.
10. Thử Ollama online và mất kết nối; AI không được bịa số liệu hoặc tự thực hiện thay đổi kinh doanh.

## Kết luận
Bản V3.6 là bản nâng cấp **mã nguồn + kiểm thử ngoại tuyến**, không phải bản phát hành sản xuất đã xác nhận Windows/SQL Server. Báo cáo học phần 40 trang V3.3 cần cập nhật khi có ảnh nghiệm thu V3.6 thật.

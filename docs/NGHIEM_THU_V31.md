# NGHIỆM THU TECHSTORE MANAGER V3.1 — IMPORT EXCEL/ẢNH

| Nhóm kiểm tra | Trạng thái | Bằng chứng |
|---|---|---|
| Biên dịch Java 21 | PASS | `javac -encoding UTF-8` với toàn bộ src/main/java |
| Parser XLSX OOXML | PASS (offline) | Fixture `docs/test-fixture-import.xlsx` |
| Parser CSV UTF-8 BOM | PASS (offline) | `ProductBatchImportSelfTest` |
| Trùng mã trong Excel | PASS (offline) | Từ chối và không ghi dữ liệu |
| Ảnh khai báo sai SKU | PASS (offline) | Từ chối trước nhập |
| ZIP có Excel + images/ | PASS (offline) | Ảnh test giả lập chỉ trong thư mục test tạm |
| Sao chép ảnh SKU đúng | PASS (offline) | `BulkPhotoImport` đã lưu JPG và sidecar |
| Ảnh cũ không ghi đè | PASS (offline) | `BulkPhotoImport` lần 2 báo đã có |
| Chặn traversal trong ZIP | PASS (offline) | Từ chối đường dẫn `../escape.csv` |
| Bộ kiểm thử V3 cũ | PASS (offline) | `scripts/TEST_V3.sh` + `scripts/check_seed_static.py` |
| SQL Server transaction nhập sản phẩm | CHƯA TEST | Không có SQL Server thật tại môi trường kiểm tra |
| NetBeans Maven package | CHƯA TEST | Không có Maven tại môi trường kiểm tra |
| Ứng dụng Java Swing Windows | CHƯA TEST | Không có Windows Desktop trong môi trường kiểm tra |
| Ảnh sản phẩm thật đủ 12 SKU | CHƯA ĐẠT | Không tự thêm ảnh giả vào bộ sản phẩm |

**Quan trọng:** Đây là bằng chứng tự kiểm tra ngoại tuyến, KHÔNG có nghĩa phần nhập SQL trên máy Windows đã được nghiệm thu. Sau khi cấu hình SQL Server phải chạy thử 1 lần với 2–3 SKU mới; đối chiếu bản ghi SQL và ảnh trong `assets/products`.

**Nguyên tắc an toàn:** dữ liệu SQL chạy theo một transaction và rollback khi lỗi; ảnh sao chép SAU COMMIT, có kết quả riêng. Nếu ảnh lỗi thì người dùng cần nhập lại ảnh, không được thông báo SQL đã rollback. Mặc định bỏ qua SKU cũ, cập nhật cũ không sửa tổng nguồn hàng (`TonDau`).

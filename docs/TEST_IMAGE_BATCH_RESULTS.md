# Kết quả kiểm tra bộ nhập ảnh V2.2 — 18/11/2026

Môi trường kiểm tra: Linux, OpenJDK 21.0.12.1, không có SQL Server và không có mạng ảnh bên ngoài.

- `javac -encoding UTF-8 -d build/classes src/main/java/vn/techstore/*.java`: **PASS**, biên dịch toàn bộ Java source.
- `bash scripts/TEST_BULK_IMAGES.sh`: **PASS**. Tạo ảnh tổng hợp trong thư mục tạm rồi kiểm tra: ghép đúng SKU, ảnh chính + ảnh phụ, từ chối mã lạ, từ chối file hỏng, phát hiện trùng vị trí ảnh, chạy lại không ghi đè, không xóa file gốc, không nhận ảnh thủ công là ảnh có quyền CC. Ảnh tổng hợp chỉ phục vụ test, **không đóng gói thành ảnh sản phẩm**.
- `bash scripts/TEST_IMAGES.sh`: **PASS** — danh sách bốn nguồn ảnh CC, URL, tác giả, giấy phép và bảo vệ đường dẫn.
- `bash scripts/TEST_OFFLINE.sh`: **PASS** — 19 assertions từ V2.1.
- `xvfb-run -a java -Djava.awt.headless=false -cp build/classes:build/test-classes vn.techstore.GuiSmokeTest`: **PASS** — cửa sổ Java Desktop mở trên Linux Xvfb khi không có SQL Server; không xác minh các nút phải tải dữ liệu SQL.

**BLOCKED/chưa kiểm tra:** tải ảnh Commons qua mạng, import trực tiếp trên máy Windows + SQL Server, build Maven (chưa cài Maven ở môi trường này), giấy phép và model của ảnh người dùng tự nhập. Không được ghi PASS cho các mục này.

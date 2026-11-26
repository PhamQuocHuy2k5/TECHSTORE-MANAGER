# AUDIT_V2 — TECHSTORE MANAGER

**Ngày kiểm toán:** 18/11/2026. **Đầu vào:** ZIP V1.0 2 file Java (`Main.java`, `Db.java`), 3 SQL scripts, data demo, README, logo.

| ID | Mức | Nơi phát hiện V1 | Nguyên nhân / hậu quả | Cách xử lý V2 | Trạng thái |
|---|---|---|---|---|---|
| A01 | P0 | `database/01-demo-data.sql`: 4 DROP TABLE | Chạy lại phá dữ liệu người dùng | Loại DROP, `IF NOT EXISTS` cho 270 bản ghi | Sửa tĩnh; **chưa chạy SQL** |
| A02 | P1 | `DemoProducts.DanhMuc/ThuongHieu` | Dữ liệu phân loại là string không FK | Migration 04 thêm FK, orphan check, index | Sửa tĩnh; **chưa chạy SQL** |
| A03 | P1 | UI `showPage` V1 | JDBC trên EDT gây treo khi mạng chậm | Page data tải trong `SwingWorker` | **javac PASS**, chưa thử SQL |
| A04 | P1 | V1 không có `src/test` | Không regression tự động | Offline `SelfTest` (19), JUnit 10; SQL seed static check | Offline **PASS**, JUnit chưa chạy Maven |
| A05 | P1 | Product Form V1 | Thiếu NCC, bảo hành, mô tả, trạng thái | Migration 05 + UI + FK | **javac PASS**, CRUD SQL chưa test |
| A06 | P1 | `imageFromRow` V1 | Chỉ mở URL, không hiển thị ảnh cục bộ | Hộp thoại ảnh local đã cấp quyền + nguồn tham khảo | **javac PASS**, ảnh local thiếu |
| A07 | P1 | 3 URL ảnh cho 12 sản phẩm | Không đủ nguồn ảnh, chưa xác minh quyền | Không tải ảnh không rõ quyền; danh mục ảnh thiếu | **BLOCKED quyền sử dụng / nguồn** |
| A08 | P2 | V1 logo chỉ trong `assets` | Chưa tích hợp icon | Có icon PNG tại resources + `JFrame.setIconImage` | **javac PASS**, hiển thị cần Windows |
| A09 | P1 | Form sản phẩm và CSV | Trường thiếu validate; CSV có nguy cơ công thức Excel | DomainRules, CSV neutralization | **SelfTest PASS** |
| A10 | P2 | V1 stock/order buttons | Màn hình xem nhưng hiển thị thao tác Sửa/Xóa không phù hợp | Ẩn hành động không hỗ trợ, đổi Sửa → Chi tiết đơn | **javac PASS**, chưa UI test sau SQL |
| A11 | P1 | Toàn bộ dự án V1 | Chưa chạy được SQL Server end-to-end | Kịch bản 22 TC, đối chiếu SQL đọc-only | **BLOCKED không có SQL Server** |
| A12 | P2 | V1 chưa launcher / PDF | Chưa đủ bộ nộp | RUN_APP.bat, scripts, báo cáo nháp, archive | **Tạo file**, chưa chạy Windows |
| A13 | P1 | CRUD form và dialog V2 | Các thao tác con vẫn gọi JDBC trên EDT | Ghi nhận và đặt là hạng mục tiếp theo | **OPEN (P1)** |
| A14 | P1 | Maven NetBeans V2 | Maven/Windows không sẵn trong môi trường | pom.xml + JUnit + hướng dẫn | **BLOCKED build Maven/Windows** |

**Quy tắc phân loại:** "Sửa tĩnh" tức đã thay code và kiểm tra cú pháp/logic độc lập, không suy diễn thành đã chạy thành công với SQL Server. Không có mục tích hợp SQL được đánh PASS.

## Lệnh đã chạy trong môi trường Linux

```sh
javac -encoding UTF-8 -d build/classes $(find src/main/java -name '*.java')
./scripts/TEST_OFFLINE.sh
python scripts/check_seed_static.py
xvfb-run -a -s '-screen 0 1440x900x24' java -cp build/classes vn.techstore.GuiSmokeTest docs/evidence/gui-error-state-linux.png
```

Đã chạy: **javac 0 lỗi; SelfTest PASS 19/19; seed static PASS; GUI boot PASS trong Linux Xvfb khi SQL driver không hiện diện**. Bằng chứng ảnh: `docs/evidence/gui-error-state-linux.png`; ảnh chỉ chứng minh app hiển thị trang lỗi, không phải Dashboard kết nối thành công.

Không chạy: `mvn clean test`, `mvn package`, SQL Server, NetBeans/Windows GUI, tích hợp CRUD, JUnit 10 bài, hiệu năng trên Windows, hiển thị ảnh có bản quyền.

## Rủi ro cần người triển khai xác minh

1. Chạy migration trên bản sao DB, kiểm tra data/FK và rollback nếu không phù hợp.
2. Tạo/sửa/xóa sản phẩm, danh mục, NCC qua JDBC; kiểm tra bằng SSMS; test cạnh tranh đơn hàng.
3. Kiểm tra xem giá trị dữ liệu tùy chọn null và trạng thái được lưu đúng.
4. Chạy Maven + FlatLaf trên Windows, chụp ảnh GUI sau tải dữ liệu SQL; kiểm tra 1366×768.
5. Không tuyên bố ảnh sản phẩm là đúng model hoặc được cấp phép nếu chưa có chứng cứ.

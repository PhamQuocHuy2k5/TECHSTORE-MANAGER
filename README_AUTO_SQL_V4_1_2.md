# TECHSTORE MANAGER V4.1.2 — CHẠY MỘT LẦN & TỰ KẾT NỐI SQL SERVER

> Trạng thái kiểm thử: mã Java biên dịch và 8/8 kiểm tra cấu hình mới PASS trên Linux. **Không thể xác minh SQL Server, Windows Authentication, Maven và giao diện thực tế trên laptop của bạn trong môi trường này.**

## 1. Một lần nhấp đúp

1. Giải nén toàn bộ ZIP (không chạy trực tiếp trong WinRAR).
2. Cài **JDK 21**, **Apache Maven** (hoặc NetBeans có Maven) và **SQL Server Express / Developer** đã tạo cơ sở dữ liệu `TechStoreManagerDemo`.
3. Đăng nhập Windows bằng tài khoản có quyền đọc/ghi phù hợp trong SQL Server. Kiểm tra có thể mở database bằng **SSMS → Windows Authentication**.
4. **Nhấp đúp `START_TECHSTORE.bat`**. Không cần sửa `db.server` thủ công khi máy có instance cục bộ chạy và Windows Auth hợp lệ.
5. Công cụ đọc các dịch vụ SQL và registry để tìm tên instance/port; thử kết nối Windows Auth bằng .NET; kiểm tra đủ 11 bảng nghiệp vụ và các cột bắt buộc từ migration 05; ghi `config.properties` (không lưu mật khẩu); build Maven; lấy thư viện auth chính thức qua Maven Central nếu thiếu; chạy thử kết nối **JDBC thật**; **chỉ khởi động giao diện nếu JDBC PASS**.
6. Những lần sau cũng chỉ mở `START_TECHSTORE.bat` hoặc `RUN_APP.bat` (tương đương).

> Có Internet trong lần build/đặt DLL Windows authentication đầu tiên. Windows SQL Auth qua Microsoft JDBC 12.8.1 cần `mssql-jdbc_auth-12.8.1.x64.dll` tương ứng Java x64; ứng dụng tìm ở `native/`. Mã không bỏ qua xác thực hoặc thử mật khẩu mặc định.

## 2. Nếu đây là lần đầu và chưa có database

Chạy **`INITIALIZE_DEMO_DB.bat`** *một lần*, sau khi xác minh SQL Server đã cài và Windows account có quyền tạo cơ sở dữ liệu. Đây là **thao tác tạo dữ liệu DEMO có xác nhận riêng**: script từ chối thực hiện nếu `TechStoreManagerDemo` đã tồn tại; không DROP/RESET database nào. Gõ đúng `TAO DEMO` để đồng ý tạo bảng và seed. Sau đó chạy `START_TECHSTORE.bat`.

Nếu CSDL đã tồn tại nhưng thiếu bảng/migration, **không chạy `INITIALIZE_DEMO_DB.bat`**, hãy sao lưu CSDL rồi chạy riêng script còn thiếu trong SSMS. Nếu báo lỗi thiếu bảng, không tự ý đổi tên DB để tránh ghi sai dữ liệu.

## 3. Nếu lần đầu đã dùng SQL Login

Nếu `config.properties` đã có `db.integratedSecurity=false`, chương trình sẽ **giữ nguyên file**, xác minh SQL Login qua JDBC và khởi động; không tự đổi sang Windows Auth. Mật khẩu không được in ra console hay log, và `config.properties` bị loại khỏi Git/gói nộp. Ưu tiên Windows Auth nếu có thể.

## 4. Kiểm tra trạng thái SQL và mã nguồn

- `CHECK_SQL_ONLY.bat`: kiểm tra máy cục bộ và JDBC dựa trên JAR đã build; không mở GUI.
- `AUTO_SQL_SETUP.ps1`: chẩn đoán nâng cao, tùy chọn `-NoBuild`, `-StartApp`, `-Database TechStoreManagerDemo`.
- `local-logs/AUTO_SQL_LAST_RUN.txt`: log kiểm tra không chứa mật khẩu. Nếu lỗi, gửi log này (trước khi gửi rà soát thông tin tên máy/instance nếu muốn giữ riêng).
- `src/main/java/vn/techstore/SqlConnectionProbe.java`: chỉ đọc, xác thực SQL bằng JDBC và kiểm tra bảng bắt buộc.
- `src/test/java/vn/techstore/SqlAutoConnectSelfTest.java`: kiểm thử URL JDBC và an toàn cấu hình ngoại tuyến.
- Trên Windows với NetBeans: File → Open Project → chọn thư mục có `pom.xml`, Clean and Build.

### Các lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| SQL service đang dừng | `services.msc` → bật `SQL Server (SQLEXPRESS)`; công cụ không tự thay đổi Windows service. |
| Không thấy instance | Kiểm tra SSMS có kết nối được đến `localhost\\SQLEXPRESS` hay không; xác minh Registry/SQL Browser. |
| Không tìm thấy database | Nếu là lần đầu, chạy `INITIALIZE_DEMO_DB.bat` để tạo DEMO; nếu đã có DB, kiểm tra tên/quyền. |
| Windows Auth thất bại | Cấp quyền đúng cho Windows user trong SQL Server; không dùng tài khoản `sa`/mật khẩu đoán. |
| JDBC không tìm được DLL | Đảm bảo Maven tải `mssql-jdbc_auth-12.8.1.x64.dll` vào `native/`, Java 64-bit. |
| Named instance không kết nối TCP | Bật TCP/IP trong SQL Server Configuration Manager, cấu hình port hoặc SQL Server Browser; sau đó khởi động lại SQL service có sự đồng ý của người quản trị. |
| Maven thiếu trong PATH | Cài Maven hoặc build `pom.xml` bằng NetBeans; chạy lại launcher sau khi có JAR. |
| Lỗi certificate SQL | `db.trustServerCertificate=true` chỉ dùng trên máy LOCAL phát triển, không dùng thay chứng chỉ hợp lệ khi triển khai thực. |

## 5. Giới hạn kiểm thử, an toàn dữ liệu

Tự kết nối SQL chỉ hoạt động khi **SQL Server đã cài, service chạy, tài khoản có quyền và database chứa schema phù hợp**. Không thể tự kết nối đến máy chưa cài SQL Server, không thể tự nâng quyền hoặc xác nhận từ Linux rằng Windows của bạn đang chạy được. Phần DEMO vẫn ghi nhãn MÔ PHỎNG.

Launcher **không DROP, DELETE, CREATE hoặc ALTER database**; chỉ script `INITIALIZE_DEMO_DB.bat` riêng mới tạo CSDL DEMO có xác nhận. Việc cài các migration của V4.1 trên database đã dùng phải được làm có backup và kiểm tra.

Nguồn kỹ thuật Microsoft: https://learn.microsoft.com/en-us/sql/connect/jdbc/building-the-connection-url và https://learn.microsoft.com/en-us/sql/connect/jdbc/setting-the-connection-properties

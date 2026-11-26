# TECHSTORE MANAGER V5.0 — RELEASE CANDIDATE (CHƯA PHẢI FINAL)

Ngày bàn giao: 25/11/2026. Java 21 + Swing/FlatLaf + SQL Server, kế thừa V4.1.9.

## Những thay đổi đã sửa trong mã nguồn

1. Dashboard, báo cáo kỳ, phân tích thị trường và AI tồn kho: nguồn mặc định là giao dịch **IsSynthetic=0**. Không tự dựng doanh thu. Đơn bán hàng/khách hàng mới lưu `IsSynthetic=0` và sản phẩm tạo trực tiếp lưu `IsDemo=0`. Dữ liệu lịch sử gắn cờ 1 không bị xóa, không biến thành giao dịch thật.
2. Tên nhãn điều hướng, thống kê và phiếu đã được chuyển sang cách hiển thị vận hành. Một số tên bảng nội bộ vẫn có chữ `Demo` để **không phá schema đang kết nối**. **Quan trọng:** tồn kho, giá và catalog hiện có vẫn có thể chứa dữ liệu khởi tạo giả định từ V4; cần kiểm kê, xác minh và phân tách trước khi dùng thật.
3. Bảng sản phẩm, bộ sưu tập dạng thẻ, chi tiết/album theo SKU, tìm kiếm và lọc trạng thái ảnh. Ảnh được fit giữ nguyên tỷ lệ; POS có ảnh xem nhanh và cập nhật tổng theo giỏ.
4. Bổ sung `tools/real_photo_pipeline/PRODUCT_SOURCES.csv`: **40 trang tham khảo ứng viên** (12 SKU có từ trước + 28 dòng nguồn chính hãng/đối chiếu). Không được hiểu là 40 SKU đã nhập hay 40 ảnh đã có. `02_TAI_ANH_SAN_PHAM_THAT.bat` cố tải tối đa 6 ảnh ứng viên trên từng trang hãng vào `REVIEW_FIRST` nếu Internet/website cho phép; không có bước tự xác nhận bản quyền.
5. `03_DUYET_VA_NHAP_ANH.bat` bắt buộc **người kiểm duyệt đánh dấu đúng model và có quyền sử dụng**, điền giấy phép/nguồn/tên người duyệt vào `PHOTO_APPROVALS.csv`, mới được chuyển file JPG vào `assets/products/` kèm `.origin.txt` và SHA-256. Người quản lý chịu trách nhiệm đối chiếu chứng cứ. Mọi ảnh không duyệt phải được coi là ứng viên, không phải ảnh của SKU.
6. `00_CHAY_TECHSTORE_V5.bat` và các alias chuẩn gọi launcher mới, tránh sai JAR/JDBC từ V4.1.9; khi cần, tự sao chép mã vào đường dẫn ASCII dưới `%USERPROFILE%` rồi build Maven, xác thực class/JDBC, mở ứng dụng. Không init, migrate hay seed SQL tự động.

## Cách chạy trên laptop Windows đã dùng được V4.1.5

1. Sao lưu bản nguồn **`C:\Users\Admin\TECHSTORE_MANAGER_V415`**, đồng thời sao lưu DB qua SSMS. Không xóa/chỉnh sửa bản ổn định.
2. Giải nén ZIP vào thư mục **mới**, không đè V4.1.5 hay V4.1.9. Nếu OneDrive và đường dẫn tiếng Việt, launcher tạo bản sao dưới `C:\Users\Admin\TECHSTORE_MANAGER_V5_LOCAL` **lần đầu**. Nếu thư mục V5_LOCAL đã tồn tại, launcher sẽ giữ nguyên nội dung, không tự ghi đè bản đã có. Muốn cập nhật về sau phải tự đồng bộ mã nguồn một cách có kiểm soát.
3. Nhấp đúp **`00_CHAY_TECHSTORE_V5.bat`**. Script lấy `config.properties` và DLL **mssql-jdbc_auth-12.8.1.x64.dll** từ V4.1.5 khi V5 thiếu, Maven clean package, chọn **đúng** `target/techstore-manager-5.0.0-review.jar`, kiểm tra hai lớp `Main` và `SqlConnectionProbe`, probe JDBC rồi mở app.
4. Để có ảnh ứng viên cần **Python 3 và Pillow** (`py -3 -m pip install Pillow`), bấm `02_TAI_ANH_SAN_PHAM_THAT.bat`. Mở `tools/real_photo_pipeline/REVIEW_FIRST` và mẫu `PHOTO_APPROVALS.csv` để kiểm tra từng SKU/quyền sử dụng. Sau đó chạy `03_DUYET_VA_NHAP_ANH.bat` mới có ảnh được duyệt trong `assets/products`.
5. Chạy lại ứng dụng và mở **Sản phẩm → Bộ sưu tập ảnh**. Kết quả phụ thuộc ảnh đã được kiểm duyệt. Ảnh có quyền hạn chế hoặc sai biến thể tuyệt đối không nhập.

## Nghiệm thu đã thực hiện ngoại tuyến (Linux container, Java 21)

- `javac --release 21` cho toàn bộ `src/main/java`: **PASS** (cảnh báo deprecation, không chặn).
- `V5OperationalGateSelfTest`: **9/9 PASS**.
- `tools/V5_OFFLINE_AUDIT.py`: **16/16 PASS**.
- `scripts/TEST_V41.sh`: **24/24 PASS**, các phép kiểm thử quy tắc/logic V4.1.
- `scripts/TEST_IMPORT_V31.sh`: **14/14 PASS**, bộ nhập Excel/ảnh kiểm thử ngoại tuyến.
- `scripts/TEST_WEB_CATALOG_V415.sh`: **6/6 Python tests PASS**, hợp đồng CSV/XLSX PASS.
- `scripts/TEST_CHAT_V40.sh`: định tuyến ý định **120/120 PASS**, **không kiểm chứng đúng sai câu trả lời SQL/LLM**.
- `scripts/TEST_BULK_IMAGES.sh`: PASS quy tắc ghép SKU, chống ảnh lỗi/ghi đè.

## Những phần CHƯA hoàn thành / không được tuyên bố đã PASS

- **0 ảnh chụp sản phẩm đã tải kèm trong bản ZIP.** Không có 250+ ảnh sản phẩm chính hãng, ảnh đã duyệt, hay quyền tái phân phối đã kiểm chứng. Người dùng cần tải và phê duyệt ảnh. Mạng website có thể chặn việc tải tự động.
- **Chưa chạy được Maven full build và JDBC trên laptop Windows của người dùng** từ môi trường hiện tại; chưa nghiệm thu toàn bộ giao diện, CRUD, nhập kho, bán hàng và kiểm thử live SQL. Script cung cấp đường chạy để người dùng kiểm thử, không phải bằng chứng PASS.
- **Chưa chuẩn hóa toàn bộ 100+ SKU** thành dữ liệu sản phẩm chính thức; catalog ứng viên là dữ liệu tham khảo, không tự nhập vào SQL.
- **Chưa di chuyển dữ liệu sang database production mới** và chưa làm phép đối soát vật lý tồn kho. Giá, tồn đầu và SKU từ database V4 có thể là dữ liệu mẫu; dashboard doanh thu không còn lấy đơn mẫu nhưng **KPI tồn và danh mục vẫn có nguy cơ chứa tồn khởi tạo giả định**. Chỉ sử dụng chính thức sau kiểm kê, nhập liệu đã duyệt và tách dữ liệu.
- **Không có số liệu kiểm định ML trên giao dịch vận hành thực**, không coi dự báo đủ tin cậy trước khi có lịch sử bán thật.
- Chưa có báo cáo PDF/Word, PPT hoặc video bảo vệ hoàn thiện từ phiên bản mới.

## Quy tắc an toàn

- Không xóa `TechStoreManagerDemo`, không chạy script `INITIALIZE_DEMO_DB.ps1`, `AUTO_SQL_SETUP.ps1` hay `database/01-demo-data.sql` trên cơ sở dữ liệu đang dùng.
- Không bấm seed để tạo thêm hàng giả. Mọi tệp `.bat` cũ có tên khởi tạo đã được chặn; các PowerShell setup gốc giữ để tham chiếu, không chạy.
- Bản này không đóng gói `config.properties`, DLL riêng máy, secret, backup DB hay ảnh chưa được cấp phép.
- `mvn clean package -DskipTests` bỏ qua Unit Test trong bước mở ứng dụng nhanh, **không có nghĩa các test đã chạy trên Windows**. Chạy kiểm thử riêng trước khi nghiệm thu.

## Gate để gọi là bản FINAL

1. **JDBC PASS** trên laptop, Windows Authentication nhận đúng DLL.
2. Xác nhận báo cáo 0 giao dịch mô phỏng, chỉ tiêu SQL đối chiếu đúng, dữ liệu cũ không mất.
3. 100% SKU công bố chính thức có ảnh chính, thông số/biến thể và quyền sử dụng được kiểm duyệt.
4. Bán hàng → hóa đơn → trừ kho → thống kê → khởi động lại vẫn chính xác; CRUD/nhập hàng không lỗi.
5. Đánh giá AI trên dữ liệu thật, xuất báo cáo và kịch bản bảo vệ đủ bằng chứng.

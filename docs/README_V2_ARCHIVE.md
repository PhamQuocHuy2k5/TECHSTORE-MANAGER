# TECHSTORE MANAGER V2.1 — Java Desktop / NetBeans / SQL Server

**Bản nâng cấp từ mã nguồn V1.0.** Java 21, Swing + FlatLaf (Maven), JDBC với Microsoft SQL Server. Phần mềm quản lý cửa hàng máy tính, linh kiện, phụ kiện. Đây là **bản kiểm thử và học phần**, không phải phần mềm thương mại đã nghiệm thu.

## Tình trạng hiện tại (18/11/2026)

- **ĐÃ CHẠY:** `javac` toàn bộ mã Java chính bằng OpenJDK 21; 19 phép kiểm tra offline trong `SelfTest`; kiểm tra tĩnh seed SQL (12 sản phẩm, 30 khách DEMO, 100 đơn, 128 chi tiết, tính khớp doanh thu và lãi gộp); GUI mở thành công trên Linux Xvfb khi **không có SQL Server** và hiển thị trang lỗi kết nối.
- **CHƯA CHẠY ĐƯỢC Ở MÔI TRƯỜNG HIỆN TẠI:** `mvn clean test` / `mvn package` (không có Maven), tích hợp SQL Server (không có server/sqlcmd), GUI Windows/NetBeans (không có Windows/NetBeans), JUnit trong Maven (chưa tải dependency). **Không được coi những mục này là PASS.**
- Không có ảnh sản phẩm được xác minh quyền phân phối để đưa vào `assets/products`. URL từ V1 chỉ để tham khảo, **không tự khẳng định đúng ảnh/model hoặc đủ quyền dùng**.

## Những thay đổi so với V1

1. Script `database/01-demo-data.sql` giờ **không chứa DROP** và có `IF NOT EXISTS` cho mỗi bản ghi, hạn chế nguy cơ mất dữ liệu khi chạy lại. Phải sao lưu DB trước migration trong mọi trường hợp.
2. `04-integrity-migration.sql` tạo FK `DemoProducts.DanhMuc` và `DemoProducts.ThuongHieu`, kiểm tra record mồ côi, thêm index; không phá dữ liệu.
3. `05-products-upgrade.sql` bổ sung mã NCC (FK), bảo hành tháng, mô tả, trạng thái kinh doanh; form sản phẩm đọc/ghi các trường trên.
4. Trang Dashboard, Sản phẩm, Danh mục, Thương hiệu, NCC, Khách, Kho, Đơn: truy vấn ban đầu bằng `SwingWorker` thay vì chạy trên EDT.
5. Bổ sung tính tồn kho DEMO và cảnh báo tồn thấp trên Dashboard; biểu đồ theo năm hiện tại.
6. Bổ sung luật nhập liệu độc lập `DomainRules` (trống, quá dài, giá âm, số lượng tràn, bảo hành, URL HTTPS), `CsvUtil` phòng ngừa công thức Excel, `SelfTest` và JUnit.
7. Nút Thêm/Sửa/Xóa được ẩn trên trang không hỗ trợ (tồn kho), đổi "Sửa" đơn hàng thành "Chi tiết".
8. Logo gốc được tích hợp dạng icon ứng dụng trong `src/main/resources/assets`; màn hình xem ảnh cho phép xem **tệp cục bộ đã có quyền sử dụng** hoặc URL tham khảo, có thông báo nếu thiếu.
9. Có `RUN_APP.bat`, `BUILD_AND_TEST.bat`, kế hoạch kiểm thử, kết quả audit và hướng dẫn nộp bài.

## Cài đặt trên laptop Windows (bắt buộc thực hiện)

1. Cài **JDK 21**, **Apache NetBeans**, **Maven** (nếu dùng PowerShell), **SQL Server Express** và **SSMS**. Kết nối SQL Server qua SSMS trước; bật TCP/IP và chọn đúng named instance hoặc port.
2. Tạo backup cho mọi database hiện có trước khi chạy scripts. Lần đầu tạo database demo riêng `TechStoreManagerDemo`.
3. Chạy scripts trong **SSMS theo thứ tự**:
   - `database/01-demo-data.sql` — schema cơ bản + seed DEMO, chạy lại không reset bảng/dữ liệu.
   - `database/02-add-suppliers.sql` — bảng NCC.
   - `database/03-categories-brands.sql` — danh mục và thương hiệu.
   - `database/04-integrity-migration.sql` — FK + indexes.
   - `database/05-products-upgrade.sql` — các trường bổ sung.
4. **Nếu migration 04 báo orphan**, KHÔNG cố bỏ qua lỗi/không xóa dữ liệu. Xem `docs/SQL_VERIFY.sql`, sửa quan hệ tên trước khi chạy lại.
5. Copy `config.example.properties` → `config.properties`; sửa `db.server`, `db.port` (nếu cần), `db.user`, `db.password`. **Không gửi mật khẩu này qua chat, Git hay đĩa CD.** Đặt `config.properties` cạnh `pom.xml`.
6. NetBeans → File → Open Project → chọn thư mục có `pom.xml` → Clean and Build → Run. Hoặc trong terminal tại thư mục này:

```powershell
mvn -B clean verify
mvn -B package
java -jar target/techstore-manager-2.1.0.jar
```

7. Từ lần sau có thể dùng `RUN_APP.bat` nếu đã có JAR; lần đầu cần Maven/NetBeans tải thư viện. Script KHÔNG chạy SQL seed và KHÔNG làm mất dữ liệu.

### Kiểm thử offline, không cần SQL Server

```powershell
scripts\TEST_OFFLINE.bat
python scripts\check_seed_static.py
```

Bài JUnit sẽ chạy khi `mvn clean test` được thực thi thành công trong môi trường có Maven và truy cập dependency.

## Các chức năng

| Màn hình | Đã có mã nguồn | Cần nghiệm thu trên SQL Server |
|---|---|---|
| Dashboard | KPI sản phẩm/danh mục/khách/đơn, doanh thu, lãi gộp, tồn kho, biểu đồ tháng | Có |
| Sản phẩm | Thêm/Sửa/Xóa/Xem/Tìm, nhà cung cấp, bảo hành, mô tả, trạng thái, nguồn ảnh | Có |
| Danh mục, thương hiệu | Thêm/Đổi tên/Xóa, FK được bổ sung | Có |
| Nhà cung cấp, khách hàng | CRUD, tìm kiếm | Có |
| Tồn kho | Xem tồn, cảnh báo, xuất CSV | Có |
| Đơn hàng DEMO | Xem, chi tiết, tạo đơn 1 mặt hàng, transaction SQL | Có |
| Ảnh | Icon ứng dụng; xem ảnh local nếu được cấp quyền, mở nguồn tham khảo | Có |

**Hạn chế vẫn còn:** một số form/modal và thao tác CRUD gọi JDBC đồng bộ trên EDT (tải danh sách trang đã chuyển sang SwingWorker); dữ liệu NCC trong seed là trống; đơn hàng chỉ hỗ trợ một dòng và chưa hỗ trợ hủy/hoàn/phiếu nhập; chưa xuất `.xlsx`; chưa có ảnh local đã xác minh bản quyền; chưa tích hợp đăng nhập/phân quyền. Đây là những mục ngoài yêu cầu CRUD tối thiểu hoặc chưa đủ bằng chứng, không nên tuyên bố đã hoàn thành.

## Ý nghĩa của bộ dữ liệu

- Tên model sản phẩm tham chiếu tới model hiện hữu trong V1; model/URL không được xác minh độc lập trong bản nâng cấp ngoại tuyến này.
- Giá, tồn kho, khách hàng và giao dịch **DEMO/GIẢ LẬP**, không phải dữ liệu kinh doanh thật.
- Chỉ ghi nhận doanh thu/lãi gộp theo các đơn `HOAN_THANH`; giá vốn được lưu tại thời điểm lập đơn mô phỏng.
- Khi chạy các bài kiểm thử CRUD, dữ liệu thay đổi; không kỳ vọng luôn còn 12/30/100 sau thử nghiệm.

## Gửi giảng viên và lớp trưởng

Sản phẩm học phần cần có `STT_MSSV_Họ Tên.pdf` (tên thật và STT theo danh sách lớp), mã nguồn, database, hướng dẫn chạy. PDF kỹ thuật đi kèm là **bản nháp**, không tự thay thế báo cáo cuối kỳ; phải cập nhật MSSV, ảnh chụp demo Windows, kết quả test SQL và thông tin giảng viên trước khi nộp. **Đừng đưa `config.properties` chứa mật khẩu thật vào CD.**

## Cập nhật hình ảnh V2.1 (18/11/2026)

- Bổ sung `ProductImages.java` với danh mục **4 ảnh chụp model có thật và giấy phép CC BY-SA 4.0** từ Wikimedia Commons: MOU001 (G304/G305), MOU005 (G703), MOU006 (G403), MOU008 (G502 X PLUS 2026).
- Thêm công cụ `DOWNLOAD_REAL_IMAGES.bat` chỉ cần JDK 21; hoặc từ trang **Sản phẩm** nhấn **Tải ảnh CC**. Tải vào `assets/products/<MaSP>.jpg`, đặt ảnh nhỏ trong bảng và xem ảnh lớn. Các thao tác tải không sửa CSDL.
- CÓ GIỚI HẠN: môi trường tạo gói ZIP này không truy cập được máy chủ ảnh để tải tệp gốc; **ZIP chưa có ảnh JPG sản phẩm**, vì thế chưa tuyên bố 4 ảnh đã được tải hay chạy kiểm thử tải qua mạng. Chỉ sau khi chạy script trên laptop có Internet thì ảnh mới lưu local, xem được offline.
- Còn 8 model chưa tìm được ảnh đúng phiên bản với quyền tái phân phối đã kiểm chứng; phần mềm hiển thị *Chưa có*, tuyệt đối không dùng ảnh nhầm model hay ảnh AI.
- ĐỌC `docs/LICENSE_REAL_IMAGES.md` và `docs/PRODUCT_IMAGE_SOURCES.csv` để ghi công tác giả và điều kiện CC BY-SA 4.0. Ảnh giảm kích thước là bản phái sinh cùng giấy phép.
- V2.1 biên dịch bằng Java 21 và kiểm tra offline đạt. Chưa chạy kiểm thử SQL Server Windows cũng như kiểm thử tải ảnh thật qua Internet.

## Nâng cấp V2.2 — Nhập ảnh hàng loạt đúng mã sản phẩm (18/11/2026)

- Màn hình **Sản phẩm → Nhập ảnh loạt**: chọn thư mục chứa JPG/JPEG/PNG đã có quyền sử dụng. Ứng dụng lấy danh sách **SKU hiện có từ SQL Server** và chỉ nhập ảnh khớp đúng mã, ví dụ `LT001.jpg`, `LT001_2.png`. Không ghi đè ảnh cũ, không xóa ảnh gốc, không sửa SQL, báo lỗi tường minh.
- Công cụ offline **`NHAP_ANH_HANG_LOAT.bat`**: đặt ảnh vào `bulk_inbox/`, nhấp đúp BAT, đối chiếu `docs/SKU_LIST.txt` (danh sách 12 mã DEMO tại thời điểm phát hành), tự lưu vào `assets/products/`. Mã mới thêm SQL cần nhập qua giao diện hoặc cập nhật file danh sách.
- Bổ sung xem nhiều ảnh cho cùng một sản phẩm (tối đa 9 ảnh), nút trước/tiếp và nhãn nguồn ảnh.
- Các ảnh thủ công được **đánh dấu CHƯA xác minh ảnh/model/giấy phép**, không giả danh nguồn Commons. Ảnh đã có hồ sơ nguồn Commons được lưu sidecar với URL, tác giả, giấy phép.
- **`DOWNLOAD_REAL_IMAGES.bat`** giữ nguyên tác dụng tải 4 ảnh có hồ sơ CC đã kiểm tra trước đây; cần Internet mới tải được. V2.2 **không chứa sẵn 12 ảnh JPG**. Người dùng phải tự thu thập và xác minh 8 ảnh còn thiếu; không dùng ảnh AI hoặc tự ghép sai model.
- `docs/IMAGE_MATCHING_GUIDE.csv`, `docs/SKU_LIST.txt`, `docs/HUONG_DAN_NHAP_ANH_HANG_LOAT.md` hướng dẫn đặt tên/đối chiếu.
- Kiểm tra bằng `scripts/TEST_BULK_IMAGES.bat`: các tình huống SKU đúng/sai, nhiều ảnh, ảnh hỏng, ảnh trùng, nhập lại không ghi đè, ảnh nguồn chưa xác minh. Kiểm thử cục bộ có bằng chứng; **chưa xác nhận SQL Server Windows và tính năng tải mạng**.

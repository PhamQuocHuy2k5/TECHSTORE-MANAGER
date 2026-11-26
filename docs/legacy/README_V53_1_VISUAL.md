# TECHSTORE MANAGER V5.3.1 — CATALOG VISUAL ARTWORK PATCH

**Tình trạng nghiệm thu: CHƯA HOÀN THIỆN TOÀN BỘ.** Đây là bản nâng cấp trực tiếp trên source V5.3, không phải bản xác nhận SQL Server đã hoạt động trên Windows.

## Thay đổi đã triển khai (source thật)

1. Thêm `src/main/java/vn/techstore/ProductArt.java`: 13 loại minh họa vector Java2D (chuột, bàn phím, CPU, tai nghe, SSD, RAM, webcam, laptop, màn hình, mainboard, GPU, PC và phụ kiện). Mỗi ảnh đại diện cho **danh mục**, tuyệt đối không dùng làm ảnh model/variant thật, không ghi vào SQL, không đánh dấu ảnh duyệt.
2. Màn hình **Khám phá sản phẩm** hiển thị minh họa đẹp khi SKU chưa có ảnh, thay vì lặp biểu tượng nhạt. Tất cả tranh minh họa đều gắn nhãn rõ ràng “KHÔNG PHẢI ẢNH MODEL”.
3. Danh mục **ngoại tuyến** được xen kẽ các nhóm hàng để nhiều loại ảnh hiển thị ngay trong màn hình đầu. Không đổi thứ tự dữ liệu vận hành được tải từ SQL Server.
4. Sửa thông tin nút tải ảnh CC: có 4 mã SKU nguồn cũ, không phải 128 ảnh nguồn mới.
5. Bổ sung kiểm tra tính căn cứ của trợ lý AI: nếu chỉ có số doanh thu mà không có số liệu SKU/tồn kho, không tạo khuyến nghị nhập hàng tưởng tượng.
6. Tăng version `pom.xml` lên `5.3.1-premium-artwork`; launcher `00_CHAY_TECHSTORE_PREMIUM.bat` build đúng artifact này và xác nhận JAR có class `ProductArt.class`, tránh chạy nhầm JAR cũ.
7. Thêm tự kiểm thử ảnh minh họa và cập nhật `05_KIEM_THU_NGOAI_TUYEN.bat` để chạy đầy đủ các suite ngoại tuyến hiện có trên Windows.

## Dữ liệu ảnh đã có / chưa có

- **128 SKU** tên và mã từ file CSV/Excel đi kèm: toàn bộ là dữ liệu tham khảo **DEMO**, không có giá, tồn kho, doanh thu được xác minh.
- **13 thiết kế minh họa ngành hàng** vẽ từ source Java, không có vấn đề đường link ảnh hết hạn.
- **0 ảnh sản phẩm đúng từng model/variant đã được duyệt và đóng gói**, vì source ban đầu không cung cấp file ảnh xác thực và hồ sơ quyền sử dụng.
- **0/128 SKU** được chứng minh đã có tối thiểu 2 ảnh thật đúng model. Không tự ý dùng ảnh minh họa danh mục để đạt chỉ tiêu này.
- Bốn URL Wikimedia Commons trong `ProductImages.sources()` ánh xạ tới các mã SKU legacy `MOU001`, `MOU005`, `MOU006`, `MOU008`; **không** tự động gắn cho các mã mới `TSMOU001`–`TSMOU...`.

## Đã kiểm thử

- Java 21 biên dịch toàn bộ source main thành công bằng `javac` trong container Linux.
- Chạy 18 suite kiểm thử offline (gồm ảnh, đọc Excel, quy tắc giao dịch, trợ lý AI) — xem `docs/evidence/v54/OFFLINE_TEST_RESULTS.txt`.
- Chụp giao diện Java Swing ngoại tuyến 1440×870: `docs/evidence/v54/CATALOG_128_WITH_ILLUSTRATIONS.png`.
- Bộ hình minh họa 13 ngành hàng: `docs/evidence/v54/CATEGORY_ARTWORK_PREVIEW.png`.

**CHƯA KIỂM CHỨNG:** Maven package/shaded jar trong môi trường này (không có lệnh `mvn`); UI FlatLaf trên Windows của bạn; kết nối SQL Server JDBC; ghi SQL và dữ liệu bền vững sau restart; CRUD, bán hàng, nhập kho và SQL migration trên database thật; 2–3 ảnh chính hãng đúng SKU/giấy phép.

## Chạy trên máy Windows

Giải nén thư mục chứa `pom.xml`, mở `00_CHAY_TECHSTORE_PREMIUM.bat` để build và chạy từ source. Launcher **không tự tạo, reset hay nhập SQL**. Nếu SQL không sẵn sàng, xem danh mục tham khảo ngoại tuyến, không coi là nhập SQL thành công.

Với dữ liệu 128 dòng, vào Quản lý sản phẩm → Nạp 128 SKU DEMO; chỉ có dữ liệu thật trong SQL khi bạn xác nhận và kết nối thành công.

Có thể chạy `05_KIEM_THU_NGOAI_TUYEN.bat` để kiểm tra logic. Trước khi chạy script migration SQL cần sao lưu bằng SSMS.

## Nghiệm thu bắt buộc còn lại

- P0: import Excel → xác nhận SQL rows → đóng/mở vẫn tồn tại → xử lý trùng SKU và ảnh.
- P1: kiểm tra responsive, bo góc, icon trên Win11 1366×768/1920×1080; kiểm tra UI thực có FlatLaf.
- P2: chạy các luồng CRUD, khách hàng, đơn hàng, tồn kho và báo cáo với database thật.
- P3: `mvn clean package`, JAR mới, launcher Windows, quy trình khởi động lại, chụp ảnh nghiệm thu.
- Ảnh thực: thu thập tối thiểu 2–3 ảnh đúng từng SKU, xác minh model/biến thể/quyền sử dụng và nhập thông qua cơ chế kiểm duyệt ảnh.

Không được tuyên bố đã hoàn tất P0–P3 chỉ dựa vào test ngoại tuyến hoặc hình giao diện minh họa.

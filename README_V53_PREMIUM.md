# TECHSTORE MANAGER V5.3 — PREMIUM DESKTOP EDITION

**Bản nâng cấp trực tiếp từ ZIP V5.2 người dùng gửi ngày 25/11/2026.** Giao diện Java 21 Swing/FlatLaf, SQL Server, Maven; không chuyển dự án sang công nghệ khác. Không có dữ liệu người dùng/ảnh chính hãng bị xóa hoặc ghi đè bởi bản nâng cấp.

## Chạy trên Windows (1 file)

Giải nén ZIP, mở thư mục `TECHSTORE_MANAGER_V53_PREMIUM_REBUILT`, sau đó nhấp đúp **`00_CHAY_TECHSTORE_PREMIUM.bat`**.

Launcher sẽ kiểm tra Java 21/Maven, copy source mới nhất khỏi OneDrive khi cần, giữ nguyên `config.properties`, build **JAR V5.3** từ source hiện tại (không chạy JAR V5.2 cũ), kiểm tra SQL theo chế độ chỉ đọc, và mở ứng dụng. Cần Java 21, Maven 3.9+, SQL Server và driver JDBC lấy tự động bởi Maven khi có mạng lần đầu. Nếu dùng Windows Auth, đặt file Microsoft `mssql-jdbc_auth-12.8.1.x64.dll` chính thức trong `native/`, hoặc giữ file hợp lệ trong đường dẫn dự án V4.1.5/V5.2 cũ cho launcher sao chép. **Không đi kèm DLL chưa xác minh.**

Launcher **không tự tạo/reset/nhập SQL**. Nếu SQL chưa kết nối, UI mở màn hình lỗi, có nút `Xem 128 SKU ngoại tuyến` (CHỈ XEM, không ghi SQL). Nếu chưa có `config.properties`, launcher tạo bản sao từ `config.example.properties` (cấu hình mẫu localhost\SQLEXPRESS); cần chỉnh lại theo instance SQL của bạn.

## Khi SQL Server chưa có bảng hoặc dữ liệu

1. **Sao lưu database cũ trước khi thao tác** (khuyến nghị dùng SSMS); không chạy `DROP DATABASE` hoặc seed cũ lên database vận hành.
2. Trên database `TechStoreManagerDemo`, trong **SQL Server Management Studio (SSMS)**, chạy `database/13-V53-SCHEMA-ONLY-NO-SALES.sql` khi cần cài/hoàn thiện bảng cơ bản. File này **không tạo đơn hàng, khách hàng hay sản phẩm giả**.
3. Nếu cơ sở dữ liệu chưa có nhật ký kho / trigger V4.1, chạy tiếp migration gốc `database/09-v41-inventory-ledger.sql` với ứng dụng đã đóng và database đã sao lưu. Migration này tạo bảng nhật ký, ảnh chụp số dư đầu kỳ và trigger theo dõi; không dùng khi chưa đọc cảnh báo trong file.
4. Chạy lại `00_CHAY_TECHSTORE_PREMIUM.bat`; kiểm tra trạng thái CSDL dưới cùng của cửa sổ.
5. Trong **Quản lý sản phẩm → Nạp 128 SKU DEMO**, xem cảnh báo → xác nhận để thực sự ghi vào SQL Server. Bấm làm mới để xem danh sách.

## Vì sao bản cũ có file mà giao diện vẫn trống?

- Trong ZIP V5.2 đã có **100 dòng CSV DEMO + 28 dòng CSV có nguồn** và một Excel mẫu **trống**; chúng không tự động được ghi SQL.
- Query `SQL_PRODUCTS` bản cũ dùng `WHERE p.IsDemo=0`, tức là lọc hết SKU `LoaiDuLieu=DEMO`. Kể cả import thành công, SKU DEMO cũng không hiển thị ở trang quản lý sản phẩm. V5.3 đọc cả hai, hiện rõ nhãn `DEMO / THỰC TẾ`.
- Bản V5.2 bắt buộc có config V4.1.5 + DLL auth ở thư mục cũ, khiến launcher có thể dừng trước giao diện. V5.3 tự dùng config hiện có / cấu hình mẫu an toàn và không giấu trạng thái mất kết nối.

## Dữ liệu đã làm rõ trong bản này

- **128 SKU có tên/nguồn**: 100 SKU tham khảo trong `catalog/100_SAN_PHAM_CAN_KIEM_DUYET.csv` và 28 SKU trong `catalog/DANH_MUC_28_SP_NGUON_HANG.csv`. Đã đóng gói trong JAR thành `/catalog/SAN_PHAM_128_THAM_KHAO_DEMO.csv`.
- Excel **đã điền 128 dòng**: `catalog/TECHSTORE_128_SAN_PHAM_CO_DU_LIEU_THAM_KHAO.xlsx`. Chức năng **Tải mẫu Excel** nay ưu tiên mẫu này, vẫn có lựa chọn mẫu trống.
- Tất cả 128 dòng vẫn giữ **LoaiDuLieu=DEMO, DangKinhDoanh=0, GiaBan=0, TonDau=0**. Không có giá, kho, ảnh duyệt hay giao dịch tự bịa. Có thể kiểm tra lại nguồn model trong cột `TrangNguon`.
- Muốn đổi SKU sang THỰC TẾ, điền thông tin xác minh (giá, tồn thực, ảnh SKU đúng model và quyền sử dụng), nhập lại Excel với `LoaiDuLieu=THUC_TE`, chọn **Cho phép cập nhật mã đã có**. Chú ý: importer thiết kế bảo toàn tồn đầu của SKU cũ; thay đổi số lượng qua phiếu nhập kho / đối chiếu riêng.
- Không có ảnh thật đã được cấp phép trong ZIP nguồn. V5.3 dùng **illustration/icon vector theo danh mục**, không mượn ảnh sai model và không nhận chúng là ảnh sản phẩm thật.

## Màn hình sửa đổi

- Sidebar tối #0F172A, blue #2563EB; icon vector theo menu, nút hành động, mã trạng thái; card bo góc, bảng zebra rows, tabs có icon, grid sản phẩm có nhãn DEMO.
- Product Catalog: tìm kiếm + lọc **danh mục / thương hiệu / thực tế-DEMO / tình trạng ảnh**; xem chi tiết và album ảnh cục bộ; dễ nhận diện SKU tham khảo chưa có giá/ảnh.
- Dashboard: KPI từ SQL thật, thêm chỉ số SKU DEMO tách biệt, card hướng dẫn khi chưa có dữ liệu vận hành, nút nhập 128 SKU tham khảo.
- Mẫu thêm/sửa sản phẩm: biểu mẫu theo hàng, nhãn rõ, textbox có khoảng cách và scrollbar.
- Nhập Excel: xem trước, xác nhận, transaction SQL và báo cáo thêm / cập nhật / bỏ qua; không tự nhập khi khởi động.

## Giới hạn nghiệm thu

Các test Java 21 offline và preview GUI dưới Xvfb chạy được trong môi trường kiểm tra. **Chưa chạy Maven package và SQL Server JDBC trực tiếp trên Windows laptop** vì môi trường build hiện tại không có Maven/JDBC driver/SQL instance; các mục đó phải được xác minh bằng launcher trên máy Windows. Không tuyên bố toàn bộ P0–P3 đã hoàn tất.

**Kiểm chứng khi chạy trên máy bạn:** mở app -> kiểm tra SQL -> nạp 128 SKU -> đóng/mở lại -> số dòng vẫn giữ -> import file Excel chỉnh sửa một SKU -> xác nhận update -> kiểm tra bảng SQL -> thử CRUD/phiếu nhập/đơn bán bằng một SKU THỰC TẾ có số tồn/giá được xác minh -> kiểm tra stock and export.

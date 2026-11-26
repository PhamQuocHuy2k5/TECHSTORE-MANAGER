# TECHSTORE MANAGER V5.5.1 – THÊM NHANH, NHẬP EXCEL VÀ DEMO CẢ NĂM 2026

## Những điểm đã sửa trực tiếp trong source

- **Thêm sản phẩm:** giá nhập/giá bán/tồn/bảo hành mặc định bằng `0` nếu chưa xác minh; danh mục và thương hiệu chưa có được tự tạo **trong cùng giao dịch** khi lưu. Đã sửa giao diện form thêm sản phẩm thành **2 cột gọn gàng**, lựa chọn trạng thái bằng dropdown và **giữ nguyên dữ liệu nhập nếu sai để người dùng sửa lại**, đồng thời lưu SQL ở luồng nền; đã thêm chọn nguồn `DEMO / chưa xác minh` hoặc `VẬN HÀNH / đã kiểm kê`; mặc định DEMO để không đưa hàng chưa xác minh vào doanh thu thật. Khi chọn VẬN HÀNH yêu cầu giá nhập/giá bán > 0 và có xác nhận nếu chuyển từ DEMO.
- **Thêm nhanh bằng Excel/CSV:** nút tại trang **Quản lý sản phẩm**, **Danh mục**, **Thương hiệu**, **Nhà cung cấp**, **Khách hàng**, **Phiếu nhập kho**, **Đơn hàng**. Có nút tải mẫu Excel riêng cho từng loại. Luồng: chọn file → kiểm tra tiêu đề & dữ liệu từng dòng → xem trước → xác nhận → giao dịch SQL → báo thêm / đã tồn tại → làm mới. Không có ảnh bắt buộc.
- **Nhập phiếu kho an toàn:** mẫu có `MaPhieu` cố định để chống cộng tồn kho hai lần khi import lại. SKU phải là VẬN HÀNH. Mỗi lần nhập được lưu bằng một transaction; lỗi thì rollback toàn lượt.
- **Đơn hàng Excel:** mẫu `MAU_DON_HANG_DEMO.xlsx` CHỈ nhập đơn `IsSynthetic=1` để diễn tập; KHÔNG nhập đơn chính thức để tránh bỏ qua quy trình kiểm tra tồn/thu tiền. Đơn VẬN HÀNH vẫn tạo ở nút Thêm, sử dụng `SalesService.sell`.
- **Dữ liệu 2026:** nút `Tạo dữ liệu DEMO 12 tháng năm 2026` ở **Tổng quan**. Chỉ khi người dùng xác nhận, tạo tối đa **144 đơn DEMO** (12 đơn/tháng), độc lập với dữ liệu thật. Ghi `IsSynthetic=1`, dùng SKU DEMO `IsDemo=1`. Khóa mã đơn dạng M26... giúp gọi lại không nhân đôi. Nếu SQL chưa có SKU DEMO, cần nạp sản phẩm tham khảo trước. **Tháng 12/2026 là tương lai so với 25/11/2026 – chỉ mô phỏng, không được coi là kết quả bán hàng thật.**
- **Biểu đồ:** bổ sung trang **Biểu đồ kho & doanh thu** ngay trong sidebar: doanh thu 12 tháng, số lượng bán từng tháng, top SKU, cơ cấu SKU và tình trạng tồn kho (chỉ vận hành). Khi chưa có giao dịch, hiển thị trạng thái trống thay vì bịa số liệu.
- **Giao diện:** ẩn các mục kiểm thử kỹ thuật khỏi sidebar và gỡ dòng ghi chú kiểm toán dài ở thanh trạng thái; vẫn giữ phân biệt DEMO/VẬN HÀNH trong bộ lọc và số liệu.
- **Tốc độ:** `Db.withReadSession` dùng lại 1 kết nối SQL Server trong lúc tải 1 trang (thay vì mở kết nối cho từng KPI); UI vẫn tải bằng SwingWorker để không khóa giao diện. SQL index tùy chọn ở `database/15-V55-INDEXES-OPTIONAL.sql`.

## Cách dùng trên laptop Windows

1. Giải nén ZIP V5.5 sang thư mục riêng. Chạy **`00_CHAY_TECHSTORE_PREMIUM.bat`** từ trong thư mục chứa `pom.xml`.
2. Launcher đồng bộ source khi cần để tránh đường dẫn có dấu/OneDrive, build đúng JAR V5.5 rồi khởi động. Nếu SQL không kết nối, kiểm tra `config.properties` **trong thư mục local được launcher in ra**; không reset CSDL.
3. Vào `Danh mục` → `Tải mẫu Excel`, chỉnh sheet `DATA` → `Nhập Excel/CSV` → xem trước → xác nhận. Tương tự cho Thương hiệu, Nhà cung cấp, Khách hàng và Phiếu nhập. Nhớ: **đừng đặt giao dịch DEMO làm VẬN HÀNH**.
4. Vào `Tổng quan` → bấm `Tạo dữ liệu DEMO 12 tháng năm 2026` → xác nhận → chọn nguồn `DEMO / GIAO DỊCH MÔ PHỎNG` → `Áp dụng`.
5. Mở `Báo cáo kinh doanh`, `Kho thông minh PRO`, `AI Kinh doanh` và đổi nguồn sang DEMO nếu muốn xem kết quả mô phỏng, không trộn hai nguồn.
6. Truy vấn read-only `database/16-V55-VERIFY-READONLY.sql` để kiểm tra riêng 12 tháng và nguồn dữ liệu.

## Các file mẫu trong ZIP

- `templates/imports/MAU_DANH_MUC.xlsx` – 12 tên nhóm minh họa.
- `templates/imports/MAU_THUONG_HIEU.xlsx` – 12 thương hiệu minh họa.
- `templates/imports/MAU_NHA_CUNG_CAP.xlsx` – biểu mẫu chưa có thông tin cá nhân giả.
- `templates/imports/MAU_KHACH_HANG.xlsx` – biểu mẫu trống để người dùng điền dữ liệu thực hợp lệ.
- `templates/imports/MAU_PHIEU_NHAP.xlsx` – mẫu có mã phiếu ngăn nhập trùng.
- `templates/imports/MAU_DON_HANG_DEMO.xlsx` – chỉ mô phỏng (cờ IsSynthetic=1).
- `templates/SAN_PHAM.xlsx` / `src/main/resources/templates/SAN_PHAM_128_CO_DU_LIEU.xlsx` – dữ liệu sản phẩm tham khảo đã có từ V5.4.
- `templates/TECHSTORE_BAO_CAO_MINH_HOA_2026_DEMO.xlsx` – báo cáo minh họa 12 tháng tạo độc lập; **không phải kết quả SQL**.

## Kiểm thử và giới hạn

- Đã biên dịch tất cả source bằng **javac 21** trong môi trường Linux; kiểm thử ngoại tuyến: template parser, loại hình dữ liệu, số dòng, ngày 2026, số lượng, mã, vẽ biểu đồ và hiển thị form. Xem `docs/V55_KIEM_THU.txt`.
- **CHƯA KIỂM CHỨNG:** build Maven toàn bộ có phụ thuộc trên Windows, chạy `SqlConnectionProbe` trong môi trường SQL Server của bạn, giao dịch import/seed trong DB thực tế, UI Excel mới trên desktop của bạn.
- Ảnh sản phẩm không bắt buộc; danh mục kho tập trung dữ liệu văn bản. Mọi giá và nguồn DEMO chỉ dùng để thuyết trình, không phải giá bán đã xác nhận.
- Trước mọi nhập liệu liên quan đến tồn thực, **backup SQL Server**. Đối với giao dịch đầu vào mới, kiểm tra khóa ngoại, tồn kho và đối chiếu sau nhập.


## Lưu ý quan trọng về hình ảnh minh chứng

- `docs/evidence/v55/BIEU_DO_2026_DEMO_OFFLINE.png`: giao diện **biểu đồ offline** được render bằng Java2D/Xvfb với số mẫu tạo trong test, **không phải SQL Server thực tế**.
- `docs/evidence/v55/FORM_THEM_SAN_PHAM_OFFLINE.png`: giao diện form thêm với dữ liệu chưa nhập, chụp trước khi ghi SQL Server.
- Hệ thống chỉ tính doanh thu thực từ nguồn `Vận hành`, hoàn toàn tách với `DEMO`.

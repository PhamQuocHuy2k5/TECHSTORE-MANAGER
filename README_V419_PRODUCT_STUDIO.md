# TECHSTORE MANAGER V4.1.9 — PRODUCT STUDIO + SAFE START

## Bàn giao có mã nguồn đã sửa
- **Product Studio:** màn hình duyệt sản phẩm 4 cột, tìm theo SKU/tên/hãng/danh mục, bộ lọc tất cả/có ảnh/thiếu ảnh/có hồ sơ Commons.
- **Chi tiết sản phẩm:** cửa sổ riêng hiển thị album ảnh tương ứng SKU, giá, số tồn, bảo hành, nhãn nguồn ảnh và cảnh báo kiểm duyệt.
- **Chạy an toàn với SQL đang hoạt động:** `RUN_EXISTING_SQL_SAFE.bat` không gọi script khởi tạo CSDL, không ghi đè config.properties; chỉ build → JDBC probe → mở phần mềm.
- **Giữ nguyên dữ liệu:** không đi kèm `config.properties`, không có SQL migration tự động, không reset DB.
- Giữ các chức năng Dashboard, CRUD, báo cáo, nhập Excel + ảnh, AI và đối chiếu tồn từ phiên bản trước.

## Cài đặt trên máy đang chạy ổn định V4.1.5
1. **SAO LƯU** thư mục `C:\Users\Admin\TECHSTORE_MANAGER_V415` và SQL database `TechStoreManagerDemo` qua SSMS.
2. Giải nén phiên bản này vào `C:\Users\Admin\TECHSTORE_MANAGER_V419` (đường dẫn KHÔNG DẤU), không chép đè V4.1.5 đang chạy.
3. Sao chép từ V4.1.5 sang thư mục mới **hai mục cục bộ**: `config.properties` và toàn bộ thư mục `native/`; giữ địa chỉ TCP và cổng đã chạy được. Không chia sẻ các file cấu hình chứa thông tin nhạy cảm.
4. Nhấp đúp `RUN_EXISTING_SQL_SAFE.bat`; khi Maven/JDBC đạt chương trình sẽ mở. **Không chạy `00_BAT_DAU.bat`**, tránh tự động dò và ghi lại cấu hình SQL đang hoạt động.
5. Trong **Quản lý sản phẩm → Bộ sưu tập ảnh**: tìm theo mã, lọc theo trạng thái và chọn `Xem chi tiết / album`.

## Hình ảnh thật — trung thực trạng thái
- Tính năng xem ảnh chỉ hoạt động khi thư mục `assets/products/` có `SKU.jpg`, `SKU_2.jpg` v.v. đúng mã.
- Tệp nguồn chưa tự động xuất hiện chỉ vì có URL hãng. Bộ này **không chứa hàng trăm ảnh thật**; không gán ảnh AI hoặc ảnh model khác để lấp chỗ trống.
- Có nguồn ứng viên 4 mẫu CC BY-SA (xem `README_ANH_THAT_V417.md`) nhưng vẫn cần đối chiếu model và giấy phép, attribution.
- 128 SKU danh sách ứng viên chưa có nghĩa 128 sản phẩm đã nhập SQL và kiểm chứng.

## Dữ liệu mô phỏng
Các đơn hàng trong `TechStoreManagerDemo` đã có `IsSynthetic=1` từ dữ liệu mẫu. Không xóa nhãn mô phỏng khi số liệu chưa phải giao dịch thật. Chế độ vận hành thật phải có luồng nhập dữ liệu được xác thực trước khi dùng số liệu để công bố.

## Kiểm thử (Linux container, Java 21)
- Biên dịch javac tất cả nguồn: PASS.
- `scripts/TEST_V41.sh`: PASS 24/24.
- `scripts/TEST_IMPORT_V31.sh`: PASS 14/14.
- `scripts/TEST_WEB_CATALOG_V415.sh`: PASS 6 Python tests và Java CSV/XLSX contract.
- Chưa thử giao diện Product Studio có kết nối SQL trên Windows laptop của bạn.
- Chưa nghiệm thu hàng trăm ảnh thật/model; không tuyên bố hoàn tất toàn dự án.

## Hướng nâng cấp sau khi kiểm thử
Nghiệm thu 100% CRUD, import ZIP, sản phẩm đúng hình, chứng từ nhập/bán, AI blind tests, tài khoản/phân quyền và chụp ảnh màn hình thật dùng trong báo cáo. Các phần này chưa được xác nhận hoàn tất.

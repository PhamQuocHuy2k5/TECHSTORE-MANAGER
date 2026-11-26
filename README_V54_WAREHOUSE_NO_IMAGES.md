# TECHSTORE MANAGER V5.4 — QUẢN LÝ KHO KHÔNG CẦN ẢNH

## Quyết định giao diện

Theo yêu cầu của người dùng, ưu tiên màn hình danh sách sản phẩm dạng BẢNG VĂN BẢN thay vì catalog ảnh. Bảng hiển thị SKU, tên, danh mục, tồn theo sổ, trạng thái kho, giá, thương hiệu, nhà cung cấp, bảo hành và nhãn dữ liệu DEMO/VẬN HÀNH. Có ô tìm kiếm, lọc nguồn dữ liệu và lọc tồn kho; không có cột ảnh, không hiển thị cảnh báo thiếu ảnh trong trang quản lý kho. Quản lý tồn kho không yêu cầu ảnh thật.

Trung tâm nghiệm thu tập trung vào giá, tồn đầu, nguồn sản phẩm; không sử dụng ảnh như điều kiện để đánh giá sản phẩm vận hành. Màn hình tạo đơn hàng không chiếm diện tích bằng ảnh.

## Dữ liệu

- SQL Server vẫn là nguồn nghiệp vụ thực tế. Không xóa hay thay đổi dữ liệu khi nâng cấp. Các cột HinhAnhURL cũ được giữ nguyên trong SQL nhằm tương thích và bảo toàn dữ liệu.
- 128 tên SKU DEMO nằm trong catalog CSV đi kèm; chỉ là mẫu tham khảo chưa có giá và tồn kho xác thực. Có thể xem danh sách tên ngoại tuyến ngay khi SQL chưa kết nối.
- Để nhập Excel: Vào Quản lý sản phẩm -> Nhập Excel; ảnh không bắt buộc. Tệp mẫu cũ có thể vẫn có cột HinhAnhURL tùy chọn; để trống. Mẫu `src/main/resources/templates/SAN_PHAM_128_KHONG_CAN_ANH.csv` chứa 128 SKU và KHÔNG có bất kỳ cột ảnh nào, có thể import trực tiếp. Không bắt buộc tải hình ảnh.
- Các mục nhập ảnh cũ ở source được giữ lại để tương thích nhưng không đưa lên menu giao diện kho. Không tự tải ảnh trên mạng.

## Chạy trên Windows

Giải nén thư mục dự án, nhấp đúp `00_CHAY_TECHSTORE_PREMIUM.bat` (yêu cầu Java 21 và Maven có trong PATH). Launcher build lại JAR V5.4 từ source mỗi lần để tránh chạy nhầm phiên bản cũ. Kết nối SQL Server trên máy cần cấu hình riêng trong `config.properties`.

## Kiểm thử và giới hạn

- Biên dịch `javac` và offline unit tests có thể xác minh tại môi trường hiện tại; xem `docs/evidence/v54/` và báo cáo kiểm thử kèm gói.
- SQL Server trên laptop người dùng, kết nối Windows Auth, giao dịch nhập/xuất, CRUD thực tế phải xác minh khi chạy trên máy người dùng. Không được khẳng định PASS nếu chưa kiểm tra.
- Ảnh preview được chụp từ GUI chạy ngoại tuyến; không phải ảnh UI đã kết nối SQL Server.

# TECHSTORE V2 - KẾ HOẠCH KIỂM THỬ 22 CA

**Kết quả tổng hợp hiện tại:** 19/19 kiểm tra offline PASS, kiểm tra dữ liệu seed PASS, GUI lỗi kết nối khởi động được trên Linux ảo. 22 ca tích hợp sau **CHƯA THỰC HIỆN**, cần máy Windows/SQL Server.

| TC | Kịch bản cần chạy trên SQL Server và NetBeans Windows | Trạng thái |
|---|---|---|
| TC01 | Kết nối SQL thành công, hiển thị dữ liệu | BLOCKED |
| TC02 | Mất kết nối SQL hiển thị thông báo; không giả lập kết quả | BLOCKED (GUI báo lỗi Linux đã quan sát, chưa test Windows) |
| TC03 | Thêm sản phẩm hợp lệ; so sánh với `SELECT` SQL | BLOCKED |
| TC04 | Thêm trùng mã sản phẩm phải từ chối | BLOCKED |
| TC05 | Giá âm bị từ chối, DB không thay đổi | BLOCKED |
| TC06 | Số lượng âm bị từ chối | BLOCKED |
| TC07 | Sửa sản phẩm đúng khóa chính | BLOCKED |
| TC08 | Xóa sản phẩm chưa bán, xác nhận | BLOCKED |
| TC09 | Xóa sản phẩm có đơn bị chặn bởi FK | BLOCKED |
| TC10 | Tìm mã/tên sản phẩm | BLOCKED |
| TC11 | Lọc danh mục, tìm kiếm không phân biệt hoa thường | BLOCKED |
| TC12 | Đóng mở app, dữ liệu không mất | BLOCKED |
| TC13 | Thêm/sửa/xóa khách hàng | BLOCKED |
| TC14 | Foreign key của danh mục/brand/NCC | BLOCKED |
| TC15 | Dashboard đối chiếu `docs/SQL_VERIFY.sql` | BLOCKED |
| TC16 | Tạo đơn vượt tồn bị chặn | BLOCKED |
| TC17 | Lỗi khi tạo đơn rollback không ghi một nửa | BLOCKED |
| TC18 | Có ảnh được cấp phép hiển thị local; không có thì fallback | BLOCKED |
| TC19 | Xuất CSV mở Excel có Unicode và không chạy công thức độc hại | BLOCKED |
| TC20 | Font tiếng Việt; resize 1366×768, scroll, keyboard | BLOCKED |
| TC21 | Đóng/mở ứng dụng và kiểm tra dữ liệu đã sửa | BLOCKED |
| TC22 | Hai thao tác tạo đơn cùng lúc không làm tồn kho âm | BLOCKED |

**Bằng chứng nghiệm thu yêu cầu:** phiên bản Java/Maven/SQL Server, ảnh GUI, ảnh SSMS trước/sau CRUD, log build/test, CSV mẫu, DB backup, ảnh từ hãng có giấy phép cho phép sử dụng. Khi hết thời gian, không tự biến BLOCKED thành PASS.

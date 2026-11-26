# TECHSTORE MANAGER V5.2 — Premium Visual Edition (Windows review build)

## Đã thay đổi thật trong mã nguồn

- **Thiết kế Swing khác hẳn V5.1:** thêm lớp `PremiumUI` gồm thanh điều hướng xanh đen, biểu tượng vector riêng theo chức năng, nút bo góc có hover, hero gradient và thẻ KPI bo góc có đổ bóng nhẹ. Đồng bộ các trang qua `page()`, `card()`, `grid()`, `btn()`.
- **Catalog xuất hiện ngay trong Quản lý sản phẩm:** mặc định mở lưới thẻ ba cột với hình theo SKU, nhãn nguồn, giá và trạng thái kiểm duyệt ảnh. Bảng CRUD cũ vẫn nằm ở tab thứ hai, không bị xóa.
- **Không để trang trắng khi SQL chưa có sản phẩm vận hành:** danh sách **40 hồ sơ sản phẩm tham khảo** được đọc từ `tools/real_photo_pipeline/PRODUCT_SOURCES.csv`. Chúng được ghi rõ là tham khảo và không biến thành giao dịch, giá hoặc tồn kho ảo.
- **Ảnh thật:** hỗ trợ xem ảnh JPEG/PNG đúng SKU từ `assets/products`, nhập Excel + ảnh và công cụ tải tối đa bốn ảnh ứng viên Wikimedia Commons. Chưa có thư viện ảnh thật số lượng lớn trong bản ZIP; ảnh chỉ được đánh dấu “đã duyệt” khi có hồ sơ xác minh và hash phù hợp.
- **Launcher khác V5.1:** `00_CHAY_PREMIUM_V52.bat` đồng bộ mã vào thư mục mới, `mvn clean package` ra đúng JAR V5.2 rồi kiểm tra `PremiumUI.class` để ngăn chạy nhầm JAR cũ. Cấu hình SQL Server đã hoạt động trong V4.1.5 được giữ nguyên; không khởi tạo/reset SQL.

## Nghiệm thu đã thực hiện trong môi trường ngoại tuyến

- `javac --release 21` đối với mã Java chính: **PASS**.
- Render Swing bằng Xvfb: **PASS** — ảnh trong `docs/previews/` là ảnh chụp từ code Java sau chỉnh sửa, **không phải dữ liệu kinh doanh thực tế**.
- `scripts/TEST_V51.sh`: **20/20 PASS**; `scripts/TEST_V41.sh`: **24/24 PASS**; `scripts/TEST_IMPORT_V31.sh`: **14/14 PASS**; `tools/V5_OFFLINE_AUDIT.py`: **16/16 PASS**.
- **Chưa nghiệm thu** `mvn package` với dependency/SQL Server trên Windows của người dùng, chưa xác minh 100 SKU/250 ảnh, chưa kiểm thử hết luồng đầu cuối.

## Chạy trên máy người dùng

Giải nén riêng (không đè V4.1.5). Chạy `00_CHAY_PREMIUM_V52.bat` trong thư mục gốc. Script phải in `[6/6] OPENING PREMIUM UI V5.2`. Nếu không mở, gửi dòng `[STOP]` hoặc `[ERROR]`. Không chạy `START_TECHSTORE.bat`, `INITIALIZE_DEMO_DB.ps1` hoặc bất kỳ script reset database nào.

## Giới hạn dữ liệu

Màn hình vận hành tiếp tục lọc `IsDemo=0` và `IsSynthetic=0` theo logic V5.1. Việc có cờ này **không tự chứng minh giá, tồn kho hoặc tên khách là dữ liệu thực đã kiểm kê**. Ảnh cục bộ nếu thiếu hồ sơ nguồn sẽ vẫn hiện nhãn “Cần kiểm duyệt”. Không được đổi chữ cho dữ liệu mô phỏng để trông như thật.

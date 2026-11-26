# DATABASE_V4 — Kiểm kê và quy tắc toàn vẹn

Các bảng được tạo qua các script trong `database/` (gốc bản V3.6): `DemoProducts`, `DemoCustomers`, `DemoOrders`, `DemoOrderDetails`, `DemoCategories`, `DemoBrands`, `DemoSuppliers`, `DemoStockReceipts`, `DemoCustomerSegments`, `DemoMarketSurveys`.

- `DemoProducts.MaSP` là PK, giá và tồn đầu không âm.
- `DemoOrders.MaDon` PK, `MaKH` liên kết khách; `DemoOrderDetails` liên kết `DemoOrders`/`DemoProducts`, số lượng >0.
- `DemoOrderDetails.GiaVon` ghi tại thời điểm giao dịch; được dùng đối chiếu lãi gộp.
- `DemoCustomerSegments` phải có `Consent=1` khi đưa vào phân tích nhóm tuổi; không tự suy diễn tuổi.
- `DemoMarketSurveys` chỉ cho khảo sát tự nguyện; kết quả không đại diện thị trường tổng thể.

## V4 cung cấp
- `database/08-v40-diagnostics-READ_ONLY.sql` để truy vấn cấu trúc, số dòng, doanh thu/giá vốn theo IsSynthetic, orphan, tồn âm.
- `ml/SQL_EXPORT_DAILY_V4.sql` để export ngày×SKU×số bán, KHÔNG lấy tên/email khách hàng.
- **Không có migration thay đổi schema V4**, vì chưa kiểm thử trên database thật.

## Nghiệm thu cần thực hiện trên SQL Server Windows
1. Sao lưu CSDL, xác minh restore sang bản sao thử nghiệm.
2. Kiểm tra tất cả script 01–07 đã chạy trước V4.
3. Chạy read-only diagnostics; lưu SSMS output có ngày giờ.
4. Kiểm thử transaction 2 người cùng bán một SKU; không âm kho / không trừ hai lần.
5. Kiểm tra hàng lỗi, bảng FK, thống kê theo kỳ; rà soát mỗi câu query trong bản live.
6. Chạy thử thao tác import Excel+ảnh; xác nhận nếu ảnh lỗi SQL không bị sửa (preflight).

Không công bố test PASS nếu chưa có log SQL từ máy người dùng.

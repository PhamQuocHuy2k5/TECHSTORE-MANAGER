# KỊCH BẢN NGHIỆM THU — TECHSTORE MANAGER

Các bước cần thực hiện trên laptop có SQL Server và NetBeans. **Chưa có bằng chứng PASS trên máy thật.**

| Mã | Bước kiểm thử | Kết quả mong đợi |
|---|---|---|
| TC01 | Chạy 3 SQL scripts theo thứ tự | Tạo các bảng DEMO không lỗi |
| TC02 | NetBeans mở Maven project, Clean and Build | Build PASS khi đã tải đủ dependencies |
| TC03 | Chạy ứng dụng và kiểm tra Dashboard | Hiện 12 sản phẩm, 30 khách DEMO, 100 đơn DEMO trước khi chỉnh sửa |
| TC04 | Thêm danh mục/nhãn hiệu mới | Mục mới xuất hiện trong bảng |
| TC05 | Thêm sản phẩm với danh mục/brand hợp lệ | Sản phẩm tồn tại trong SQL Server, vẫn còn sau khởi động lại |
| TC06 | Sửa tên/giá sản phẩm | Giá mới hiển thị sau khi tải lại |
| TC07 | Xóa sản phẩm chưa có trong đơn | Xóa thành công sau xác nhận |
| TC08 | Xóa sản phẩm đang có trong đơn | Bị chặn, lịch sử không mất |
| TC09 | Thêm/sửa/xóa nhà cung cấp | Dữ liệu được cập nhật trong SQL Server |
| TC10 | Tạo khách mới và tạo đơn với số lượng hợp lệ | Đơn tồn tại, doanh thu tăng và tồn giảm đúng số lượng |
| TC11 | Tạo đơn vượt tồn kho | Từ chối, không sinh đơn mới |
| TC12 | Tạo đơn với số lượng âm | Bị chặn |
| TC13 | Mất kết nối SQL Server | App hiển thị lỗi, không báo thống kê giả |
| TC14 | Xuất CSV sản phẩm, mở bằng Excel | Có header và dữ liệu Unicode tiếng Việt |
| TC15 | Chọn 1 sản phẩm có URL ảnh và nhấn Xem ảnh | Mở liên kết HTTPS trên trình duyệt mặc định |

SQL đối chiếu:
```sql
USE TechStoreManagerDemo;
SELECT COUNT(*) AS SoSanPham FROM dbo.DemoProducts;
SELECT COUNT(*) AS SoKhach FROM dbo.DemoCustomers;
SELECT COUNT(*) AS SoDon FROM dbo.DemoOrders;
SELECT SUM(CAST(d.SoLuong AS bigint)*d.DonGia) AS DoanhThu,
       SUM(CAST(d.SoLuong AS bigint)*(d.DonGia-d.GiaVon)) AS LaiGop
FROM dbo.DemoOrderDetails d
JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH';
SELECT p.MaSP,p.TonDau,COALESCE(SUM(CASE WHEN o.TrangThai=N'HOAN_THANH' THEN d.SoLuong ELSE 0 END),0) AS DaBan,
 p.TonDau-COALESCE(SUM(CASE WHEN o.TrangThai=N'HOAN_THANH' THEN d.SoLuong ELSE 0 END),0) AS ConLai
FROM dbo.DemoProducts p LEFT JOIN dbo.DemoOrderDetails d ON d.MaSP=p.MaSP
LEFT JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon GROUP BY p.MaSP,p.TonDau ORDER BY p.MaSP;
```

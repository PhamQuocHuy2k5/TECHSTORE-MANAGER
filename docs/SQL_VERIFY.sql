-- SAFE READ-ONLY CHECKS: run in SSMS AFTER all five SQL scripts.
USE TechStoreManagerDemo;
GO
SELECT COUNT(*) AS SoSanPham FROM dbo.DemoProducts;
SELECT COUNT(*) AS SoKhach FROM dbo.DemoCustomers;
SELECT COUNT(*) AS SoDon FROM dbo.DemoOrders;
SELECT COUNT(*) AS SoChiTiet FROM dbo.DemoOrderDetails;
SELECT COALESCE(SUM(CAST(d.SoLuong AS bigint)*d.DonGia),0) AS DoanhThuDEMO,
       COALESCE(SUM(CAST(d.SoLuong AS bigint)*(d.DonGia-d.GiaVon)),0) AS LaiGopDEMO
FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
WHERE o.TrangThai=N'HOAN_THANH';
SELECT p.MaSP,p.TenSanPham,p.TonDau,
       p.TonDau-(SELECT COALESCE(SUM(d.SoLuong),0) FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE d.MaSP=p.MaSP AND o.TrangThai=N'HOAN_THANH') AS ConLai
FROM dbo.DemoProducts p ORDER BY p.MaSP;
-- Detect orphans before migration 04:
SELECT p.MaSP,p.DanhMuc FROM dbo.DemoProducts p LEFT JOIN dbo.DemoCategories c ON p.DanhMuc=c.Name WHERE c.Name IS NULL;
SELECT p.MaSP,p.ThuongHieu FROM dbo.DemoProducts p LEFT JOIN dbo.DemoBrands b ON p.ThuongHieu=b.Name WHERE b.Name IS NULL;
-- See FK names and their validation state:
SELECT name,is_disabled,is_not_trusted FROM sys.foreign_keys WHERE parent_object_id=OBJECT_ID(N'dbo.DemoProducts');
-- After migration 05:
SELECT TOP 10 MaSP,MaNCC,BaoHanhThang,DangKinhDoanh FROM dbo.DemoProducts ORDER BY MaSP;

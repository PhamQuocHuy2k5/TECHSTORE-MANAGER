/* Read only. Run in the configured TechStore DB, after START_TECHSTORE_DEMO.bat.
   All outputs are simulated. Do not treat them as actual business activity. */
SET NOCOUNT ON;
SELECT DB_NAME() AS DatabaseName;
SELECT COUNT(*) AS DemoSKU FROM dbo.DemoProducts WHERE IsDemo=1;
SELECT COUNT(*) AS DemoCustomers FROM dbo.DemoCustomers WHERE IsSynthetic=1 AND MaKH LIKE 'M26KH%';
SELECT MONTH(o.Ngay) AS Thang, COUNT(DISTINCT o.MaDon) AS SoDon, COUNT(*) AS DongHang,
 SUM(CAST(d.SoLuong AS bigint)) AS SoLuong,
 SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) AS DoanhThu_DEMO,
 SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) AS GiaVon_DEMO,
 SUM(CAST(d.SoLuong AS decimal(28,0))*(d.DonGia-d.GiaVon)) AS LaiGop_DEMO
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON o.MaDon=d.MaDon
WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%'
GROUP BY MONTH(o.Ngay) ORDER BY Thang;
IF OBJECT_ID('dbo.Demo2026StockIn','U') IS NOT NULL
BEGIN
 SELECT Loai,COUNT(*) AS SoChungTu,SUM(CAST(SoLuong AS bigint)) AS SoLuong FROM dbo.Demo2026StockIn GROUP BY Loai;
 ;WITH M AS (SELECT 1 m UNION ALL SELECT m+1 FROM M WHERE m<12), X AS (
 SELECT MaSP,MONTH(Ngay) m,CAST(SoLuong AS bigint) q FROM dbo.Demo2026StockIn
 UNION ALL
 SELECT d.MaSP,MONTH(o.Ngay),-CAST(d.SoLuong AS bigint)
 FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
 WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%'
 ) SELECT X.MaSP,M.m,SUM(X.q) AS TonAm FROM X JOIN M ON X.m<=M.m GROUP BY X.MaSP,M.m HAVING SUM(X.q)<0;
END;
IF OBJECT_ID('dbo.Demo2026Suppliers','U') IS NOT NULL SELECT COUNT(*) AS DemoSuppliers FROM dbo.Demo2026Suppliers;
-- Expected: 12 months; at least 12,000 completed generated orders, no negative balance rows.
-- Previous demo data may change aggregate totals. No writes here.

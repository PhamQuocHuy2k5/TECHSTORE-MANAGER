-- TECHSTORE MANAGER V5.1 -- READ ONLY production data audit.
-- USE THE CURRENT CONFIGURED DATABASE in SSMS; no USE/DROP/UPDATE/DELETE.
SET NOCOUNT ON;
SELECT DB_NAME() AS ConnectedDatabase, SYSTEM_USER AS SqlPrincipal, SYSDATETIME() AS CheckedAt;
SELECT 'Product records, active vs seeded' AS CheckName,
       COUNT(*) AS AllSKUs, SUM(CASE WHEN IsDemo=0 THEN 1 ELSE 0 END) AS OperationalFlag,
       SUM(CASE WHEN IsDemo=1 THEN 1 ELSE 0 END) AS HistoricFlag
FROM dbo.DemoProducts;
SELECT 'Orders, synthetic isolated' AS CheckName,
       COUNT(*) AS AllOrders,
       SUM(CASE WHEN IsSynthetic=0 THEN 1 ELSE 0 END) AS OperationalOrders,
       SUM(CASE WHEN IsSynthetic=1 THEN 1 ELSE 0 END) AS SyntheticOrders
FROM dbo.DemoOrders;
SELECT YEAR(o.Ngay) AS [Year], COUNT(DISTINCT o.MaDon) AS Orders,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),0) AS Revenue,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon),0) AS Cost
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
WHERE o.IsSynthetic=0 AND o.TrangThai=N'HOAN_THANH'
GROUP BY YEAR(o.Ngay) ORDER BY YEAR(o.Ngay);
-- Check stock only for operating-flag products. Legacy opening stock still requires real count.
SELECT p.MaSP,p.TenSanPham,p.TonDau AS RecordedOpening,
       COALESCE(s.Sold,0) AS OperationalSales,
       CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0) AS OperationalBookBalance
FROM dbo.DemoProducts p LEFT JOIN (
 SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) AS Sold
 FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON d.MaDon=o.MaDon
 WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 GROUP BY d.MaSP
) s ON s.MaSP=p.MaSP
WHERE p.IsDemo=0 ORDER BY p.MaSP;
-- This is NOT a physical inventory confirmation.

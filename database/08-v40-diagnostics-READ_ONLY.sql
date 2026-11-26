-- TECHSTORE V4 / NON-DESTRUCTIVE READ-ONLY DIAGNOSTICS
-- Run in SSMS on a COPY of your database for evidence. Does not migrate or change data.
-- No DROP/ALTER/INSERT/UPDATE/DELETE, no customer PII in output.
USE TechStoreManagerDemo;
GO
SELECT DB_NAME() AS [Database], @@VERSION AS SqlServerVersion;
GO
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_SCHEMA='dbo' AND TABLE_NAME LIKE 'Demo%' ORDER BY TABLE_NAME;
GO
IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NOT NULL
BEGIN
 SELECT COUNT(*) AS ProductCount,
        SUM(CASE WHEN GiaBan<0 OR GiaNhap<0 OR TonDau<0 THEN 1 ELSE 0 END) AS InvalidProductRows
 FROM dbo.DemoProducts;
END;
GO
IF OBJECT_ID(N'dbo.DemoOrders',N'U') IS NOT NULL AND OBJECT_ID(N'dbo.DemoOrderDetails',N'U') IS NOT NULL
BEGIN
 SELECT o.IsSynthetic, COUNT(DISTINCT o.MaDon) AS Orders, COUNT(*) AS DetailRows,
    COALESCE(SUM(CONVERT(decimal(28,0),d.SoLuong)*d.DonGia),0) AS Revenue,
    COALESCE(SUM(CONVERT(decimal(28,0),d.SoLuong)*d.GiaVon),0) AS HistoricCost
 FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
 WHERE o.TrangThai=N'HOAN_THANH'
 GROUP BY o.IsSynthetic;
 SELECT COUNT(*) AS OrphanOrderDetails
 FROM dbo.DemoOrderDetails d LEFT JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
 WHERE o.MaDon IS NULL;
END;
GO
IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NOT NULL AND OBJECT_ID(N'dbo.DemoOrderDetails',N'U') IS NOT NULL
BEGIN
 SELECT COUNT(*) AS OrphanProductDetails
 FROM dbo.DemoOrderDetails d LEFT JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP
 WHERE p.MaSP IS NULL;
 SELECT p.MaSP,CONVERT(bigint,p.TonDau)-COALESCE(s.Sold,0) AS RemainingStock
 FROM dbo.DemoProducts p
 LEFT JOIN (
  SELECT d.MaSP,SUM(CONVERT(bigint,d.SoLuong)) AS Sold
  FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
  WHERE o.TrangThai=N'HOAN_THANH' GROUP BY d.MaSP
 ) s ON s.MaSP=p.MaSP
 WHERE CONVERT(bigint,p.TonDau)-COALESCE(s.Sold,0)<0;
END;
GO
-- DO NOT paste secrets or database backup paths into shared reports.

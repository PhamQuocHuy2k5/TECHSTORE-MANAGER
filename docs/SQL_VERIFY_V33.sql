-- Read-only verification after migration 07, for SQL Server Management Studio.
USE TechStoreManagerDemo;
GO
SELECT COUNT(*) AS DemoCustomers FROM dbo.DemoCustomers WHERE IsSynthetic=1;
SELECT COUNT(*) AS RespondentsWithConsent FROM dbo.DemoCustomerSegments WHERE Consent=1 AND AgeGroup IS NOT NULL;
SELECT COUNT(*) AS SurveysWithConsent FROM dbo.DemoMarketSurveys WHERE Consent=1;
GO
-- Sales and cost for 90 days, DEMO only. Compare with AI Kinh doanh summary rows.
DECLARE @From date=DATEADD(day,-89,CONVERT(date,GETDATE())),@Until date=DATEADD(day,1,CONVERT(date,GETDATE()));
SELECT p.MaSP,p.DanhMuc,SUM(CAST(d.SoLuong AS bigint)) AS SoldUnits,
  SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) AS Revenue,
  SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) AS Cost
FROM dbo.DemoOrders o
JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP
WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=1 AND o.Ngay>=@From AND o.Ngay<@Until
GROUP BY p.MaSP,p.DanhMuc ORDER BY SoldUnits DESC;
GO
-- Only consented, aggregated cohorts. Suppress groups with fewer than 5 unique buyers.
DECLARE @From date=DATEADD(day,-89,CONVERT(date,GETDATE())),@Until date=DATEADD(day,1,CONVERT(date,GETDATE()));
SELECT s.AgeGroup,p.DanhMuc,COUNT(DISTINCT o.MaKH) AS Buyers,
 SUM(CAST(d.SoLuong AS bigint)) AS Units
FROM dbo.DemoOrders o
JOIN dbo.DemoOrderDetails d ON o.MaDon=d.MaDon
JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP
JOIN dbo.DemoCustomerSegments s ON s.MaKH=o.MaKH AND s.Consent=1
WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 AND o.Ngay>=@From AND o.Ngay<@Until
GROUP BY s.AgeGroup,p.DanhMuc
HAVING COUNT(DISTINCT o.MaKH)>=5;
GO

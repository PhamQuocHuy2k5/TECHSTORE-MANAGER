/* TechStore 5.6 read-only — run in correct database with SSMS */
SET NOCOUNT ON;
SELECT YEAR(Ngay) AS Nam, MONTH(Ngay) AS Thang,COUNT(*) AS SoDonMoPhong
FROM dbo.DemoOrders WHERE IsSynthetic=1 AND YEAR(Ngay)=2026
GROUP BY YEAR(Ngay),MONTH(Ngay) ORDER BY Thang;
SELECT COUNT(*) AS SoSKU_DEMO FROM dbo.DemoProducts WHERE IsDemo=1;
SELECT COUNT(*) AS SoDon_DEMO_2026 FROM dbo.DemoOrders WHERE IsSynthetic=1 AND YEAR(Ngay)=2026;
IF OBJECT_ID(N'dbo.Demo2026StockIn',N'U') IS NOT NULL
BEGIN
 SELECT COUNT(*) AS SoChungTuKho_GiaLap FROM dbo.Demo2026StockIn WHERE IsSynthetic=1;
 SELECT s.MaSP, SUM(s.SoLuong) AS NhapVaDauKy_DEMO
 FROM dbo.Demo2026StockIn s WHERE s.IsSynthetic=1 GROUP BY s.MaSP ORDER BY s.MaSP;
END;

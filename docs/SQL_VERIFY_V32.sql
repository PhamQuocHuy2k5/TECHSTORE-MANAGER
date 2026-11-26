-- V3.2 reporting verification. READ ONLY. Never resets user data.
USE TechStoreManagerDemo;
GO
DECLARE @FromDate date='2026-10-01', @ToDate date='2026-11-01', @Demo bit=1;
SELECT COUNT(DISTINCT o.MaDon) AS SoDon,
       COALESCE(SUM(CAST(d.SoLuong AS bigint)),0) AS TongSoLuong,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),0) AS DoanhThu,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon),0) AS GiaVon,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*(d.DonGia-d.GiaVon)),0) AS LaiGop
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=@Demo AND o.Ngay>=@FromDate AND o.Ngay<@ToDate;

-- Date series used by the five-grain report (Java groups into day/week/month/quarter/year).
SELECT o.Ngay, COUNT(DISTINCT o.MaDon) SoDon,
       SUM(CAST(d.SoLuong AS bigint)) SoLuong,
       SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) DoanhThu,
       SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) GiaVon
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=@Demo AND o.Ngay>=@FromDate AND o.Ngay<@ToDate
GROUP BY o.Ngay ORDER BY o.Ngay;

-- Demand days for the AI, 84 days prior to today, excluding today's unfinished day.
DECLARE @Today date=CAST(GETDATE() AS date);
SELECT d.MaSP,o.Ngay,SUM(d.SoLuong) AS SoLuongBan
FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=1
  AND o.Ngay>=DATEADD(DAY,-84,@Today) AND o.Ngay<@Today
GROUP BY d.MaSP,o.Ngay ORDER BY d.MaSP,o.Ngay;

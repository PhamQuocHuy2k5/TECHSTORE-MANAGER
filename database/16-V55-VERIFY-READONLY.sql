-- READ ONLY validation of sample 2026 and source separation.
-- No DELETE, UPDATE, INSERT, ALTER. Run after seeding in the application.
USE TechStoreManagerDemo;
GO
;WITH Months AS (
 SELECT 1 AS m UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8
 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12
)
SELECT m.m AS Thang2026,COUNT(DISTINCT o.MaDon) AS DonGiaLap,
       COALESCE(SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),0) AS DoanhThuGiaLapVND
FROM Months m
LEFT JOIN dbo.DemoOrders o ON YEAR(o.Ngay)=2026 AND MONTH(o.Ngay)=m.m
  AND o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH'
LEFT JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
GROUP BY m.m ORDER BY m.m;
GO
SELECT IsSynthetic,COUNT(*) AS SoDon FROM dbo.DemoOrders GROUP BY IsSynthetic;
SELECT IsDemo,COUNT(*) AS SoSKU FROM dbo.DemoProducts GROUP BY IsDemo;
SELECT TOP 10 o.MaDon,o.Ngay,o.IsSynthetic,d.MaSP,d.SoLuong,d.DonGia
 FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
 WHERE o.MaDon LIKE 'M26%' ORDER BY o.Ngay DESC,o.MaDon;
GO

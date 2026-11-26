-- Run READ-ONLY on a database you are authorized to access.
-- Save results with SSMS "Results to File" as UTF-8 CSV with these columns (no customer PII):
-- date,sku,units,source
-- IMPORTANT: IsSynthetic=0 is not proof of real-world provenance; keep REAL_UNVERIFIED.
SELECT CONVERT(char(10),o.Ngay,23) AS [date],d.MaSP AS sku,
       SUM(d.SoLuong) AS units,
       CASE WHEN o.IsSynthetic=1 THEN 'DEMO' ELSE 'REAL_UNVERIFIED' END AS [source]
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
WHERE o.TrangThai=N'HOAN_THANH'
GROUP BY o.Ngay,d.MaSP,o.IsSynthetic
ORDER BY o.Ngay,d.MaSP;
-- Never mix DEMO/REAL_UNVERIFIED in one input dataset.

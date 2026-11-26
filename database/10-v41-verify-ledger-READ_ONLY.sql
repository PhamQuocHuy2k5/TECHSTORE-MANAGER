/* V4.1 READ ONLY: reports reconciliation differences; NEVER changes business data. */
USE TechStoreManagerDemo;
GO
IF OBJECT_ID(N'dbo.DemoStockMovements',N'U') IS NULL
 THROW 51042,N'Chưa chạy migration 09-v41-inventory-ledger.sql',1;
GO
;WITH Sold AS (
 SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) AS Sold
 FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
 WHERE o.TrangThai=N'HOAN_THANH' GROUP BY d.MaSP
), Ledger AS (
 SELECT MaSP,SUM(QuantityDelta) AS Calculated FROM dbo.DemoStockMovements GROUP BY MaSP
)
SELECT p.MaSP,p.TenSanPham,
 CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0) AS TonHeThong,
 COALESCE(m.Calculated,0) AS TonTheoNhatKy,
 COALESCE(m.Calculated,0)-(CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0)) AS ChenhLech,
 CASE WHEN COALESCE(m.Calculated,0)=CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0) THEN N'KHỚP' ELSE N'LỆCH - CẦN KIỂM TRA' END AS TrangThai
FROM dbo.DemoProducts p LEFT JOIN Sold s ON s.MaSP=p.MaSP LEFT JOIN Ledger m ON m.MaSP=p.MaSP
ORDER BY ABS(COALESCE(m.Calculated,0)-(CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0))) DESC,p.MaSP;

SELECT TOP (200) MovementId,OccurredAt,MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic,DbPrincipal
FROM dbo.DemoStockMovements ORDER BY MovementId DESC;
GO

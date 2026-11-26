-- Read-only verification, AFTER migration 06, run on demo DB only.
USE TechStoreManagerDemo;
GO
DECLARE @Year int=2026;
SELECT COUNT(*) AS CompletedOrders FROM dbo.DemoOrders WHERE TrangThai=N'HOAN_THANH' AND YEAR(Ngay)=@Year;
SELECT MONTH(o.Ngay) AS Thang,SUM(CAST(d.SoLuong AS bigint)*d.DonGia) AS Revenue,SUM(CAST(d.SoLuong AS bigint)*d.GiaVon) AS Cost,SUM(CAST(d.SoLuong AS bigint)*(d.DonGia-d.GiaVon)) AS GrossProfit FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH' AND YEAR(o.Ngay)=@Year GROUP BY MONTH(o.Ngay) ORDER BY Thang;
SELECT p.MaSP,p.TonDau AS TongNguonHang,COALESCE(s.Sold,0) AS Sold,p.TonDau-COALESCE(s.Sold,0) AS Available,COALESCE(r.Received,0) AS ReceiptsSinceV3 FROM dbo.DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) Sold FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH' GROUP BY d.MaSP) s ON p.MaSP=s.MaSP LEFT JOIN (SELECT MaSP,SUM(CAST(SoLuong AS bigint)) Received FROM dbo.DemoStockReceipts GROUP BY MaSP) r ON r.MaSP=p.MaSP ORDER BY p.MaSP;
SELECT * FROM dbo.DemoStockReceipts ORDER BY Ngay DESC;
GO

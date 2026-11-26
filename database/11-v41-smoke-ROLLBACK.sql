/*
V4.1 INTEGRATION TEST - SQL SERVER ONLY.
- Run only AFTER 09. Requires demo data and backup.
- Test updates occur inside a transaction and are rolled back even if checks pass.
- This script NEVER commits. Run in SSMS when application is NOT writing.
*/
USE TechStoreManagerDemo;
GO
SET XACT_ABORT ON;
SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
BEGIN TRY
 BEGIN TRANSACTION;
 IF OBJECT_ID(N'dbo.DemoStockMovements',N'U') IS NULL THROW 51050,N'Chạy migration 09 trước.',1;
 DECLARE @sku varchar(20)=(SELECT TOP (1) MaSP FROM dbo.DemoProducts WITH(UPDLOCK,HOLDLOCK) WHERE TonDau<2147483640 ORDER BY MaSP);
 DECLARE @customer varchar(20)=(SELECT TOP (1) MaKH FROM dbo.DemoCustomers ORDER BY MaKH);
 IF @sku IS NULL OR @customer IS NULL THROW 51051,N'Thiếu sản phẩm hoặc khách để kiểm thử.',1;
 DECLARE @id varchar(20)='V41T'+LEFT(REPLACE(CONVERT(varchar(36),NEWID()),'-',''),16);
 DECLARE @stock bigint, @ledger bigint;
 SELECT @stock=CAST(p.TonDau AS bigint)-COALESCE((SELECT SUM(CAST(d.SoLuong AS bigint)) FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE d.MaSP=p.MaSP AND o.TrangThai=N'HOAN_THANH'),0)
 FROM dbo.DemoProducts p WHERE p.MaSP=@sku;
 SELECT @ledger=COALESCE(SUM(QuantityDelta),0) FROM dbo.DemoStockMovements WHERE MaSP=@sku;
 IF @stock<>@ledger THROW 51052,N'Tồn gốc đã lệch trước khi test; dừng.',1;
 UPDATE dbo.DemoProducts SET TonDau=TonDau+2 WHERE MaSP=@sku;
 INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai,IsSynthetic) VALUES (@id,@customer,CONVERT(date,GETDATE()),N'HOAN_THANH',1);
 INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon)
 SELECT @id,MaSP,1,GiaBan,GiaNhap FROM dbo.DemoProducts WHERE MaSP=@sku;
 IF @stock+1<>(SELECT COALESCE(SUM(QuantityDelta),0) FROM dbo.DemoStockMovements WHERE MaSP=@sku)
   THROW 51053,N'Trigger bán hàng hoặc nhập hàng không khớp.',1;
 UPDATE dbo.DemoOrders SET TrangThai=N'HUY' WHERE MaDon=@id;
 IF @stock+2<>(SELECT COALESCE(SUM(QuantityDelta),0) FROM dbo.DemoStockMovements WHERE MaSP=@sku)
   THROW 51054,N'Trigger hủy đơn không khớp.',1;
 UPDATE dbo.DemoOrders SET TrangThai=N'HOAN_THANH' WHERE MaDon=@id;
 IF @stock+1<>(SELECT COALESCE(SUM(QuantityDelta),0) FROM dbo.DemoStockMovements WHERE MaSP=@sku)
   THROW 51055,N'Trigger hoàn tất lại không khớp.',1;
 PRINT N'PASS V4.1: supply +2, sale -1, cancel +1, reactivate -1; all checks passed. ROLLBACK follows.';
 ROLLBACK TRANSACTION;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK TRANSACTION;
 THROW;
END CATCH;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
GO

-- Additive V3 migration. Existing TonDau is cumulative supply; receipts increment it.
USE TechStoreManagerDemo;
GO
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 IF OBJECT_ID(N'dbo.DemoStockReceipts',N'U') IS NULL
 CREATE TABLE dbo.DemoStockReceipts(MaPhieu varchar(20) PRIMARY KEY,MaSP varchar(20) NOT NULL REFERENCES dbo.DemoProducts(MaSP),Ngay datetime2 NOT NULL DEFAULT SYSDATETIME(),SoLuong int NOT NULL CHECK(SoLuong>0),GiaNhap decimal(18,0) NOT NULL CHECK(GiaNhap>=0),GhiChu nvarchar(500));
 IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE name=N'CK_DemoOrderDetails_Prices' AND parent_object_id=OBJECT_ID(N'dbo.DemoOrderDetails'))
 ALTER TABLE dbo.DemoOrderDetails WITH CHECK ADD CONSTRAINT CK_DemoOrderDetails_Prices CHECK(DonGia>=0 AND GiaVon>=0);
 COMMIT;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK;
 THROW;
END CATCH;
GO

-- V2 MIGRATION: safe & non-destructive. Run AFTER 01,02,03. Backup first.
USE TechStoreManagerDemo;
GO
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NULL OR OBJECT_ID(N'dbo.DemoCategories',N'U') IS NULL
    OR OBJECT_ID(N'dbo.DemoBrands',N'U') IS NULL
    BEGIN THROW 50101, N'Thieu bang. Chay script 01, 02, 03 truoc.', 1; END;
 IF EXISTS (SELECT 1 FROM dbo.DemoProducts p LEFT JOIN dbo.DemoCategories c ON c.Name=p.DanhMuc WHERE c.Name IS NULL)
    BEGIN THROW 50102, N'Phat hien danh muc khong hop le. Xu ly du lieu orphan truoc.', 1; END;
 IF EXISTS (SELECT 1 FROM dbo.DemoProducts p LEFT JOIN dbo.DemoBrands b ON b.Name=p.ThuongHieu WHERE b.Name IS NULL)
    BEGIN THROW 50103, N'Phat hien thuong hieu khong hop le. Xu ly du lieu orphan truoc.', 1; END;
 IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_DemoProducts_Categories' AND parent_object_id=OBJECT_ID(N'dbo.DemoProducts'))
   ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Categories FOREIGN KEY(DanhMuc) REFERENCES dbo.DemoCategories(Name);
 IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_DemoProducts_Brands' AND parent_object_id=OBJECT_ID(N'dbo.DemoProducts'))
   ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Brands FOREIGN KEY(ThuongHieu) REFERENCES dbo.DemoBrands(Name);
 IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'IX_DemoProducts_DanhMuc' AND object_id=OBJECT_ID(N'dbo.DemoProducts'))
   CREATE INDEX IX_DemoProducts_DanhMuc ON dbo.DemoProducts(DanhMuc);
 IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'IX_DemoProducts_ThuongHieu' AND object_id=OBJECT_ID(N'dbo.DemoProducts'))
   CREATE INDEX IX_DemoProducts_ThuongHieu ON dbo.DemoProducts(ThuongHieu);
 IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'IX_DemoOrders_NgayTrangThai' AND object_id=OBJECT_ID(N'dbo.DemoOrders'))
   CREATE INDEX IX_DemoOrders_NgayTrangThai ON dbo.DemoOrders(Ngay,TrangThai);
 IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'IX_DemoOrderDetails_MaSP' AND object_id=OBJECT_ID(N'dbo.DemoOrderDetails'))
   CREATE INDEX IX_DemoOrderDetails_MaSP ON dbo.DemoOrderDetails(MaSP);
 COMMIT;
 PRINT N'Verify FK: migration 04 complete.';
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK;
 THROW;
END CATCH;
GO

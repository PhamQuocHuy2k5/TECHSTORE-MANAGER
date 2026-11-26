-- V4.1.3 FIX: SQL Server binds names per batch. Separate column additions from CHECK/FK.
-- ADDITIVE, re-runnable. For partial installation run RESUME_PARTIAL_DEMO_DB.bat.
USE TechStoreManagerDemo;
GO
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NULL THROW 51051,N'Missing DemoProducts',1;
 IF COL_LENGTH(N'dbo.DemoProducts', N'MaNCC') IS NULL ALTER TABLE dbo.DemoProducts ADD MaNCC varchar(20) NULL;
 IF COL_LENGTH(N'dbo.DemoProducts', N'BaoHanhThang') IS NULL ALTER TABLE dbo.DemoProducts ADD BaoHanhThang smallint NOT NULL CONSTRAINT DF_DemoProducts_BaoHanh DEFAULT(0);
 IF COL_LENGTH(N'dbo.DemoProducts', N'MoTa') IS NULL ALTER TABLE dbo.DemoProducts ADD MoTa nvarchar(1200) NULL;
 IF COL_LENGTH(N'dbo.DemoProducts', N'DangKinhDoanh') IS NULL ALTER TABLE dbo.DemoProducts ADD DangKinhDoanh bit NOT NULL CONSTRAINT DF_DemoProducts_DangKinhDoanh DEFAULT(1);
 COMMIT;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT > 0 ROLLBACK;
 THROW;
END CATCH;
GO
-- All columns above now exist before this batch is compiled.
SET XACT_ABORT ON;
BEGIN TRY
 BEGIN TRANSACTION;
 IF COL_LENGTH(N'dbo.DemoProducts', N'BaoHanhThang') IS NULL THROW 51052,N'Missing BaoHanhThang',1;
 IF OBJECT_ID(N'dbo.DemoSuppliers',N'U') IS NULL THROW 51053,N'Missing DemoSuppliers',1;
 IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_DemoProducts_BaoHanh' AND parent_object_id=OBJECT_ID(N'dbo.DemoProducts'))
   ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT CK_DemoProducts_BaoHanh CHECK(BaoHanhThang>=0 AND BaoHanhThang<=120);
 IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_DemoProducts_Suppliers' AND parent_object_id=OBJECT_ID(N'dbo.DemoProducts'))
   ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Suppliers FOREIGN KEY(MaNCC) REFERENCES dbo.DemoSuppliers(MaNCC);
 COMMIT;
 PRINT N'Product migration 05 complete.';
END TRY
BEGIN CATCH
 IF @@TRANCOUNT > 0 ROLLBACK;
 THROW;
END CATCH;
GO

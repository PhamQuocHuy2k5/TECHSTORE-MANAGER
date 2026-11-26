/* V5.3 SAFE SCHEMA BOOTSTRAP — SQL SERVER / SSMS
 * Create tables if missing; never delete/update existing business rows.
 * IMPORTANT: BACK UP any existing DB before executing schema migrations.
 * This script intentionally inserts ZERO products/orders/customers.
 * For optional V4.1 stock audit triggers, subsequently run database/09-v41-inventory-ledger.sql.
 */
IF DB_ID(N'TechStoreManagerDemo') IS NULL CREATE DATABASE [TechStoreManagerDemo];
GO
USE [TechStoreManagerDemo];
GO
SET XACT_ABORT ON;
IF OBJECT_ID('dbo.DemoCategories','U') IS NULL
 CREATE TABLE dbo.DemoCategories (Name nvarchar(80) NOT NULL PRIMARY KEY);
IF OBJECT_ID('dbo.DemoBrands','U') IS NULL
 CREATE TABLE dbo.DemoBrands (Name nvarchar(80) NOT NULL PRIMARY KEY);
IF OBJECT_ID('dbo.DemoSuppliers','U') IS NULL
 CREATE TABLE dbo.DemoSuppliers (MaNCC varchar(20) NOT NULL PRIMARY KEY,TenNCC nvarchar(160) NOT NULL,DienThoai varchar(30),Email varchar(160),DiaChi nvarchar(255));
IF OBJECT_ID('dbo.DemoProducts','U') IS NULL
 CREATE TABLE dbo.DemoProducts (
  MaSP varchar(20) NOT NULL PRIMARY KEY,TenSanPham nvarchar(220) NOT NULL,
  DanhMuc nvarchar(80) NOT NULL,ThuongHieu nvarchar(80) NOT NULL,
  GiaNhap decimal(18,0) NOT NULL CONSTRAINT DF_V53_GiaNhap DEFAULT(0) CHECK(GiaNhap>=0),
  GiaBan decimal(18,0) NOT NULL CONSTRAINT DF_V53_GiaBan DEFAULT(0) CHECK(GiaBan>=0),
  TonDau int NOT NULL CONSTRAINT DF_V53_TonDau DEFAULT(0) CHECK(TonDau>=0),
  TrangNguon nvarchar(1000),HinhAnhURL nvarchar(1000),
  IsDemo bit NOT NULL CONSTRAINT DF_V53_IsDemo DEFAULT(1),
  MaNCC varchar(20),BaoHanhThang smallint NOT NULL CONSTRAINT DF_V53_BaoHanh DEFAULT(0),
  MoTa nvarchar(1200),DangKinhDoanh bit NOT NULL CONSTRAINT DF_V53_Active DEFAULT(0));
IF OBJECT_ID('dbo.DemoCustomers','U') IS NULL
 CREATE TABLE dbo.DemoCustomers(MaKH varchar(20) NOT NULL PRIMARY KEY,HoTen nvarchar(120) NOT NULL,Email varchar(120),IsSynthetic bit NOT NULL CONSTRAINT DF_V53_CustomerDemo DEFAULT(0));
IF OBJECT_ID('dbo.DemoOrders','U') IS NULL
 CREATE TABLE dbo.DemoOrders(MaDon varchar(20) NOT NULL PRIMARY KEY,MaKH varchar(20) NOT NULL REFERENCES dbo.DemoCustomers(MaKH),Ngay date NOT NULL,TrangThai nvarchar(30) NOT NULL,IsSynthetic bit NOT NULL CONSTRAINT DF_V53_OrderDemo DEFAULT(0));
IF OBJECT_ID('dbo.DemoOrderDetails','U') IS NULL
 CREATE TABLE dbo.DemoOrderDetails(MaDon varchar(20) NOT NULL REFERENCES dbo.DemoOrders(MaDon),MaSP varchar(20) NOT NULL REFERENCES dbo.DemoProducts(MaSP),SoLuong int NOT NULL CHECK(SoLuong>0),DonGia decimal(18,0) NOT NULL CHECK(DonGia>=0),GiaVon decimal(18,0) NOT NULL CHECK(GiaVon>=0),PRIMARY KEY (MaDon,MaSP));
IF OBJECT_ID('dbo.DemoStockReceipts','U') IS NULL
 CREATE TABLE dbo.DemoStockReceipts(MaPhieu varchar(20) NOT NULL PRIMARY KEY,MaSP varchar(20) NOT NULL REFERENCES dbo.DemoProducts(MaSP),Ngay datetime2 NOT NULL CONSTRAINT DF_V53_ReceiptDate DEFAULT(SYSDATETIME()),SoLuong int NOT NULL CHECK(SoLuong>0),GiaNhap decimal(18,0) NOT NULL CHECK(GiaNhap>=0),GhiChu nvarchar(500));
IF OBJECT_ID('dbo.DemoCustomerSegments','U') IS NULL
 CREATE TABLE dbo.DemoCustomerSegments(MaKH varchar(20) NOT NULL PRIMARY KEY REFERENCES dbo.DemoCustomers(MaKH),AgeGroup varchar(12),Consent bit NOT NULL DEFAULT(0),RecordedAt datetime2(0) NOT NULL DEFAULT SYSDATETIME());
IF OBJECT_ID('dbo.DemoMarketSurveys','U') IS NULL
 CREATE TABLE dbo.DemoMarketSurveys(SurveyId bigint IDENTITY(1,1) NOT NULL PRIMARY KEY,RecordedAt datetime2(0) NOT NULL DEFAULT SYSDATETIME(),AgeGroup varchar(12),Category nvarchar(80) NOT NULL,InterestScore tinyint NOT NULL CHECK(InterestScore BETWEEN 1 AND 5),IsSynthetic bit NOT NULL DEFAULT(0),Consent bit NOT NULL DEFAULT(0));
GO
/* Upgrade older schemas WITHOUT touching any existing rows. */
IF COL_LENGTH('dbo.DemoProducts','MaNCC') IS NULL ALTER TABLE dbo.DemoProducts ADD MaNCC varchar(20) NULL;
IF COL_LENGTH('dbo.DemoProducts','BaoHanhThang') IS NULL ALTER TABLE dbo.DemoProducts ADD BaoHanhThang smallint NOT NULL CONSTRAINT DF_V53_OldWarranty DEFAULT(0);
IF COL_LENGTH('dbo.DemoProducts','MoTa') IS NULL ALTER TABLE dbo.DemoProducts ADD MoTa nvarchar(1200) NULL;
IF COL_LENGTH('dbo.DemoProducts','DangKinhDoanh') IS NULL ALTER TABLE dbo.DemoProducts ADD DangKinhDoanh bit NOT NULL CONSTRAINT DF_V53_OldActive DEFAULT(0);
IF COL_LENGTH('dbo.DemoProducts','IsDemo') IS NULL ALTER TABLE dbo.DemoProducts ADD IsDemo bit NOT NULL CONSTRAINT DF_V53_OldDemo DEFAULT(1);
IF COL_LENGTH('dbo.DemoCustomers','IsSynthetic') IS NULL ALTER TABLE dbo.DemoCustomers ADD IsSynthetic bit NOT NULL CONSTRAINT DF_V53_OldCustomers DEFAULT(1);
IF COL_LENGTH('dbo.DemoOrders','IsSynthetic') IS NULL ALTER TABLE dbo.DemoOrders ADD IsSynthetic bit NOT NULL CONSTRAINT DF_V53_OldOrders DEFAULT(1);
GO
INSERT dbo.DemoCategories(Name) SELECT DISTINCT p.DanhMuc FROM dbo.DemoProducts p WHERE NOT EXISTS(SELECT 1 FROM dbo.DemoCategories d WHERE d.Name=p.DanhMuc);
INSERT dbo.DemoBrands(Name) SELECT DISTINCT p.ThuongHieu FROM dbo.DemoProducts p WHERE NOT EXISTS(SELECT 1 FROM dbo.DemoBrands d WHERE d.Name=p.ThuongHieu);
GO
/* Add FK only when current data is clean. Preserve legacy records otherwise. */
IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_DemoProducts_Categories' AND parent_object_id=OBJECT_ID('dbo.DemoProducts'))
 AND NOT EXISTS(SELECT 1 FROM dbo.DemoProducts p LEFT JOIN dbo.DemoCategories d ON p.DanhMuc=d.Name WHERE d.Name IS NULL)
 ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Categories FOREIGN KEY(DanhMuc) REFERENCES dbo.DemoCategories(Name);
IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_DemoProducts_Brands' AND parent_object_id=OBJECT_ID('dbo.DemoProducts'))
 AND NOT EXISTS(SELECT 1 FROM dbo.DemoProducts p LEFT JOIN dbo.DemoBrands d ON p.ThuongHieu=d.Name WHERE d.Name IS NULL)
 ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Brands FOREIGN KEY(ThuongHieu) REFERENCES dbo.DemoBrands(Name);
IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_DemoProducts_Suppliers' AND parent_object_id=OBJECT_ID('dbo.DemoProducts'))
 AND NOT EXISTS(SELECT 1 FROM dbo.DemoProducts p LEFT JOIN dbo.DemoSuppliers d ON p.MaNCC=d.MaNCC WHERE p.MaNCC IS NOT NULL AND d.MaNCC IS NULL)
 ALTER TABLE dbo.DemoProducts WITH CHECK ADD CONSTRAINT FK_DemoProducts_Suppliers FOREIGN KEY(MaNCC) REFERENCES dbo.DemoSuppliers(MaNCC);
GO
PRINT N'V5.3 SCHEMA READY. No transaction or product was seeded.';
SELECT N'San pham thuc te' AS Loai,COUNT(*) AS SoLuong FROM dbo.DemoProducts WHERE IsDemo=0
UNION ALL SELECT N'San pham DEMO',COUNT(*) FROM dbo.DemoProducts WHERE IsDemo=1;
GO

USE TechStoreManagerDemo;
GO
-- Khong xoa du lieu cu. Bang nha cung cap doc lap, phuc vu quan ly CRUD.
IF OBJECT_ID(N'dbo.DemoSuppliers', N'U') IS NULL
CREATE TABLE dbo.DemoSuppliers (
  MaNCC varchar(20) PRIMARY KEY,
  TenNCC nvarchar(160) NOT NULL,
  DienThoai varchar(30) NULL,
  Email varchar(160) NULL,
  DiaChi nvarchar(255) NULL
);
GO

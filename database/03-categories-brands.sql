USE TechStoreManagerDemo;
GO
-- Bang danh muc va thuong hieu rieng, khong mat du lieu goc.
IF OBJECT_ID(N'dbo.DemoCategories',N'U') IS NULL
CREATE TABLE dbo.DemoCategories (Name nvarchar(80) NOT NULL PRIMARY KEY);
IF OBJECT_ID(N'dbo.DemoBrands',N'U') IS NULL
CREATE TABLE dbo.DemoBrands (Name nvarchar(80) NOT NULL PRIMARY KEY);
GO
INSERT INTO DemoCategories(Name)
SELECT DISTINCT p.DanhMuc FROM dbo.DemoProducts p WHERE NOT EXISTS (SELECT 1 FROM dbo.DemoCategories c WHERE c.Name=p.DanhMuc);
INSERT INTO DemoBrands(Name)
SELECT DISTINCT p.ThuongHieu FROM dbo.DemoProducts p WHERE NOT EXISTS (SELECT 1 FROM dbo.DemoBrands b WHERE b.Name=p.ThuongHieu);
GO

-- TECHSTORE V5.5: suggested non-destructive indexes (OPTIONAL).
-- Review backup and SQL Server maintenance window first. Never DROP or DELETE.
-- Run using SSMS in the TechStoreManagerDemo database after verifying target.
USE TechStoreManagerDemo;
GO
IF OBJECT_ID(N'dbo.DemoOrders',N'U') IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.DemoOrders') AND name=N'IX_V55_Orders_SourceDate')
BEGIN
    CREATE NONCLUSTERED INDEX IX_V55_Orders_SourceDate ON dbo.DemoOrders(IsSynthetic,Ngay,TrangThai) INCLUDE (MaDon,MaKH);
END;
GO
IF OBJECT_ID(N'dbo.DemoOrderDetails',N'U') IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.DemoOrderDetails') AND name=N'IX_V55_Detail_Product')
BEGIN
    CREATE NONCLUSTERED INDEX IX_V55_Detail_Product ON dbo.DemoOrderDetails(MaSP,MaDon) INCLUDE (SoLuong,DonGia,GiaVon);
END;
GO
IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.DemoProducts') AND name=N'IX_V55_Products_Source')
BEGIN
    CREATE NONCLUSTERED INDEX IX_V55_Products_Source ON dbo.DemoProducts(IsDemo,MaSP) INCLUDE (GiaBan,GiaNhap,TonDau,DangKinhDoanh);
END;
GO
PRINT N'V5.5 indexes checked; no records were changed.';

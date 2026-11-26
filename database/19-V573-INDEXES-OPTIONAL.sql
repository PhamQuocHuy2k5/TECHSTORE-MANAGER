-- Optional maintenance, after backup and verifying correct DB in SSMS.
-- Run 15-V55-INDEXES-OPTIONAL.sql first ONLY if its hardcoded database name is correct.
-- No data modifications; not executed automatically by launcher.
IF OBJECT_ID(N'dbo.Demo2026StockIn',N'U') IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.Demo2026StockIn') AND name=N'IX_V573_StockIn_SKUDate')
CREATE NONCLUSTERED INDEX IX_V573_StockIn_SKUDate ON dbo.Demo2026StockIn(MaSP,Ngay) INCLUDE(SoLuong,Loai,GiaNhap,IsSynthetic);

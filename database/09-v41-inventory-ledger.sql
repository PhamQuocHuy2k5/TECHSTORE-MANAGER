/*
 TECHSTORE MANAGER V4.1 - ADDITIVE STOCK MOVEMENT AUDIT LOG
 First BACK UP TechStoreManagerDemo. STOP ALL APP WRITES during migration.
 Execute once after 01..07 scripts.
 Re-running is designed to preserve existing entries and not duplicate opening balances.
 This is an AUDIT/RECONCILIATION ledger; legacy stock computations remain authoritative.
 No DROP, DELETE or UPDATE of existing business rows.
*/
USE TechStoreManagerDemo;
GO
SET XACT_ABORT ON;
IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NULL
 OR OBJECT_ID(N'dbo.DemoOrders',N'U') IS NULL
 OR OBJECT_ID(N'dbo.DemoOrderDetails',N'U') IS NULL
 OR OBJECT_ID(N'dbo.DemoStockReceipts',N'U') IS NULL
 THROW 51041, N'Thiếu bảng gốc. Hãy kiểm tra các migration 01–07 trước khi cài nhật ký kho.', 1;
GO
SET XACT_ABORT ON;
SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
BEGIN TRY
 BEGIN TRANSACTION;
 IF OBJECT_ID(N'dbo.DemoStockMovements',N'U') IS NULL
 BEGIN
  CREATE TABLE dbo.DemoStockMovements(
   MovementId bigint IDENTITY(1,1) NOT NULL CONSTRAINT PK_DemoStockMovements PRIMARY KEY,
   MaSP varchar(20) NOT NULL,
   MovementKind varchar(32) NOT NULL,
   QuantityDelta bigint NOT NULL,
   DocumentType varchar(24) NOT NULL,
   DocumentId varchar(40) NOT NULL,
   IsSynthetic bit NOT NULL,
   OccurredAt datetime2(3) NOT NULL CONSTRAINT DF_DemoStockMovements_Occurred DEFAULT SYSUTCDATETIME(),
   DbPrincipal sysname NOT NULL CONSTRAINT DF_DemoStockMovements_Principal DEFAULT ORIGINAL_LOGIN(),
   CONSTRAINT CK_DemoStockMovements_Kind CHECK (MovementKind IN
     ('BASELINE','OPENING','SUPPLY_DELTA','CLOSING','SALE_DELTA','ORDER_STATUS'))
  );
 END;
 IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'IX_DemoStockMovements_SKU_Time' AND object_id=OBJECT_ID(N'dbo.DemoStockMovements'))
  CREATE INDEX IX_DemoStockMovements_SKU_Time ON dbo.DemoStockMovements(MaSP,OccurredAt DESC,MovementId DESC) INCLUDE (QuantityDelta,MovementKind);
 -- Prevent concurrent writes during the initial snapshot. Keep the application STOPPED
 -- for the ENTIRE migration, including trigger creation after the batch boundary.
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT p.MaSP,'BASELINE',CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0),'MIGRATION','V4.1',p.IsDemo
 FROM dbo.DemoProducts p WITH(TABLOCKX,HOLDLOCK)
 OUTER APPLY (
    SELECT SUM(CAST(d.SoLuong AS bigint)) AS Sold FROM dbo.DemoOrderDetails d WITH(HOLDLOCK)
    JOIN dbo.DemoOrders o WITH(HOLDLOCK) ON o.MaDon=d.MaDon
    WHERE d.MaSP=p.MaSP AND o.TrangThai=N'HOAN_THANH'
 ) s
 WHERE NOT EXISTS(SELECT 1 FROM dbo.DemoStockMovements m WITH(UPDLOCK,HOLDLOCK) WHERE m.MaSP=p.MaSP);
 COMMIT TRANSACTION;
END TRY
BEGIN CATCH
 IF @@TRANCOUNT>0 ROLLBACK TRANSACTION;
 THROW;
END CATCH;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
GO
-- Trigger 1: product created, supply count changed, product deleted.
-- Supply includes receipts AND manual adjustments because existing app stores both in TonDau.
CREATE OR ALTER TRIGGER dbo.trg_TechStore_V41_Products_Audit
ON dbo.DemoProducts AFTER INSERT,UPDATE,DELETE
AS
BEGIN
 SET NOCOUNT ON;
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT i.MaSP,'OPENING',CAST(i.TonDau AS bigint),'PRODUCT',i.MaSP,i.IsDemo
 FROM inserted i LEFT JOIN deleted d ON d.MaSP=i.MaSP WHERE d.MaSP IS NULL;
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT i.MaSP,'SUPPLY_DELTA',CAST(i.TonDau AS bigint)-CAST(d.TonDau AS bigint),'PRODUCT',i.MaSP,i.IsDemo
 FROM inserted i JOIN deleted d ON d.MaSP=i.MaSP WHERE i.TonDau<>d.TonDau;
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT d.MaSP,'CLOSING',-CAST(d.TonDau AS bigint),'PRODUCT',d.MaSP,d.IsDemo
 FROM deleted d LEFT JOIN inserted i ON i.MaSP=d.MaSP WHERE i.MaSP IS NULL;
END;
GO
-- Trigger 2: any INSERT/UPDATE/DELETE on lines of a completed order.
-- Price-only edits generate no movement. Multi-row statements supported by aggregation.
CREATE OR ALTER TRIGGER dbo.trg_TechStore_V41_OrderLines_Audit
ON dbo.DemoOrderDetails AFTER INSERT,UPDATE,DELETE
AS
BEGIN
 SET NOCOUNT ON;
 ;WITH Changes AS (
  SELECT i.MaSP,i.MaDon,-CAST(i.SoLuong AS bigint) AS Delta,o.IsSynthetic
  FROM inserted i JOIN dbo.DemoOrders o ON o.MaDon=i.MaDon WHERE o.TrangThai=N'HOAN_THANH'
  UNION ALL
  SELECT d.MaSP,d.MaDon,CAST(d.SoLuong AS bigint) AS Delta,o.IsSynthetic
  FROM deleted d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH'
 )
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT MaSP,'SALE_DELTA',SUM(Delta),'ORDER',MaDon,IsSynthetic
 FROM Changes GROUP BY MaSP,MaDon,IsSynthetic HAVING SUM(Delta)<>0;
END;
GO
-- Trigger 3: cancellation or reactivation of a previously completed order.
CREATE OR ALTER TRIGGER dbo.trg_TechStore_V41_OrderStatus_Audit
ON dbo.DemoOrders AFTER UPDATE
AS
BEGIN
 SET NOCOUNT ON;
 INSERT INTO dbo.DemoStockMovements(MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,IsSynthetic)
 SELECT l.MaSP,'ORDER_STATUS',SUM(CASE WHEN i.TrangThai=N'HOAN_THANH' THEN -CAST(l.SoLuong AS bigint) ELSE CAST(l.SoLuong AS bigint) END),'ORDER',i.MaDon,i.IsSynthetic
 FROM inserted i JOIN deleted d ON d.MaDon=i.MaDon
 JOIN dbo.DemoOrderDetails l ON l.MaDon=i.MaDon
 WHERE (CASE WHEN i.TrangThai=N'HOAN_THANH' THEN 1 ELSE 0 END) <>
       (CASE WHEN d.TrangThai=N'HOAN_THANH' THEN 1 ELSE 0 END)
 GROUP BY l.MaSP,i.MaDon,i.IsSynthetic,i.TrangThai;
END;
GO
-- Run 10-v41-verify-ledger-READ_ONLY.sql to verify ledger against legacy stock.
-- Optional hardening within normal application permissions: preserve history immutability.
-- Changes to this trigger require DBA review; do NOT grant ALTER permissions to app users.
CREATE OR ALTER TRIGGER dbo.trg_TechStore_V41_Movement_Immutable
ON dbo.DemoStockMovements INSTEAD OF UPDATE,DELETE
AS
BEGIN
 SET NOCOUNT ON;
 THROW 51043,N'Nhật ký kho chỉ được ghi thêm. Không được sửa hoặc xóa lịch sử.',1;
END;
GO

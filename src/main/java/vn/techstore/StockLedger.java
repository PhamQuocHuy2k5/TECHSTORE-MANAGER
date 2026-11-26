package vn.techstore;

import java.util.List;

/** Append-only stock audit is written by SQL Server triggers in the same business transaction.
 * This class only reads records and never silently corrects discrepancies.
 */
public final class StockLedger {
    private StockLedger() {}
    public static final String RECONCILIATION_SQL = """
        WITH Sold AS (
         SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) AS Sold
         FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon
         WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 GROUP BY d.MaSP
        ), Ledger AS (
         SELECT MaSP,SUM(QuantityDelta) AS Balance FROM dbo.DemoStockMovements WHERE IsSynthetic=0 GROUP BY MaSP
        )
        SELECT p.MaSP,p.TenSanPham,CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0) AS TonHeThong,
          COALESCE(m.Balance,0) AS TonNhatKy,
          COALESCE(m.Balance,0)-(CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0)) AS ChenhLech
        FROM dbo.DemoProducts p LEFT JOIN Sold s ON s.MaSP=p.MaSP LEFT JOIN Ledger m ON m.MaSP=p.MaSP
        WHERE p.IsDemo=0
        ORDER BY ABS(COALESCE(m.Balance,0)-(CAST(p.TonDau AS bigint)-COALESCE(s.Sold,0))) DESC,p.MaSP
        """;
    public static final String LATEST_SQL = """
        SELECT TOP (500) MovementId,OccurredAt,MaSP,MovementKind,QuantityDelta,DocumentType,DocumentId,
           CASE WHEN IsSynthetic=1 THEN N'DỮ LIỆU LỊCH SỬ' ELSE N'VẬN HÀNH' END,DbPrincipal
        FROM dbo.DemoStockMovements WHERE IsSynthetic=0 ORDER BY MovementId DESC
        """;
    public static List<Object[]> reconcile() throws Exception { return Db.query(RECONCILIATION_SQL); }
    public static List<Object[]> recent() throws Exception { return Db.query(LATEST_SQL); }
    public static long difference(long legacyBalance,long ledgerBalance) { return Math.subtractExact(ledgerBalance,legacyBalance); }
    public static long mismatchedCount(List<Object[]> rows) {
        return rows.stream().filter(row->row[4] instanceof Number n && n.longValue()!=0).count();
    }
}

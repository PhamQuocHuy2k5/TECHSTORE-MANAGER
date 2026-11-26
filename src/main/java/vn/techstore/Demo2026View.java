package vn.techstore;
import java.util.*;
/** Read-only simulation inventory. The physical stock ledger is never used for the simulation. */
final class Demo2026View {
    private Demo2026View(){}
    static boolean available() throws Exception{return Db.scalarLong("SELECT CASE WHEN OBJECT_ID(N'dbo.Demo2026StockIn',N'U') IS NULL THEN 0 ELSE 1 END")>0;}
    static final String SALES="FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%' ";
    static List<Object[]> monthlyStock()throws Exception{
        return Db.query("WITH X AS (SELECT MONTH(Ngay) m,CAST(SoLuong AS bigint) inQty,CAST(0 AS bigint) outQty,Loai FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' UNION ALL SELECT MONTH(o.Ngay),0,CAST(d.SoLuong AS bigint),'OUT' "+SALES+"), M AS (SELECT m,SUM(CASE WHEN Loai='IN' THEN inQty ELSE 0 END) inbound,SUM(outQty) outbound,SUM(inQty-outQty) delta FROM X GROUP BY m) SELECT m,inbound,outbound,SUM(delta) OVER(ORDER BY m ROWS UNBOUNDED PRECEDING) FROM M ORDER BY m");
    }
    static List<Object[]> recentMovements()throws Exception{
        return Db.query("SELECT TOP 500 * FROM (SELECT Ngay,MaPhieu doc,MaSP,Loai,CAST(SoLuong AS bigint) qty FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' UNION ALL SELECT o.Ngay,o.MaDon,d.MaSP,'OUT',-CAST(d.SoLuong AS bigint) "+SALES+") x ORDER BY Ngay DESC,doc DESC,MaSP");
    }
    // SKU, name, category, brand, balance, buy price (illustrative), sale price (illustrative), active flag for simulated analysis.
    static List<Object[]> products()throws Exception{
        if(!available())return List.of();
        return Db.query("WITH R AS (SELECT MaSP,SUM(CAST(SoLuong AS bigint)) Qty,MAX(GiaNhap) Cost FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' GROUP BY MaSP), S AS (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) Qty,MAX(d.DonGia) Price "+SALES+" GROUP BY d.MaSP) SELECT p.MaSP,p.TenSanPham,p.DanhMuc,p.ThuongHieu,COALESCE(R.Qty,0)-COALESCE(S.Qty,0),COALESCE(R.Cost,p.GiaNhap),COALESCE(S.Price,p.GiaBan),CAST(1 AS bit) FROM dbo.DemoProducts p LEFT JOIN R ON R.MaSP=p.MaSP LEFT JOIN S ON S.MaSP=p.MaSP WHERE p.IsDemo=1 ORDER BY p.MaSP");
    }
}

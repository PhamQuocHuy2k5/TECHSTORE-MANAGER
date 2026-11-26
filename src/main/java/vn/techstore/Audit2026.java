package vn.techstore;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;
/** Read-only verification of the actual configured database. No SQL changes. */
public final class Audit2026 {
    static void verify(Connection c) throws SQLException {
        Set<String> actual=new HashSet<>();
        String orders="SELECT o.MaDon, o.Ngay FROM dbo.DemoOrders o WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%' AND EXISTS(SELECT 1 FROM dbo.DemoOrderDetails d WHERE d.MaDon=o.MaDon)";
        try(Statement s=c.createStatement();ResultSet r=s.executeQuery(orders)){
            while(r.next())actual.add(r.getString(1).toUpperCase(Locale.ROOT));
        }
        for(int m=1;m<=12;m++)for(int n=1;n<=Demo2026Seeder.plannedOrders(m);n++){
            String code=Demo2026Seeder.orderCode(m,n);if(!actual.contains(code))throw new SQLException("Missing completed seeded order: "+code);
        }
        String invalid="SELECT TOP 1 o.MaDon FROM dbo.DemoOrders o LEFT JOIN dbo.DemoCustomers k ON k.MaKH=o.MaKH LEFT JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon LEFT JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.MaDon LIKE 'M26%' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND (k.MaKH IS NULL OR k.IsSynthetic<>1 OR d.MaDon IS NULL OR p.MaSP IS NULL OR p.IsDemo<>1 OR d.SoLuong<=0 OR d.DonGia<0 OR d.GiaVon<0)";
        try(Statement s=c.createStatement();ResultSet r=s.executeQuery(invalid)){if(r.next())throw new SQLException("Invalid simulation order/source: "+r.getString(1));}
        TestDataGuard.verifySimulationStock(c);
        System.out.println("[AUDIT] All 12000 baseline order keys present; valid references; no negative daily closing stock.");
    }
    public static void main(String[] args){
        try(Connection c=Db.open()){
            c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);c.setAutoCommit(false);
            try{
                System.out.println("[AUDIT] SQL target: "+Db.targetDescription());verify(c);
                String sql="SELECT MONTH(o.Ngay),COUNT(DISTINCT o.MaDon),COUNT_BIG(*),SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) "+Demo2026View.SALES+" GROUP BY MONTH(o.Ngay) ORDER BY MONTH(o.Ngay)";
                long orders=0,lines=0,units=0;BigDecimal rev=BigDecimal.ZERO,cost=BigDecimal.ZERO;
                try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){
                    while(r.next()){long n=r.getLong(2),l=r.getLong(3),u=r.getLong(4);BigDecimal v=r.getBigDecimal(5),k=r.getBigDecimal(6);orders+=n;lines+=l;units+=u;rev=rev.add(v);cost=cost.add(k);System.out.printf(Locale.ROOT,"[MONTH %02d] orders=%d lines=%d units=%d revenue=%s cost=%s profit=%s%n",r.getInt(1),n,l,u,v.toPlainString(),k.toPlainString(),v.subtract(k).toPlainString());}
                }
                long stock;try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(SUM(CAST(SoLuong AS bigint)),0) FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101'")){r.next();stock=r.getLong(1)-units;}
                System.out.printf(Locale.ROOT,"[TOTAL] orders=%d lines=%d units=%d revenue=%s cost=%s profit=%s stock_end=%d%n",orders,lines,units,rev.toPlainString(),cost.toPlainString(),rev.subtract(cost).toPlainString(),stock);
                c.commit();System.out.println("[AUDIT SQL] PASS: actual simulation data verified (not Windows UI verification).");
            }catch(Exception e){c.rollback();throw e;}
        }catch(Exception e){System.err.println("[AUDIT SQL] FAIL: "+e.getMessage());System.exit(1);}
    }
}

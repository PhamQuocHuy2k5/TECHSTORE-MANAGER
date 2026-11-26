package vn.techstore;
import java.sql.*;
/** Test fixtures are permitted only on explicitly named test databases. */
final class TestDataGuard {
 static void check(Connection c)throws SQLException{
  try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT DB_NAME()")){
   if(!r.next()||!r.getString(1).toLowerCase(java.util.Locale.ROOT).matches(".*(demo|test|sandbox).*"))throw new SQLException("Bộ QA26 chỉ được nhập vào cơ sở dữ liệu thử nghiệm (tên chứa Demo/Test/Sandbox).");
  }
 }
 static void verifySimulationStock(Connection c)throws SQLException{
  // Aggregate per SKU/day; receipts are credited on their date before end-of-day balance.
  // Fail the transaction on any negative daily closing balance (not merely month end).
  String sql="WITH X AS (SELECT MaSP,Ngay,CAST(SoLuong AS bigint) q FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' UNION ALL SELECT d.MaSP,o.Ngay,-CAST(d.SoLuong AS bigint) FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%'), D AS (SELECT MaSP,Ngay,SUM(q) q FROM X GROUP BY MaSP,Ngay), B AS (SELECT MaSP,Ngay,SUM(q) OVER(PARTITION BY MaSP ORDER BY Ngay ROWS UNBOUNDED PRECEDING) Bal FROM D) SELECT TOP 1 MaSP,Ngay,Bal FROM B WHERE Bal<0 ORDER BY Ngay,MaSP";
  try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){if(r.next())throw new SQLException("Tồn kho không đủ: "+r.getString(1)+" ngày "+r.getDate(2)+" ("+r.getLong(3)+")");}
 }
}

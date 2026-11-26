package vn.techstore;

import java.sql.*;
import java.util.*;
/** Read-only JDBC diagnostic. It never creates/migrates/writes the database. */
public final class SqlConnectionProbe {
    private SqlConnectionProbe() {}
    private static final Set<String> REQUIRED_TABLES=Set.of(
        "DemoProducts", "DemoOrders", "DemoOrderDetails", "DemoCustomers", "DemoCategories",
        "DemoBrands", "DemoSuppliers", "DemoStockReceipts", "DemoCustomerSegments",
        "DemoMarketSurveys", "DemoStockMovements");
    public static int check() {
        try (Connection c=Db.open(); Statement s=c.createStatement()) {
            s.setQueryTimeout(8);
            Set<String> found=new TreeSet<>();
            try (ResultSet rs=s.executeQuery("SELECT name FROM sys.tables WHERE schema_id=SCHEMA_ID('dbo')")) {
                while(rs.next()) found.add(rs.getString(1));
            }
            Set<String> missing=new TreeSet<>(REQUIRED_TABLES);
            missing.removeAll(found);
            System.out.println("[SQL/JDBC] Connected: " + Db.targetDescription());
            if (!missing.isEmpty()) {
                System.err.println("[SQL/JDBC] Schema incomplete; missing tables: " + missing);
                System.err.println("[SQL/JDBC] Back up the database; install the missing additive migrations in SSMS. Do NOT reset the database.");
                return 4;
            }
            Set<String> productCols=Set.of("MaNCC","BaoHanhThang","DangKinhDoanh","MoTa");
            int foundCols=0;
            try(ResultSet rs=s.executeQuery("SELECT name FROM sys.columns WHERE object_id=OBJECT_ID('dbo.DemoProducts')")){
                while(rs.next()) if(productCols.contains(rs.getString(1))) foundCols++;
            }
            if(foundCols!=productCols.size()) {
                System.err.println("[SQL/JDBC] Schema incomplete: DemoProducts missing columns from migration 05.");
                return 4;
            }
            try (ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM dbo.DemoProducts")) {
                rs.next(); System.out.println("[SQL/JDBC] Product count (read only): " + rs.getLong(1));
            }
            System.out.println("[SQL/JDBC] PASS: Windows/SQL login, 11 tables, product schema and JDBC query");
            return 0;
        } catch (Exception ex) {
            String cause=String.valueOf(ex.getMessage()).replaceAll("(?i)(password|pwd)=[^; ]+", "$1=[REDACTED]");
            System.err.println("[SQL/JDBC] FAIL " + ex.getClass().getSimpleName() + ": " + cause);
            if (cause.toLowerCase().contains("integrated authentication") || cause.contains("mssql-jdbc_auth"))
                System.err.println("[SQL/JDBC] Need matching official Microsoft auth DLL in native/. Run 00_CHAY_TECHSTORE_V5.bat.");
            return 3;
        }
    }
    public static void main(String[] args) {System.exit(check());}
}

package vn.techstore;

import java.util.Properties;
/** Pure Java tests: URL configuration only, NOT a real SQL Server connection. */
public final class SqlAutoConnectSelfTest {
    private static int checks;
    private static void ok(boolean condition,String label) {checks++; if(!condition)throw new AssertionError(label);}
    public static void main(String[] args) {
        Properties named=new Properties();
        named.setProperty("db.server","LAPTOP-LOCAL\\SQLEXPRESS");
        named.setProperty("db.name","TechStoreManagerDemo");
        String u=Db.url(named);
        ok(u.startsWith("jdbc:sqlserver://LAPTOP-LOCAL;instanceName=SQLEXPRESS;databaseName=TechStoreManagerDemo"),"named instance URL");
        ok(u.contains(";encrypt=true;trustServerCertificate=true;loginTimeout=5"),"local dev transport defaults");
        ok(!u.contains("password")&&!u.contains("CHANGE_ME"),"password not in JDBC URL");
        named.setProperty("db.port","51437");
        u=Db.url(named);
        ok(u.startsWith("jdbc:sqlserver://LAPTOP-LOCAL:51437;databaseName="),"explicit TCP port");
        ok(!u.contains("instanceName="),"no instance lookup when port is provided");
        named.setProperty("db.port","0");
        try {Db.url(named);throw new AssertionError("invalid port accepted");}catch(IllegalArgumentException expected){checks++;}
        named.setProperty("db.port","1433");named.setProperty("db.server","localhost;DROP TABLE dbo.DemoProducts");
        try {Db.url(named);throw new AssertionError("invalid server accepted");}catch(IllegalArgumentException expected){checks++;}
        named.setProperty("db.server","localhost");named.setProperty("db.loginTimeoutSeconds","-9");
        ok(Db.url(named).contains(";loginTimeout=5"),"timeout bounds");
        System.out.println("[PASS] SQL auto connection config: "+checks+"/"+checks+" tests (offline)");
    }
}

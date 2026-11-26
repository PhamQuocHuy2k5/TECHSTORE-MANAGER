package vn.techstore;

import java.sql.*;
import java.util.*;
import java.nio.file.*;
import java.io.*;

/** Centralized SQL Server configuration: never creates/drops/migrates a database. */
public final class Db {
    private static Properties config;
    private static final ThreadLocal<Connection> READER=new ThreadLocal<>();
    /** Use one SQL connection for multiple dashboard statements on one background worker thread. */
    public static <T> T withReadSession(boolean consistent,java.util.concurrent.Callable<T> job)throws Exception{
        if(READER.get()!=null)return job.call();
        try(Connection c=open()){
            if(consistent){c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);c.setAutoCommit(false);}
            READER.set(c);
            try{T value=job.call();if(consistent)c.commit();return value;}
            catch(Exception ex){if(consistent)try{c.rollback();}catch(SQLException e){ex.addSuppressed(e);}throw ex;}
            finally{READER.remove();}
        }
    }

    private Db() {}

    public static synchronized Properties config() throws IOException {
        if (config != null) return config;
        Properties p = new Properties();
        Path path = Paths.get("config.properties");
        if (!Files.exists(path)) path = Paths.get("config.example.properties");
        if (!Files.exists(path)) throw new FileNotFoundException("Thiếu config.properties và config.example.properties");
        try (InputStream in = Files.newInputStream(path)) { p.load(in); }
        config = p;
        return config;
    }

    static String url(Properties p) {
        String server = p.getProperty("db.server", "localhost\\SQLEXPRESS").trim();
        String dbName = p.getProperty("db.name", "TechStoreManagerDemo").trim();
        if (!server.matches("[A-Za-z0-9_.()\\\\-]+")) throw new IllegalArgumentException("db.server không hợp lệ");
        if (!dbName.matches("[\\p{L}A-Za-z0-9_\\-]+")) throw new IllegalArgumentException("db.name không hợp lệ");
        String[] parts = server.split("\\\\", 2);
        String host = parts[0];
        String instance = parts.length > 1 ? parts[1] : "";
        String port = p.getProperty("db.port", "").trim();
        if (!port.isEmpty()) {
            if (!port.matches("[0-9]+") || Integer.parseInt(port)<1 || Integer.parseInt(port)>65535)
                throw new IllegalArgumentException("db.port phải thuộc 1–65535");
        }
        StringBuilder url = new StringBuilder("jdbc:sqlserver://").append(host);
        if (!port.isEmpty()) url.append(':').append(port);
        else if (!instance.isEmpty()) url.append(";instanceName=").append(instance);
        url.append(";databaseName=").append(dbName)
           .append(";encrypt=").append(bool(p, "db.encrypt", true))
           .append(";trustServerCertificate=").append(bool(p, "db.trustServerCertificate", true))
           .append(";loginTimeout=").append(intOption(p, "db.loginTimeoutSeconds", 5, 1, 30))
           .append(";applicationName=TechStoreManager");
        return url.toString();
    }
    private static boolean bool(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(fallback)));
    }
    private static int intOption(Properties p,String key,int fallback,int min,int max) {
        String v=p.getProperty(key, String.valueOf(fallback)).trim();
        try { int parsed=Integer.parseInt(v); if(parsed>=min&&parsed<=max) return parsed; }
        catch (NumberFormatException ignored) { /* safe fallback */ }
        return fallback;
    }
    public static String targetDescription() throws IOException {
        Properties p=config();
        String server=p.getProperty("db.server","localhost\\SQLEXPRESS");
        String port=p.getProperty("db.port","");
        String auth=p.getProperty("db.integratedSecurity","true").equalsIgnoreCase("true") ? "Windows" : "SQL Login";
        return server+(port.isBlank()?"":":"+port)+" / "+p.getProperty("db.name","TechStoreManagerDemo")+" / "+auth;
    }
    public static Connection open() throws Exception {
        Properties p = config();
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String url = url(p);
        if (bool(p, "db.integratedSecurity", true)) {
            // Native auth requires mssql-jdbc_auth-12.8.1.x64.dll in java.library.path on Windows.
            return DriverManager.getConnection(url + ";integratedSecurity=true;authenticationScheme=NativeAuthentication");
        }
        String user = p.getProperty("db.user", "").trim();
        String pwd = p.getProperty("db.password", "");
        if (user.isEmpty() || pwd.isEmpty() || "CHANGE_ME".equals(pwd))
            throw new SQLException("SQL Authentication cần db.user/db.password hợp lệ; dùng Windows Auth để không phải lưu mật khẩu.");
        return DriverManager.getConnection(url, user, pwd);
    }
    public static java.util.List<Object[]> query(String sql, Object... params) throws Exception {
        Connection cached=READER.get();
        if(cached!=null)return queryUsing(cached,sql,params);
        try(Connection c=open()){return queryUsing(c,sql,params);}
    }
    private static java.util.List<Object[]> queryUsing(Connection c,String sql,Object... params)throws SQLException{
        java.util.List<Object[]> rows=new ArrayList<>();
        try(PreparedStatement s=c.prepareStatement(sql)) {
            s.setQueryTimeout(15);bind(s,params);
            try(ResultSet r=s.executeQuery()){
                int cols=r.getMetaData().getColumnCount();
                while(r.next()){
                    Object[] row=new Object[cols];
                    for(int i=0;i<cols;i++)row[i]=r.getObject(i+1);
                    rows.add(row);
                }
            }
        }
        return rows;
    }
    public static int update(String sql, Object... params) throws Exception {
        try (Connection c=open();PreparedStatement s=c.prepareStatement(sql)) { s.setQueryTimeout(15);bind(s,params);return s.executeUpdate(); }
    }
    static void bind(PreparedStatement ps,Object... params) throws SQLException {
        for(int i=0;i<params.length;i++) ps.setObject(i+1,params[i]);
    }
    public static long scalarLong(String sql,Object... params) throws Exception {
        java.util.List<Object[]> rows=query(sql,params);return rows.isEmpty() || rows.get(0)[0]==null?0:((Number)rows.get(0)[0]).longValue();
    }
}

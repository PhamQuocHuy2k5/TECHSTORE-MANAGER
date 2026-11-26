package vn.techstore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Repeatable enterprise-scale simulation. Only synthetic orders and a separate stock journal are written. */
public final class Demo2026Seeder {
    private Demo2026Seeder(){}
    private static final int[] MONTHLY_ORDERS={0,850,620,760,850,900,850,1000,1250,1150,950,1400,1420};
    public static final int CUSTOMER_COUNT=3000;
    public static final int SUPPLIER_COUNT=24;
    public static final LocalDate AS_OF=LocalDate.of(2026,12,31);
    public record Report(int orders,int details,int skipped,int stockEvents,int products){}
    record Product(String sku,String category,BigDecimal price,BigDecimal cost){}
    record Sale(Product product,int quantity,BigDecimal price,BigDecimal cost){}
    public static int plannedOrders(int month){
        if(month<1||month>12)throw new IllegalArgumentException("Tháng phải trong 01–12/2026");
        return MONTHLY_ORDERS[month];
    }
    public static LocalDate plannedDate(int month,int n){
        if(n<1||n>plannedOrders(month))throw new IllegalArgumentException("Số đơn vượt kế hoạch");
        LocalDate first=LocalDate.of(2026,month,1);
        if(n<=12)return first.withDayOfMonth(Math.min(3+n*2,first.lengthOfMonth()));
        return first.withDayOfMonth(1+((n*(n<=54?7:1)+month*3)%first.lengthOfMonth()));
    }
    public static List<LocalDate> plannedDates(){
        List<LocalDate> dates=new ArrayList<>();
        for(int m=1;m<=12;m++)for(int n=1;n<=plannedOrders(m);n++)dates.add(plannedDate(m,n));
        return List.copyOf(dates);
    }
    static BigDecimal examplePrice(String sku,String category){
        String c=category.toLowerCase(Locale.ROOT);
        int base=c.contains("laptop")?12_000_000:c.contains("gpu")||c.contains("card")?5_000_000:
            c.contains("cpu")?3_000_000:c.contains("màn")||c.contains("monitor")?2_400_000:
            c.contains("pc")?9_000_000:c.contains("main")?2_000_000:
            c.contains("ssd")?1_000_000:c.contains("ram")?850_000:
            c.contains("tai nghe")?700_000:c.contains("chuột")?350_000:600_000;
        return BigDecimal.valueOf(base + Math.floorMod(sku.hashCode(),17)*110_000L);
    }
    static String orderCode(int month,int n){return String.format(Locale.ROOT,"M26%02d%03d",month,n);}
    static String customerCode(int i){return i<=20?String.format(Locale.ROOT,"M26KH%02d",i):String.format(Locale.ROOT,"M26KH%04d",i);}
    static int customerIndex(int m,int n){return n<=12?1+Math.floorMod(n*3+m,20):1+Math.floorMod(n*37+m*257,CUSTOMER_COUNT);}
    static int opening(int i){return i%9==0?0:i%9==1?2:i%9==2?4:12+Math.floorMod(i*11,37);}
    static int target(int i,int m,int sold){
        if(i%13==0)return 0;
        if(i%13==1)return 2;
        if(i%13==2)return 5;
        if(i%13==3)return 140+4*m;
        return Math.max(8,Math.min(250,sold/3+Math.floorMod(i*7+m*11,27)));
    }
    static List<Sale> basket(List<Product> products,int m,int n){
        // Old 12-per-month plans preserve legacy choices on fresh DB. Already saved orders are never rewritten.
        if(n<=12){List<Sale> old=new ArrayList<>();for(int j=0;j<Math.min(3,products.size());j++){
            Product p=products.get(Math.floorMod(m*11+n*7+j,products.size()));
            old.add(new Sale(p,1+Math.floorMod(n+m+j,3)+(m>=11?1:0),p.price,p.cost));}return old;}
        Random rng=new Random(20260701L+m*100_003L+n*73L);
        int count=Math.min(products.size(),1+rng.nextInt(4)+(rng.nextInt(10)==0?2:0));
        int[] weights=new int[products.size()];
        for(int i=0;i<weights.length;i++){
            String cat=products.get(i).category.toLowerCase(Locale.ROOT);
            int w=i%13==3&&m>=10?0:i%9==0?18:i%9==1?2:6;
            if(m>=7&&m<=9&&(cat.contains("laptop")||cat.contains("màn")||cat.contains("bàn phím")))w*=3;
            if(m>=11&&(cat.contains("chuột")||cat.contains("ssd")||cat.contains("tai nghe")))w*=2;
            weights[i]=w;
        }
        List<Sale> lines=new ArrayList<>();
        for(int j=0;j<count;j++){
            int total=Arrays.stream(weights).sum();if(total<=0)break;
            int pick=rng.nextInt(total),i=0;while(pick>=weights[i])pick-=weights[i++];weights[i]=0;
            Product p=products.get(i);int qty=1+rng.nextInt(3)+(rng.nextInt(25)==0?4:0);
            if(p.price.compareTo(BigDecimal.valueOf(7_000_000))>=0)qty=1+(rng.nextInt(10)==0?1:0);
            int discount=(m>=11?4:0)+(rng.nextInt(5)==0?5:0);
            BigDecimal price=p.price.multiply(BigDecimal.valueOf(100-discount)).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP).max(p.cost);
            lines.add(new Sale(p,qty,price,p.cost));
        }return lines;
    }
    private static Map<String,Boolean> existing(Connection c,String table,String key)throws SQLException{
        Map<String,Boolean> found=new HashMap<>();
        try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT "+key+",IsSynthetic FROM dbo."+table+" WITH(UPDLOCK,HOLDLOCK) WHERE "+key+" LIKE 'M26%'")){
            while(r.next())found.put(r.getString(1).toUpperCase(Locale.ROOT),r.getBoolean(2));}
        return found;
    }
    private static boolean already(Map<String,Boolean> ids,String id)throws SQLException{
        Boolean b=ids.get(id);if(Boolean.FALSE.equals(b))throw new SQLException("Trùng mã vận hành: "+id+". Không ghi đè.");return Boolean.TRUE.equals(b);
    }
    private static void flush(PreparedStatement p)throws SQLException{p.executeBatch();p.clearBatch();}
    static void acquireDemoLock(Connection c) throws SQLException {
        // SQL Server releases session-owned locks when this dedicated connection closes,
        // including after commit, rollback or a failed seed. Never bypass a failed lock.
        if (!c.getAutoCommit()) throw new SQLException("DEMO lock must be acquired before the JDBC transaction.");
        try (CallableStatement lock = c.prepareCall("{? = call sys.sp_getapplock(?,?,?,?,?)}")) {
            lock.registerOutParameter(1, Types.INTEGER);
            lock.setString(2, "TechStoreDemo2026");
            lock.setString(3, "Exclusive");
            lock.setString(4, "Session");
            lock.setInt(5, 60000);
            lock.setString(6, "public");
            lock.setQueryTimeout(75);
            lock.execute();
            int result = lock.getInt(1);
            if (lock.wasNull()) throw new SQLException("sp_getapplock returned NULL; DEMO aborted.");
            if (result < 0) {
                String reason = switch(result) {
                    case -1 -> "timeout: another session may be seeding; close other DEMO launchers";
                    case -2 -> "lock request cancelled";
                    case -3 -> "deadlock victim";
                    case -999 -> "invalid call or database principal/permissions; inspect SQL Server";
                    default -> "unexpected lock return code";
                };
                throw new SQLException("DEMO sp_getapplock rc="+result+"; "+reason, "HY000", result);
            }
            System.out.println("[DEMO LOCK] PASS: session lock acquired (rc="+result+").");
        }
    }
    public static Report seed() throws Exception {
        try(Connection c=Db.open()){
            // Db.open() creates a dedicated physical connection, not a pooled one.
            // Acquire a session lock before any transaction; JDBC may defer BEGIN TRAN.
            acquireDemoLock(c);
            c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            c.setAutoCommit(false);
            try{
                List<Product> products=new ArrayList<>();
                try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT MaSP,DanhMuc,GiaBan,GiaNhap FROM dbo.DemoProducts WHERE IsDemo=1 ORDER BY MaSP")){
                    while(r.next()){
                        String sku=r.getString(1),cat=Objects.toString(r.getString(2),"");BigDecimal price=r.getBigDecimal(3),cost=r.getBigDecimal(4);
                        if(price==null||price.signum()<=0)price=examplePrice(sku,cat);
                        if(cost==null||cost.signum()<=0||cost.compareTo(price)>0)cost=price.multiply(BigDecimal.valueOf(72+Math.floorMod(sku.hashCode(),19))).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);
                        products.add(new Product(sku,cat,price,cost));
                    }
                }
                if(products.isEmpty())throw new SQLException("Chưa có SKU DEMO.");
                try(Statement ddl=c.createStatement()){
                    ddl.executeUpdate("IF OBJECT_ID(N'dbo.Demo2026StockIn',N'U') IS NULL CREATE TABLE dbo.Demo2026StockIn("+
                        "MaPhieu varchar(40) NOT NULL PRIMARY KEY,MaSP varchar(20) NOT NULL REFERENCES dbo.DemoProducts(MaSP),"+
                        "Ngay date NOT NULL,SoLuong int NOT NULL CHECK(SoLuong>0),Loai varchar(12) NOT NULL CHECK(Loai IN ('OPEN','IN')),"+
                        "GiaNhap decimal(18,0) NOT NULL CHECK(GiaNhap>=0),IsSynthetic bit NOT NULL DEFAULT(1) CHECK(IsSynthetic=1))");
                }
                // Isolated supplier master and SKU mapping; the live supplier table has no DEMO flag.
                try(Statement ddl=c.createStatement()){
                    ddl.executeUpdate("IF OBJECT_ID(N'dbo.Demo2026Suppliers',N'U') IS NULL CREATE TABLE dbo.Demo2026Suppliers(MaNCC varchar(20) NOT NULL PRIMARY KEY,TenNCC nvarchar(160) NOT NULL,IsSynthetic bit NOT NULL DEFAULT(1) CHECK(IsSynthetic=1))");
                    ddl.executeUpdate("IF OBJECT_ID(N'dbo.Demo2026ProductSuppliers',N'U') IS NULL CREATE TABLE dbo.Demo2026ProductSuppliers(MaSP varchar(20) NOT NULL PRIMARY KEY REFERENCES dbo.DemoProducts(MaSP),MaNCC varchar(20) NOT NULL REFERENCES dbo.Demo2026Suppliers(MaNCC))");
                }
                try(PreparedStatement p=c.prepareStatement("IF NOT EXISTS(SELECT 1 FROM dbo.Demo2026Suppliers WHERE MaNCC=?) INSERT INTO dbo.Demo2026Suppliers(MaNCC,TenNCC) VALUES(?,?)")){
                    for(int i=1;i<=SUPPLIER_COUNT;i++){String id=String.format(Locale.ROOT,"M26NCC%02d",i);Db.bind(p,id,id,"Nhà phân phối mô phỏng "+i);p.addBatch();}flush(p);
                }
                try(PreparedStatement p=c.prepareStatement("IF NOT EXISTS(SELECT 1 FROM dbo.Demo2026ProductSuppliers WHERE MaSP=?) INSERT INTO dbo.Demo2026ProductSuppliers(MaSP,MaNCC) VALUES(?,?)")){
                    for(int i=0;i<products.size();i++){String sku=products.get(i).sku;Db.bind(p,sku,sku,String.format(Locale.ROOT,"M26NCC%02d",1+i%SUPPLIER_COUNT));p.addBatch();}flush(p);
                }
                Map<String,Boolean> customers=existing(c,"DemoCustomers","MaKH");
                try(PreparedStatement p=c.prepareStatement("INSERT INTO dbo.DemoCustomers(MaKH,HoTen,Email,IsSynthetic) VALUES(?,?,NULL,1)")){
                    int pending=0;for(int i=1;i<=CUSTOMER_COUNT;i++){String id=customerCode(i);if(already(customers,id))continue;
                        Db.bind(p,id,"Khách hàng DEMO "+i);p.addBatch();if(++pending%500==0)flush(p);}flush(p);
                }
                Map<String,Boolean> orders=existing(c,"DemoOrders","MaDon");
                int newOrders=0,newLines=0,skipped=0;
                try(PreparedStatement head=c.prepareStatement("INSERT INTO dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai,IsSynthetic) VALUES(?,?,?,N'HOAN_THANH',1)");
                    PreparedStatement line=c.prepareStatement("INSERT INTO dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES(?,?,?,?,?)")){
                    for(int m=1;m<=12;m++)for(int n=1;n<=plannedOrders(m);n++){
                        String id=orderCode(m,n);if(already(orders,id)){skipped++;continue;}
                        Db.bind(head,id,customerCode(customerIndex(m,n)),java.sql.Date.valueOf(plannedDate(m,n)));head.addBatch();newOrders++;
                        for(Sale sale:basket(products,m,n)){Db.bind(line,id,sale.product.sku,sale.quantity,sale.price,sale.cost);line.addBatch();newLines++;}
                        if(newOrders%200==0){flush(head);flush(line);}
                    }flush(head);flush(line);
                }
                // Read actual committed-in-transaction facts, including previous V5.6 rows; never assume the plan equals the database.
                Map<String,int[]> sold=new HashMap<>(),received=new HashMap<>();Map<String,Integer> opening=new HashMap<>();Set<String> receiptIds=new HashSet<>();
                try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT d.MaSP,MONTH(o.Ngay),SUM(d.SoLuong) FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%' GROUP BY d.MaSP,MONTH(o.Ngay)")){
                    while(r.next())sold.computeIfAbsent(r.getString(1),k->new int[13])[r.getInt(2)]=r.getInt(3);
                }
                Set<String> productIds=new HashSet<>();for(Product p:products)productIds.add(p.sku);
                if(!productIds.containsAll(sold.keySet()))throw new SQLException("Có đơn DEMO M26 gắn SKU không còn là DEMO; cần đối soát trước.");
                try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT MaPhieu,MaSP,Ngay,SoLuong,Loai FROM dbo.Demo2026StockIn")){
                    while(r.next()){
                        String id=r.getString(1),sku=r.getString(2);LocalDate date=r.getDate(3).toLocalDate();int qty=r.getInt(4);receiptIds.add(id);
                        if(date.getYear()!=2026||date.getDayOfMonth()!=1||!productIds.contains(sku))throw new SQLException("Chứng từ DEMO ngoài phạm vi seeder: "+id);
                        if("OPEN".equals(r.getString(5))){if(date.getMonthValue()!=1)throw new SQLException("Tồn đầu sai kỳ: "+id);opening.merge(sku,qty,Math::addExact);}
                        else received.computeIfAbsent(sku,k->new int[13])[date.getMonthValue()]+=qty;
                    }
                }
                int stockEvents=0;
                try(PreparedStatement add=c.prepareStatement("INSERT INTO dbo.Demo2026StockIn(MaPhieu,MaSP,Ngay,SoLuong,Loai,GiaNhap,IsSynthetic) VALUES(?,?,?,?,?,?,1)")){
                    for(int i=0;i<products.size();i++){
                        Product p=products.get(i);int balance=opening.getOrDefault(p.sku,0);
                        if(balance==0 && !receiptIds.contains("M26O-"+p.sku) && opening(i)>0){balance=opening(i);stockEvents+=addReceipt(add,receiptIds,"M26O-"+p.sku,p,1,balance,"OPEN");}
                        int[] s=sold.getOrDefault(p.sku,new int[13]),r=received.getOrDefault(p.sku,new int[13]);
                        for(int m=1;m<=12;m++){
                            // Existing V5.6 receipts are credited first. Only add the shortfall; never duplicate or rewrite them.
                            int extra=Math.max(0,s[m]+target(i,m,s[m])-balance-r[m]);
                            if(extra>0){String prefix=String.format(Locale.ROOT,"M26E%02d-",m)+p.sku;String id=prefix;int k=1;while(receiptIds.contains(id))id=prefix+"-"+(k++);
                                stockEvents+=addReceipt(add,receiptIds,id,p,m,extra,"IN");}
                            balance+=r[m]+extra-s[m];if(balance<0)throw new SQLException("Tồn DEMO âm: "+p.sku+" tháng "+m);
                        }
                    }flush(add);
                }
                // Verify SQL rows (not just in-memory calculations) before committing.
                verify(c);
                c.commit();return new Report(newOrders,newLines,skipped,stockEvents,products.size());
            }catch(Exception ex){try{c.rollback();}catch(SQLException rollback){ex.addSuppressed(rollback);}throw ex;}
        }
    }
    private static int addReceipt(PreparedStatement p,Set<String> ids,String id,Product product,int m,int qty,String type)throws SQLException{
        if(!ids.add(id))throw new SQLException("Trùng phiếu DEMO: "+id);
        Db.bind(p,id,product.sku,java.sql.Date.valueOf(LocalDate.of(2026,m,1)),qty,type,product.cost);p.addBatch();return 1;
    }
    private static void verify(Connection c)throws SQLException{
        try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT MONTH(o.Ngay),COUNT(DISTINCT o.MaDon) FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon WHERE o.IsSynthetic=1 AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' AND o.MaDon LIKE 'M26%' GROUP BY MONTH(o.Ngay)")){
            int months=0;while(r.next()){months++;if(r.getInt(2)<plannedOrders(r.getInt(1)))throw new SQLException("Thiếu đơn đã hoàn thành tháng "+r.getInt(1));}if(months!=12)throw new SQLException("Thiếu tháng DEMO");}
        Audit2026.verify(c);
    }
    public static void main(String[] args){
        try{var catalog=BundledCatalog.importAfterConsent(System.out::println);var report=seed();System.out.println("DEMO 2026: catalog added="+catalog.added()+"; "+report);}
        catch(Exception e){System.err.println("DEMO 2026 FAILED: "+e.getMessage());
            for(Throwable t=e;t!=null;t=t.getCause())if(t instanceof SQLException sql){
                for(SQLException x=sql;x!=null;x=x.getNextException())System.err.println("[SQL] state="+x.getSQLState()+" code="+x.getErrorCode()+" message="+x.getMessage());
            }
            for(Throwable suppressed:e.getSuppressed())System.err.println("[ROLLBACK] "+suppressed.getMessage());
            System.exit(1);}
    }
}

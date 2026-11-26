package vn.techstore;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.math.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.text.*;
import java.time.*;
import java.util.*;
import java.util.List;

public final class Main extends JFrame {
    private static final Color NAVY=PremiumUI.NAV, BLUE=PremiumUI.BLUE, CYAN=new Color(14,172,219),
        BG=PremiumUI.PAGE, INK=PremiumUI.INK, MUTED=PremiumUI.SOFT, BORDER=PremiumUI.LINE;
    private final JPanel body=new JPanel(new BorderLayout());
    private final JLabel connection=new JLabel("CSDL: đang kết nối...");
    private final DecimalFormat money=new DecimalFormat("#,##0");
    private final Map<String,JButton> navigationButtons=new LinkedHashMap<>();
    private int navigationSequence=0;
    private volatile boolean dashboardSynthetic=false;
    private volatile boolean stockSynthetic=false;
    private volatile Boolean demoProductView=null,demoSupplierView=null;
    private volatile boolean startupDemoModeChecked=false;
    private volatile boolean stockProSynthetic=false;
    private volatile int stockProLeadDays=7,stockProReserveDays=7;
    private final List<String> chatHistory=new ArrayList<>();
    private final List<String> chatQuestions=new ArrayList<>();
    private String activePage="dashboard";
    private volatile int reportYear=LocalDate.now().getYear();
    private volatile PeriodReports.Grain reportGrain=PeriodReports.Grain.MONTH;
    private volatile LocalDate reportAnchor=LocalDate.now();
    private volatile boolean reportSynthetic=false;
    private volatile int aiLeadDays=7,aiSafetyDays=7;
    private volatile boolean aiSynthetic=false;
    private volatile int marketDays=90;
    private volatile boolean marketSynthetic=false;
    private static final String SQL_PRODUCTS="SELECT p.MaSP,p.TenSanPham,p.DanhMuc,p.ThuongHieu,p.GiaNhap,p.GiaBan,p.TonDau-COALESCE(s.sold,0),p.HinhAnhURL,p.MaNCC,p.BaoHanhThang,p.DangKinhDoanh,p.IsDemo FROM DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(d.SoLuong) sold FROM DemoOrderDetails d JOIN DemoOrders o ON o.MaDon=d.MaDon WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 GROUP BY d.MaSP) s ON s.MaSP=p.MaSP ORDER BY p.IsDemo,p.MaSP";
    private static final String SQL_STOCK="SELECT p.MaSP,p.TenSanPham,"+
        "CASE WHEN p.IsDemo=1 THEN NULL ELSE p.TonDau END,"+
        "CASE WHEN p.IsDemo=1 THEN NULL ELSE COALESCE(s.sold,0) END,"+
        "CASE WHEN p.IsDemo=1 THEN NULL ELSE p.TonDau-COALESCE(s.sold,0) END,"+
        "CASE WHEN p.IsDemo=1 THEN N'CHƯA KIỂM KÊ / DEMO' " +
        "WHEN p.TonDau-COALESCE(s.sold,0)<=0 THEN N'HẾT HÀNG' " +
        "WHEN p.TonDau-COALESCE(s.sold,0)<=5 THEN N'SẮP HẾT' ELSE N'CÒN HÀNG' END,"+
        "CASE WHEN p.IsDemo=1 THEN N'THAM KHẢO / DEMO' ELSE N'VẬN HÀNH' END " +
        "FROM DemoProducts p LEFT JOIN (SELECT d.MaSP,SUM(d.SoLuong) sold " +
        "FROM DemoOrderDetails d JOIN DemoOrders o ON o.MaDon=d.MaDon " +
        "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 GROUP BY d.MaSP) s " +
        "ON p.MaSP=s.MaSP ORDER BY p.IsDemo,p.MaSP";
    /** All sample stock movements are isolated from actual warehouse documents. */
    private static final String DEMO_BALANCE_CTE =
        "WITH B AS (SELECT p.MaSP,p.TenSanPham," +
        "COALESCE(r.Qty,0) InQty,COALESCE(s.Qty,0) SoldQty,"+
        "COALESCE(r.Qty,0)-COALESCE(s.Qty,0) Bal " +
        "FROM dbo.DemoProducts p " +
        "LEFT JOIN (SELECT MaSP,SUM(CAST(SoLuong AS bigint)) Qty FROM dbo.Demo2026StockIn " +
        "WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' GROUP BY MaSP) r ON r.MaSP=p.MaSP " +
        "LEFT JOIN (SELECT d.MaSP,SUM(CAST(d.SoLuong AS bigint)) Qty FROM dbo.DemoOrderDetails d " +
        "JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon WHERE o.IsSynthetic=1 " +
        "AND o.TrangThai=N'HOAN_THANH' AND o.Ngay>='20260101' AND o.Ngay<'20270101' " +
        "AND o.MaDon LIKE 'M26%' GROUP BY d.MaSP) s ON s.MaSP=p.MaSP " +
        "WHERE p.IsDemo=1) ";
    private static final String SQL_STOCK_DEMO=DEMO_BALANCE_CTE+
        "SELECT MaSP,TenSanPham,InQty,SoldQty,Bal,"+
        "CASE WHEN Bal<=0 THEN N'HẾT HÀNG (DEMO)' WHEN Bal<=5 THEN N'SẮP HẾT' " +
        "ELSE N'CÒN HÀNG (DEMO)' END,N'MÔ PHỎNG • KHÔNG PHẢI TỒN THỰC' " +
        "FROM B ORDER BY MaSP";
    private static boolean hasDemoStockTable() throws Exception {
        return Db.scalarLong("SELECT CASE WHEN OBJECT_ID(N'dbo.Demo2026StockIn',N'U') IS NULL THEN 0 ELSE 1 END")>0;
    }
    private static final String SQL_ORDERS="SELECT o.MaDon,o.Ngay,c.HoTen,o.TrangThai,"+
        "COUNT(d.MaSP),SUM(CAST(d.SoLuong AS bigint)*d.DonGia),"+
        "CASE WHEN o.IsSynthetic=1 THEN N'Trình diễn' ELSE N'VẬN HÀNH' END " +
        "FROM DemoOrders o JOIN DemoCustomers c ON o.MaKH=c.MaKH " +
        "JOIN DemoOrderDetails d ON o.MaDon=d.MaDon " +
        "GROUP BY o.MaDon,o.Ngay,c.HoTen,o.TrangThai,o.IsSynthetic " +
        "ORDER BY o.Ngay DESC";
    private static final String SQL_CUSTOMERS="SELECT MaKH,HoTen,Email,"+
        "CASE WHEN IsSynthetic=1 THEN N'Trình diễn' ELSE N'VẬN HÀNH' END " +
        "FROM DemoCustomers ORDER BY IsSynthetic,MaKH";
    private static final String SQL_SUPPLIERS="SELECT MaNCC,TenNCC,DienThoai,Email,DiaChi FROM DemoSuppliers ORDER BY MaNCC";
    private static final class PageData {
        List<Object[]> rows=List.of(),monthly=List.of(),ledgerEvents=List.of(),demoMonthlyStock=List.of(),demoJournal=List.of();
        long productCount,referenceCount,categoryCount,customerCount,orderCount,revenue,cost,stockCount,lowStockCount,itemsSold;
        int year; boolean synthetic; List<Object[]> top=List.of(),monthDetail=List.of(),categoriesSales=List.of(),categoriesInventory=List.of(),stockStatus=List.of(),brandSales=List.of(),stockRank=List.of(); PeriodReports.Result report; InventoryAdvisor.Result ai; MarketIntelligence.Result market; InventoryPro.Result stockPro;
    }
    // SQL is executed off the Swing Event Dispatch Thread. UI construction remains on EDT.
    private PageData loadPage(String key) throws Exception {
        PageData d=new PageData();
        switch(key){
            case "dashboard", "charts" -> {
                // A first-run user with DEMO data but no live orders should see
                // the labelled demo immediately after restarting the app.
                if("dashboard".equals(key) && !startupDemoModeChecked){
                    startupDemoModeChecked=true;
                    if(!dashboardSynthetic &&
                        Db.scalarLong("SELECT COUNT(*) FROM dbo.DemoOrders WHERE IsSynthetic=1 AND MaDon LIKE 'M26%' AND Ngay>='20260101' AND Ngay<'20270101'")>0 &&
                        Db.scalarLong("SELECT COUNT(*) FROM dbo.DemoOrders WHERE IsSynthetic=0 AND Ngay>='20260101' AND Ngay<'20270101'")==0){
                        dashboardSynthetic=true;reportYear=2026;stockSynthetic=true;
                        reportSynthetic=true;reportGrain=PeriodReports.Grain.MONTH; aiSynthetic=true; marketSynthetic=true; stockProSynthetic=true;
                        reportAnchor=Demo2026Seeder.AS_OF;
                    }
                }
                d.productCount=Db.scalarLong("SELECT COUNT(*) FROM DemoProducts WHERE IsDemo=?",dashboardSynthetic);
                d.referenceCount=Db.scalarLong("SELECT COUNT(*) FROM DemoProducts WHERE IsDemo=1");
                d.categoryCount=Db.scalarLong("SELECT COUNT(DISTINCT DanhMuc) FROM DemoProducts WHERE IsDemo=?",dashboardSynthetic);
                d.customerCount=Db.scalarLong("SELECT COUNT(*) FROM DemoCustomers WHERE IsSynthetic=? AND (IsSynthetic=0 OR MaKH LIKE 'M26KH%')",dashboardSynthetic);
                d.synthetic=dashboardSynthetic;d.year=d.synthetic?2026:reportYear;
                if(!d.synthetic){
                    d.stockCount=Db.scalarLong("SELECT COALESCE(SUM(CAST(TonDau AS bigint)),0) FROM DemoProducts WHERE IsDemo=0")-
                        Db.scalarLong("SELECT COALESCE(SUM(CAST(d.SoLuong AS bigint)),0) FROM DemoOrderDetails d JOIN DemoOrders o ON o.MaDon=d.MaDon JOIN DemoProducts p ON p.MaSP=d.MaSP WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 AND p.IsDemo=0");
                    d.lowStockCount=Db.scalarLong("SELECT COUNT(*) FROM DemoProducts p WHERE p.IsDemo=0 AND p.TonDau-(SELECT COALESCE(SUM(CAST(d.SoLuong AS bigint)),0) FROM DemoOrderDetails d JOIN DemoOrders o ON o.MaDon=d.MaDon WHERE d.MaSP=p.MaSP AND o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0)<=5");
                }
                if(d.synthetic){
                    d.stockCount=0;d.lowStockCount=0; // Never count demo as physically verified stock.
                    if(hasDemoStockTable()){
                        d.stockCount=Db.scalarLong(DEMO_BALANCE_CTE+"SELECT COALESCE(SUM(Bal),0) FROM B");
                        d.lowStockCount=Db.scalarLong(DEMO_BALANCE_CTE+"SELECT COUNT(*) FROM B WHERE Bal<=5");
                    }
                }
                d.monthDetail=Db.query("SELECT MONTH(o.Ngay),COUNT(DISTINCT o.MaDon),"+
                    "SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),"+
                    "SUM(CAST(d.SoLuong AS decimal(28,0))*d.GiaVon) "+
                    "FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON o.MaDon=d.MaDon "+
                    "WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR o.MaDon LIKE 'M26%') AND o.Ngay>=? AND o.Ngay<? "+
                    "GROUP BY MONTH(o.Ngay) ORDER BY MONTH(o.Ngay)",d.synthetic,java.sql.Date.valueOf(LocalDate.of(d.year,1,1)),java.sql.Date.valueOf(LocalDate.of(d.year+1,1,1)));
                d.monthly=new ArrayList<>();
                for(Object[] m:d.monthDetail){
                    d.monthly.add(new Object[]{m[0],m[3]});
                    d.orderCount=Math.addExact(d.orderCount,PeriodReports.asDecimal(m[1]).longValueExact());
                    d.itemsSold=Math.addExact(d.itemsSold,PeriodReports.asDecimal(m[2]).longValueExact());
                    d.revenue=Math.addExact(d.revenue,PeriodReports.asDecimal(m[3]).longValueExact());
                    d.cost=Math.addExact(d.cost,PeriodReports.asDecimal(m[4]).longValueExact());
                }
                d.top=Db.query("SELECT TOP 10 p.MaSP,p.TenSanPham,SUM(CAST(d.SoLuong AS bigint)),"+
                    "SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),"+
                    "SUM(CAST(d.SoLuong AS decimal(28,0))*(d.DonGia-d.GiaVon)) "+
                    "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
                    "JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE o.TrangThai=N'HOAN_THANH' "+
                    "AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR o.MaDon LIKE 'M26%') AND o.Ngay>=? AND o.Ngay<? GROUP BY p.MaSP,p.TenSanPham "+
                    "ORDER BY SUM(CAST(d.SoLuong AS bigint)) DESC,p.MaSP",d.synthetic,java.sql.Date.valueOf(LocalDate.of(d.year,1,1)),java.sql.Date.valueOf(LocalDate.of(d.year+1,1,1)));
                d.categoriesSales=Db.query("SELECT p.DanhMuc,COUNT(DISTINCT o.MaDon),"+
                    "SUM(CAST(d.SoLuong AS bigint)),SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia),"+
                    "SUM(CAST(d.SoLuong AS decimal(28,0))*(d.DonGia-d.GiaVon)) "+
                    "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon "+
                    "JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE o.TrangThai=N'HOAN_THANH' "+
                    "AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR o.MaDon LIKE 'M26%') AND o.Ngay>=? AND o.Ngay<? GROUP BY p.DanhMuc "+
                    "ORDER BY SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) DESC",d.synthetic,java.sql.Date.valueOf(LocalDate.of(d.year,1,1)),java.sql.Date.valueOf(LocalDate.of(d.year+1,1,1)));
                d.brandSales=Db.query("SELECT p.ThuongHieu,SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=? AND (o.IsSynthetic=0 OR o.MaDon LIKE 'M26%') AND o.Ngay>=? AND o.Ngay<? GROUP BY p.ThuongHieu ORDER BY SUM(CAST(d.SoLuong AS decimal(28,0))*d.DonGia) DESC",d.synthetic,java.sql.Date.valueOf(LocalDate.of(d.year,1,1)),java.sql.Date.valueOf(LocalDate.of(d.year+1,1,1)));
                if(d.synthetic&&hasDemoStockTable())d.stockRank=Demo2026View.products().stream().sorted(Comparator.comparingLong((Object[] r)->((Number)r[4]).longValue()).reversed()).limit(10).map(r->new Object[]{r[0],r[4]}).toList();
                d.categoriesInventory=Db.query("SELECT DanhMuc,COUNT(*) AS SKU FROM dbo.DemoProducts WHERE IsDemo=? GROUP BY DanhMuc ORDER BY COUNT(*) DESC,DanhMuc",d.synthetic);
                if(d.synthetic && d.year==2026 && hasDemoStockTable())d.demoMonthlyStock=Demo2026View.monthlyStock();
                if(d.synthetic && hasDemoStockTable())d.stockStatus=Db.query(DEMO_BALANCE_CTE+
                    "SELECT CASE WHEN Bal<=0 THEN N'Hết hàng' WHEN Bal<=5 THEN N'Sắp hết' " +
                    "ELSE N'Còn hàng' END AS Nhóm, COUNT(*) SKU FROM B GROUP BY " +
                    "CASE WHEN Bal<=0 THEN N'Hết hàng' WHEN Bal<=5 THEN N'Sắp hết' " +
                    "ELSE N'Còn hàng' END");
                if(!d.synthetic) d.stockStatus=Db.query("SELECT CASE WHEN stock.Remaining<=0 THEN N'Hết hàng' WHEN stock.Remaining<=5 THEN N'Sắp hết' ELSE N'Còn hàng' END AS Nhóm, COUNT(*) AS SKU " +
                    "FROM dbo.DemoProducts p OUTER APPLY (SELECT p.TonDau-COALESCE(SUM(d.SoLuong),0) AS Remaining " +
                    "FROM dbo.DemoOrderDetails d JOIN dbo.DemoOrders o ON o.MaDon=d.MaDon AND o.IsSynthetic=0 AND o.TrangThai=N'HOAN_THANH' " +
                    "WHERE d.MaSP=p.MaSP) stock WHERE p.IsDemo=0 GROUP BY " +
                    "CASE WHEN stock.Remaining<=0 THEN N'Hết hàng' WHEN stock.Remaining<=5 THEN N'Sắp hết' ELSE N'Còn hàng' END");
            }
            case "copilot", "schedule", "ml" -> { /* Local panels load only on explicit user action. */ }
            case "reports" -> d.report=PeriodReports.load(reportGrain,reportAnchor,reportSynthetic);
            case "ai" -> d.ai=InventoryAdvisor.load(aiLeadDays,aiSafetyDays,aiSynthetic);
            case "stockpro" -> d.stockPro=InventoryPro.load(stockProSynthetic,stockProLeadDays,stockProReserveDays);
            case "market" -> d.market=MarketIntelligence.load(marketDays,marketSynthetic);
            case "readiness" -> d.rows=ReadinessGate.fetchAuditRows();
            case "products" -> { d.synthetic=demoProductView==null?dashboardSynthetic:demoProductView; if(d.synthetic && hasDemoStockTable())d.rows=Demo2026View.products(); else {d.synthetic=false;d.rows=Db.query(SQL_PRODUCTS);} }
            case "categories" -> d.rows=Db.query("SELECT x.Name,COUNT(p.MaSP),"+
                "COALESCE(SUM(CASE WHEN p.IsDemo=0 THEN 1 ELSE 0 END),0),"+
                "COALESCE(SUM(CASE WHEN p.IsDemo=1 THEN 1 ELSE 0 END),0) " +
                "FROM (SELECT Name FROM DemoCategories UNION SELECT DISTINCT DanhMuc AS Name FROM DemoProducts) x " +
                "LEFT JOIN DemoProducts p ON p.DanhMuc=x.Name " +
                "GROUP BY x.Name ORDER BY x.Name");
            case "brands" -> d.rows=Db.query("SELECT x.Name,COUNT(p.MaSP),"+
                "COALESCE(SUM(CASE WHEN p.IsDemo=0 THEN 1 ELSE 0 END),0),"+
                "COALESCE(SUM(CASE WHEN p.IsDemo=1 THEN 1 ELSE 0 END),0) " +
                "FROM (SELECT Name FROM DemoBrands UNION SELECT DISTINCT ThuongHieu AS Name FROM DemoProducts) x " +
                "LEFT JOIN DemoProducts p ON p.ThuongHieu=x.Name " +
                "GROUP BY x.Name ORDER BY x.Name");
            case "suppliers" -> { d.synthetic=demoSupplierView==null?dashboardSynthetic:demoSupplierView; if(d.synthetic&&Db.scalarLong("SELECT CASE WHEN OBJECT_ID(N'dbo.Demo2026Suppliers',N'U') IS NULL THEN 0 ELSE 1 END")>0)d.rows=Db.query("SELECT n.MaNCC,n.TenNCC,COUNT(DISTINCT x.MaSP),COUNT(r.MaPhieu),COALESCE(SUM(CAST(r.SoLuong AS bigint)),0),COALESCE(SUM(CAST(r.SoLuong AS decimal(28,0))*r.GiaNhap),0) FROM dbo.Demo2026Suppliers n LEFT JOIN dbo.Demo2026ProductSuppliers x ON x.MaNCC=n.MaNCC LEFT JOIN dbo.Demo2026StockIn r ON r.MaSP=x.MaSP AND r.Loai='IN' GROUP BY n.MaNCC,n.TenNCC ORDER BY n.MaNCC");else {d.synthetic=false;d.rows=Db.query(SQL_SUPPLIERS);} }
            case "customers" -> d.rows=Db.query(SQL_CUSTOMERS);
            case "stock" -> {
                d.synthetic=stockSynthetic;
                d.rows=stockSynthetic?(hasDemoStockTable()?Db.query(SQL_STOCK_DEMO):List.of()):Db.query(SQL_STOCK);
            }
            case "ledger" -> { d.rows=StockLedger.reconcile(); d.ledgerEvents=StockLedger.recent(); if(hasDemoStockTable())d.demoJournal=Demo2026View.recentMovements(); }
            case "orders" -> d.rows=Db.query(SQL_ORDERS);
            case "receipts" -> {
                d.synthetic=stockSynthetic;
                if(stockSynthetic && hasDemoStockTable())
                    d.rows=Db.query("SELECT MaPhieu,MaSP,Ngay,SoLuong,GiaNhap,"+
                        "CASE WHEN Loai='OPEN' THEN N'TỒN ĐẦU GIẢ LẬP' ELSE N'NHẬP KHO MÔ PHỎNG' END " +
                        "FROM dbo.Demo2026StockIn WHERE IsSynthetic=1 AND Ngay>='20260101' AND Ngay<'20270101' ORDER BY Ngay DESC,MaPhieu");
                else d.rows=stockSynthetic?List.of():Db.query("SELECT MaPhieu,MaSP,Ngay,SoLuong,GiaNhap,GhiChu FROM DemoStockReceipts ORDER BY Ngay DESC");
            }
            default -> throw new IllegalArgumentException("Trang không hợp lệ: "+key);
        }
        return d;
    }

    public static void main(String[] args) {
        if(args.length>0&&"--report-job".equals(args[0])){
            System.exit(ScheduledReports.commandLine());return;
        }
        SwingUtilities.invokeLater(() -> {
            try { Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null); }
            catch(Exception ignored) { /* Swing fallback if FlatLaf not installed */ }
            try {
                PremiumUI.configure();
                new Main(java.util.Arrays.asList(args).contains("--demo-2026")).setVisible(true);
            }
            catch(Exception ex){JOptionPane.showMessageDialog(null,ex.getMessage(),"Lỗi khởi động",JOptionPane.ERROR_MESSAGE);}
        });
    }
    public Main(){this(false);}
    public Main(boolean demoLaunch) {
        super("TechStore Manager — Quản lý cửa hàng máy tính");
        if(demoLaunch){dashboardSynthetic=true;stockSynthetic=true;reportSynthetic=true;stockProSynthetic=true;marketSynthetic=true;aiSynthetic=true;reportYear=2026;reportAnchor=Demo2026Seeder.AS_OF;startupDemoModeChecked=true;}
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1360,820);setMinimumSize(new Dimension(1060,670));setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        JPanel nav=new JPanel(){@Override protected void paintComponent(Graphics g){
            Graphics2D gg=(Graphics2D)g.create();gg.setPaint(new GradientPaint(0,0,new Color(8,19,43),0,getHeight(),new Color(14,47,89)));
            gg.fillRect(0,0,getWidth(),getHeight());gg.dispose();}};
        nav.setOpaque(false);nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));nav.setBorder(new EmptyBorder(16,13,14,13));
        JLabel brand=new JLabel("  TECHSTORE");
        try{brand.setIcon(new ImageIcon(Main.class.getResource("/assets/icon-32.png")));}catch(Exception ignored){}
        brand.setForeground(Color.WHITE);brand.setFont(new Font("Segoe UI",Font.BOLD,22));
        brand.setBorder(new EmptyBorder(15,9,8,3));brand.setAlignmentX(Component.LEFT_ALIGNMENT);nav.add(brand);
        JLabel subtitle=new JLabel("    PREMIUM INVENTORY  /  V5.7.3");subtitle.setForeground(new Color(121,183,241));
        subtitle.setFont(new Font("Segoe UI",Font.BOLD,10));subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);nav.add(subtitle);
        nav.add(Box.createVerticalStrut(20));
        nav.add(Box.createVerticalStrut(4));
        navSection(nav,"BẢNG ĐIỀU HÀNH");
        navItem(nav,"Tổng quan","dashboard");
        navItem(nav,"Biểu đồ kho & doanh thu","charts");
        navItem(nav,"Báo cáo kinh doanh","reports");
        navItem(nav,"Báo cáo định kỳ","schedule");
        navSection(nav,"VẬN HÀNH CỬA HÀNG");
        navItem(nav,"Quản lý sản phẩm","products");
        navItem(nav,"Danh mục","categories");
        navItem(nav,"Thương hiệu","brands");
        navItem(nav,"Nhà cung cấp","suppliers");
        navItem(nav,"Khách hàng","customers");
        navItem(nav,"Đơn hàng","orders");
        navItem(nav,"Phiếu nhập kho","receipts");
        navItem(nav,"Tồn kho","stock");
        navItem(nav,"Nhật ký & đối chiếu","ledger");
        navSection(nav,"PHÂN TÍCH & HỖ TRỢ AI");
        navItem(nav,"Kho thông minh PRO","stockpro");
        navItem(nav,"AI Tồn kho","ai");
        navItem(nav,"AI Kinh doanh","market");
        navItem(nav,"Trợ lý quản lý","copilot");
        nav.add(Box.createVerticalGlue());
        JScrollPane navScroll=new JScrollPane(nav);navScroll.setBorder(null);navScroll.setPreferredSize(new Dimension(256,0));
        navScroll.getVerticalScrollBar().setUnitIncrement(20);navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(navScroll,BorderLayout.WEST);
        JPanel workspace=new JPanel(new BorderLayout());workspace.setBackground(BG);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(Color.WHITE);
        top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,BORDER),new EmptyBorder(17,27,17,27)));
        JPanel titleBlock=new JPanel();titleBlock.setOpaque(false);titleBlock.setLayout(new BoxLayout(titleBlock,BoxLayout.Y_AXIS));
        JLabel heading=new JLabel("TECHSTORE  /  INVENTORY MANAGEMENT");heading.setForeground(INK);heading.setFont(new Font("Segoe UI",Font.BOLD,18));
        JLabel secondary=new JLabel("Điều hành kho  •  Bán hàng  •  Phân tích dữ liệu");secondary.setForeground(MUTED);
        secondary.setFont(new Font("Segoe UI",Font.PLAIN,12));titleBlock.add(heading);titleBlock.add(secondary);
        top.add(titleBlock,BorderLayout.WEST);
        JPanel shortcuts=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,0));shortcuts.setOpaque(false);
        shortcuts.add(quickAction("Sản phẩm",()->showPage("products")));
        shortcuts.add(quickAction("Kho",()->showPage("stockpro")));
        shortcuts.add(quickAction("Hỏi trợ lý",()->showPage("copilot")));
        top.add(shortcuts,BorderLayout.EAST);
        workspace.add(top,BorderLayout.NORTH);
        body.setBackground(BG);body.setBorder(new EmptyBorder(20,25,22,25));workspace.add(body,BorderLayout.CENTER);
        JPanel statusBar=new JPanel(new BorderLayout(12,0));statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(new CompoundBorder(new MatteBorder(1,0,0,0,BORDER),new EmptyBorder(8,22,8,22)));
        connection.setFont(new Font("Segoe UI",Font.PLAIN,12));statusBar.add(connection,BorderLayout.WEST);
        workspace.add(statusBar,BorderLayout.SOUTH);
        add(workspace,BorderLayout.CENTER);
        String[] navigationShortcuts={"dashboard","products","stock","reports","copilot"};
        for(int i=0;i<navigationShortcuts.length;i++){
            String target=navigationShortcuts[i];String action="nav-"+target;
            getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_1+i,InputEvent.CTRL_DOWN_MASK),action);
            getRootPane().getActionMap().put(action,new AbstractAction(){
                @Override public void actionPerformed(ActionEvent e){showPage(target);}
            });
        }
        ScheduledReports.start();
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){ScheduledReports.stop();}});
        try (InputStream iconStream=Main.class.getResourceAsStream("/assets/icon-64.png")) {
            if(iconStream!=null) setIconImage(ImageIO.read(iconStream));
        } catch(IOException ignored) { /* A missing decorative icon must not break startup. */ }
        showPage("dashboard");
    }
    private void navSection(JPanel nav,String title){
        nav.add(Box.createVerticalStrut(17));
        JLabel label=new JLabel("  "+title);
        label.setFont(new Font("Segoe UI",Font.BOLD,10));
        label.setForeground(new Color(126,150,183));
        label.setBorder(new EmptyBorder(0,10,10,0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);nav.add(label);
    }
    private void navItem(JPanel nav,String title,String key){
        String clean=title;
        PremiumUI.Nav item=new PremiumUI.Nav(clean,key);
        item.setActionCommand(key);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setToolTipText(clean+" • truy cập nhanh bằng thanh bên trái");
        item.addActionListener(e->showPage(key));navigationButtons.put(key,item);
        nav.add(item);nav.add(Box.createVerticalStrut(4));
    }
    private JButton quickAction(String label,Runnable action){
        JButton b=new PremiumUI.Action(label,BLUE,true);
        b.addActionListener(e->action.run());return b;
    }
    private String compactVnd(long number){
        double magnitude=Math.abs((double)number);
        String out=magnitude>=1_000_000_000?String.format(new Locale("vi","VN"),"%.2f tỷ",number/1_000_000_000.0):
            magnitude>=1_000_000?String.format(new Locale("vi","VN"),"%.2f triệu",number/1_000_000.0):
            magnitude>=1_000?String.format(new Locale("vi","VN"),"%.1f nghìn",number/1_000.0):money.format(number);
        return out;
    }
    private JButton btn(String text,Runnable run){
        Color tone=text.equals("Xóa")?new Color(217,58,76):text.equals("Làm mới")?new Color(78,93,119):BLUE;
        JButton b=new PremiumUI.Action(text,tone,false);
        b.addActionListener(e->run.run());return b;
    }
    private JPanel page(String heading,String detail){
        JPanel p=new JPanel(new BorderLayout(0,18));p.setOpaque(false);
        JPanel h=new JPanel(new BorderLayout());h.setOpaque(false);
        JPanel titles=new JPanel();titles.setOpaque(false);titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));
        JLabel eyebrow=new JLabel("TECHSTORE  /  WORKSPACE");
        eyebrow.setForeground(BLUE);eyebrow.setFont(new Font("Segoe UI",Font.BOLD,10));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);titles.add(eyebrow);titles.add(Box.createVerticalStrut(5));
        JLabel t=new JLabel(heading);t.setForeground(INK);t.setFont(new Font("Segoe UI",Font.BOLD,27));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);titles.add(t);titles.add(Box.createVerticalStrut(3));
        JLabel sub=new JLabel(detail);sub.setForeground(MUTED);sub.setFont(new Font("Segoe UI",Font.PLAIN,12));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);titles.add(sub);
        h.add(titles,BorderLayout.WEST);p.add(h,BorderLayout.NORTH);return p;
    }
    private JPanel card(Component content){
        PremiumUI.Surface p=new PremiumUI.Surface(new BorderLayout());
        p.setBorder(new EmptyBorder(17,19,22,19));p.add(content);return p;
    }
    private JTable grid(DefaultTableModel model){JTable t=new JTable(model);t.setRowHeight(46);t.setShowVerticalLines(false);t.setShowHorizontalLines(false);t.setIntercellSpacing(new Dimension(0,0));t.setSelectionBackground(new Color(230,238,255));t.setSelectionForeground(INK);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);t.getTableHeader().setPreferredSize(new Dimension(0,45));t.getTableHeader().setBackground(new Color(238,244,253));t.getTableHeader().setForeground(INK);t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));t.setFillsViewportHeight(true);t.setFont(new Font("Segoe UI",Font.PLAIN,13));
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int column){
                JLabel l=(JLabel)super.getTableCellRendererComponent(table,value,selected,focus,row,column);
                l.setBorder(new EmptyBorder(0,12,0,12));l.setForeground(INK);
                if(!selected)l.setBackground(row%2==0?Color.WHITE:new Color(248,250,255));
                return l;
            }
        });
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for(int i=0;i<t.getColumnCount();i++){
            String name=t.getColumnName(i).toLowerCase(Locale.ROOT);
            int width=name.contains("sản phẩm")||name.contains("khách hàng")?270:
                      name.contains("mô tả")?280:name.contains("địa chỉ")?230:name.contains("url")?260:
                      name.contains("doanh thu")||name.contains("lợi nhuận")||name.contains("giá trị")?170:
                      name.equals("abc")||name.equals("xyz")?90:
                      Math.max(124,name.length()*10+30);
            t.getColumnModel().getColumn(i).setPreferredWidth(width);
        }
        // Preserve numeric cell types for sorting; presentation adds separators for readability.
        for(int col=0;col<t.getColumnCount();col++){
            if(Number.class.isAssignableFrom(t.getColumnClass(col))){
                DefaultTableCellRenderer formatted=new DefaultTableCellRenderer(){
                    private final DecimalFormat format=new DecimalFormat("#,##0.##");
                    @Override public void setValue(Object value){super.setValue(value instanceof Number?format.format(value):value);}
                };
                formatted.setHorizontalAlignment(SwingConstants.RIGHT);
                t.getColumnModel().getColumn(col).setCellRenderer(formatted);
            }
        }
        return t;}
    private DefaultTableModel model(String... names){return new DefaultTableModel(names,0){@Override public boolean isCellEditable(int r,int c){return false;} @Override public Class<?> getColumnClass(int c){for(int r=0;r<getRowCount();r++){Object v=getValueAt(r,c);if(v!=null)return v.getClass();}return Object.class;}};}
    private void showPage(String key){
        if(!SwingUtilities.isEventDispatchThread()) { SwingUtilities.invokeLater(()->showPage(key)); return; }
        activePage=key;
        navigationButtons.forEach((page,button)->{
            boolean selected=page.equals(key);
            if(button instanceof PremiumUI.Nav premium) premium.setActive(selected);
        });
        int request=++navigationSequence;
        currentTable=null;
        body.removeAll();
        connection.setText("● Đang tải dữ liệu SQL Server...");connection.setForeground(new Color(100,116,139));
        JPanel loading=page("Đang tải dữ liệu...","Truy vấn SQL Server đang thực hiện ở luồng nền");
        JProgressBar progress=new JProgressBar(); progress.setIndeterminate(true);
        loading.add(progress,BorderLayout.NORTH);body.add(loading,BorderLayout.CENTER);
        body.revalidate();body.repaint();
        new SwingWorker<PageData,Void>() {
            @Override protected PageData doInBackground() throws Exception { return Db.withReadSession(key.equals("dashboard")||key.equals("charts"),()->loadPage(key)); }
            @Override protected void done() {
                if(request!=navigationSequence) return; // Ignore stale page loads.
                body.removeAll();
                try {
                    PageData data=get();
                    if(key.equals("copilot")||key.equals("schedule")||key.equals("ml")){
                        connection.setText("● Sẵn sàng • chỉ truy vấn CSDL khi yêu cầu");connection.setForeground(MUTED);
                    }else{connection.setText("● Đã truy vấn SQL Server");connection.setForeground(new Color(18,130,76));}
                    switch(key){
                        case "dashboard" -> dashboard(data);
                        case "charts" -> chartCenter(data);
                        case "reports" -> reports(data);
                        case "copilot" -> copilot();
                        case "schedule" -> reportScheduler();
                        case "ml" -> mlEvaluationPage();
                        case "ai" -> inventoryAI(data);
                        case "stockpro" -> stockProPage(data);
                        case "market" -> marketPage(data);
                        case "readiness" -> readinessPage(data);
                        case "products" -> products(data);
                        case "categories" -> lookup("Danh mục sản phẩm","DanhMuc",data);
                        case "brands" -> lookup("Thương hiệu","ThuongHieu",data);
                        case "suppliers" -> suppliers(data);
                        case "customers" -> customers(data);
                        case "stock" -> stock(data);
                        case "ledger" -> stockLedgerPage(data);
                        case "orders" -> orders(data);
                        case "receipts" -> receipts(data);
                        default -> throw new IllegalArgumentException("Trang không tồn tại.");
                    }
                } catch(Exception ex) {
                    connection.setText("● Không truy vấn được CSDL");connection.setForeground(new Color(185,28,28));
                    Throwable cause=ex.getCause()==null?ex:ex.getCause();
                    JPanel error=page("Không tải được dữ liệu","Kiểm tra config.properties và chạy 00_CHAY_TECHSTORE_PREMIUM.bat");
                    JTextArea msg=new JTextArea(String.valueOf(cause.getMessage())+"\n\nXem README.md để thiết lập.\nKhông sử dụng dữ liệu giả thay cho kết nối SQL Server.");
                    msg.setEditable(false);msg.setLineWrap(true);msg.setWrapStyleWord(true);
                    msg.append("\n\nNếu SQL Server đã chạy, xem local-logs/AUTO_SQL_LAST_RUN.txt.\nKhông tạo hay xóa dữ liệu trong lần kết nối.");
                    error.add(card(new JScrollPane(msg)),BorderLayout.CENTER);
                    JPanel repair=new JPanel(new FlowLayout(FlowLayout.LEFT,12,4));repair.setOpaque(false);
                    repair.add(btn("Thử lại",()->showPage(key)));
                    repair.add(quickAction("Xem 128 SKU ngoại tuyến",()->showOfflineReferenceCatalog()));
                    error.add(repair,BorderLayout.SOUTH);
                    body.add(error,BorderLayout.CENTER);
                }
                // Long enterprise pages must scroll vertically at laptop-sized windows.
                // Existing scrollable tables remain scrollable inside their own panes.
                if (body.getComponentCount() == 1 && !"charts".equals(key)) {
                    Component completedPage=body.getComponent(0);
                    if (completedPage instanceof JComponent component) {
                        body.remove(completedPage);
                        body.add(makeVerticalPageScroll(component),BorderLayout.CENTER);
                    }
                }
                body.revalidate();body.repaint();
            }
        }.execute();
    }

    /**
     * Scroll the whole workspace, not just individual JTable components.
     * Tracks available width so it doesn't introduce a horizontal page scrollbar.
     * Does not change SQL, inventory or button handlers.
     */
    private static JScrollPane makeVerticalPageScroll(JComponent pageContent) {
        VerticalPageView view=new VerticalPageView(pageContent);
        JScrollPane scroll=new JScrollPane(view,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setWheelScrollingEnabled(true);
        scroll.getVerticalScrollBar().setUnitIncrement(28);
        scroll.getVerticalScrollBar().setBlockIncrement(240);
        return scroll;
    }

    private static final class VerticalPageView extends JPanel implements Scrollable {
        VerticalPageView(JComponent pageContent) {
            super(new BorderLayout());
            setOpaque(false);
            add(pageContent,BorderLayout.CENTER);
        }
        @Override public Dimension getPreferredScrollableViewportSize() {return getPreferredSize();}
        @Override public int getScrollableUnitIncrement(Rectangle rect,int orientation,int direction) {return 28;}
        @Override public int getScrollableBlockIncrement(Rectangle rect,int orientation,int direction) {
            return Math.max(80,rect.height-80);
        }
        @Override public boolean getScrollableTracksViewportWidth() {return true;}
        @Override public boolean getScrollableTracksViewportHeight() {
            Container parent=getParent();
            return parent instanceof JViewport && getPreferredSize().height <= parent.getHeight();
        }
    }

    /** Offline catalog is read-only; it never impersonates a successful SQL connection. */
    private void showOfflineReferenceCatalog(){
        if(!SwingUtilities.isEventDispatchThread()){SwingUtilities.invokeLater(this::showOfflineReferenceCatalog);return;}
        navigationSequence++;activePage="offline-catalog";
        body.removeAll();
        JPanel frame=page("Danh sách hàng hóa tham khảo", "128 SKU DEMO từ tệp đi kèm • Chưa ghi SQL • Giá và số lượng chưa kiểm kê");
        frame.add(buildOfflineInventoryList(),BorderLayout.CENTER);
        body.add(makeVerticalPageScroll(frame),BorderLayout.CENTER);
        navigationButtons.forEach((name,button)->{
            if(button instanceof PremiumUI.Nav nav)nav.setActive("products".equals(name));
        });
        connection.setText("● OFFLINE / CHỈ XEM — SQL Server chưa kết nối");
        connection.setForeground(new Color(202,100,30));
        body.revalidate();body.repaint();
    }
    /** Offline evaluation from independent Python pipeline; never mixes DEMO metrics with REAL. */
    private void mlEvaluationPage(){
        JPanel p=page("Kiểm định AI • Model Evaluation Lab",
            "So sánh baseline và Random Forest theo thời gian. Không phải bằng chứng hiệu quả kinh doanh thực tế.");
        JPanel content=new JPanel(new BorderLayout(0,12));content.setOpaque(false);
        JLabel warning=new JLabel("MÔ HÌNH THỬ NGHIỆM • chỉ dùng dữ liệu có nguồn xác định, không tự động đặt hàng");
        warning.setForeground(new Color(185,28,28));warning.setFont(new Font("Segoe UI",Font.BOLD,13));
        content.add(warning,BorderLayout.NORTH);
        DefaultTableModel metrics=model("Mô hình","Tập kiểm thử","MAE","RMSE","WAPE %","Bias","Mẫu","Nguồn");
        List<ForecastEvaluation.Metric> metricRows=new ArrayList<>();
        try{
            metricRows=ForecastEvaluation.read(ForecastEvaluation.DEFAULT_REPORT).stream()
                .filter(m->!"DEMO".equals(m.source())).toList();
            for(ForecastEvaluation.Metric m:metricRows)
                metrics.addRow(new Object[]{m.model(),m.split(),m.mae(),m.rmse(),
                    Double.isNaN(m.wape())?"KHÔNG XÁC ĐỊNH":m.wape(),m.bias(),m.observations(),m.source()});
        }catch(Exception ex){
            JLabel issue=new JLabel("Không đọc được metrics.csv: "+ex.getMessage());issue.setForeground(new Color(185,28,28));
            content.add(issue,BorderLayout.SOUTH);
        }
        if(metrics.getRowCount()==0){
            JTextArea empty=new JTextArea("CHƯA CÓ KẾT QUẢ ĐÁNH GIÁ AI\n\n"
                +"Hãy huấn luyện và đánh giá mô hình trên lịch sử bán hàng vận hành đủ độ dài.\n"
                +"Kết quả thử nghiệm cũ không được trình bày như độ chính xác sản xuất.\n"
                +"Không tự tạo MAE/RMSE hay khuyến nghị khi chưa train/test được.");
            empty.setEditable(false);empty.setLineWrap(true);empty.setWrapStyleWord(true);
            content.add(card(new JScrollPane(empty)),BorderLayout.CENTER);
        } else {
            ForecastEvaluation.Metric chosen=metricRows.stream().filter(m->m.split().equals("validation"))
                .min(Comparator.comparingDouble(ForecastEvaluation.Metric::mae)).orElseThrow();
            JPanel performance=new JPanel(new GridLayout(1,3,12,0));performance.setOpaque(false);
            performance.add(kpi("TỐT NHẤT TRÊN VALIDATION",chosen.model(),"Chưa được triển khai tự động",BLUE));
            performance.add(kpi("MAE / VALIDATION",String.format(Locale.ROOT,"%.4f",chosen.mae()),
                "Sai số trung bình / SKU-ngày",new Color(17,151,105)));
            performance.add(kpi("WAPE / VALIDATION",
                Double.isNaN(chosen.wape())?"KHÔNG XÁC ĐỊNH":String.format(Locale.ROOT,"%.1f%%",chosen.wape()),
                "Dữ liệu mẫu thưa; không dùng ra quyết định",new Color(185,28,28)));
            JPanel central=new JPanel(new BorderLayout(0,12));central.setOpaque(false);
            central.add(performance,BorderLayout.NORTH);
            JTabbedPane tabs=new PremiumUI.Tabs();
            tabs.addTab("Bảng đánh giá",card(new JScrollPane(grid(metrics))));
            Path chart=Path.of("ml","results","forecast_validation.png");
            if(Files.isRegularFile(chart) && !metricRows.isEmpty()){
                try{
                    BufferedImage image=ImageIO.read(chart.toFile());
                    if(image!=null){JLabel picture=new JLabel(new ImageIcon(image));picture.setHorizontalAlignment(SwingConstants.CENTER);
                        tabs.addTab("Actual vs Predicted",new JScrollPane(picture));}
                }catch(Exception ignored){ /* corrupted optional plot is not evaluation evidence */ }
            }
            central.add(tabs,BorderLayout.CENTER);
            content.add(central,BorderLayout.CENTER);
        }
        JPanel commands=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));commands.setOpaque(false);
        commands.add(btn("Làm mới",()->showPage("ml")));
        JLabel note=new JLabel("Đối chiếu phương pháp, provenance và tập train/validation/test tại docs/AI_EVALUATION_V4.md");
        note.setForeground(MUTED);commands.add(note);content.add(commands,BorderLayout.SOUTH);
        p.add(content,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private JPanel kpi(String name,String value,String note,Color accent){
        JPanel outer=new JPanel(new BorderLayout(0,7)){
            @Override protected void paintComponent(Graphics g){Graphics2D gg=(Graphics2D)g.create();
                gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                gg.setColor(new Color(25,53,92,10));gg.fillRoundRect(2,4,getWidth()-4,getHeight()-5,22,22);
                gg.setColor(Color.WHITE);gg.fillRoundRect(0,0,getWidth()-3,getHeight()-7,22,22);
                gg.setColor(BORDER);gg.drawRoundRect(0,0,getWidth()-3,getHeight()-7,22,22);
                gg.setColor(accent);gg.fillRoundRect(17,17,28,4,4,4);gg.dispose();}};
        outer.setOpaque(false);outer.setBorder(new EmptyBorder(18,19,13,14));
        JLabel title=new JLabel(name);title.setForeground(MUTED);title.setFont(new Font("Segoe UI",Font.BOLD,11));outer.add(title,BorderLayout.NORTH);
        JLabel number=new JLabel(value);number.setForeground(INK);number.setFont(new Font("Segoe UI",Font.BOLD,23));outer.add(number,BorderLayout.CENTER);
        JLabel foot=new JLabel(note);foot.setForeground(accent);foot.setFont(new Font("Segoe UI",Font.PLAIN,11));outer.add(foot,BorderLayout.SOUTH);
        return outer;
    }
    private JPanel dashboardSection(String title,JComponent content){
        JPanel panel=new JPanel(new BorderLayout(0,9));panel.setOpaque(false);
        JLabel heading=new JLabel(title);heading.setFont(new Font("Segoe UI",Font.BOLD,14));heading.setForeground(INK);
        panel.add(heading,BorderLayout.NORTH);panel.add(card(content),BorderLayout.CENTER);return panel;
    }
    private void dashboard(PageData data){
        JPanel p=page("Trung tâm điều hành cửa hàng","KPI và giao dịch đã hoàn thành • Đối chiếu với SQL Server");
        JPanel tools=new JPanel();tools.setOpaque(false);tools.setLayout(new BoxLayout(tools,BoxLayout.Y_AXIS));
        JPanel filtersLine=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));filtersLine.setOpaque(false);
        JPanel actionsLine=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));actionsLine.setOpaque(false);
        tools.add(filtersLine);tools.add(actionsLine);
        JSpinner year=new JSpinner(new SpinnerNumberModel(data.year,2000,2100,1));
        year.setEditor(new JSpinner.NumberEditor(year,"0"));
        JComboBox<String> scope=new JComboBox<>(new String[]{"Vận hành chính thức", "Trình diễn 2026"});
        scope.setSelectedIndex(data.synthetic?1:0);
        filtersLine.add(new JLabel("Năm"));filtersLine.add(year);filtersLine.add(new JLabel("Nguồn dữ liệu"));filtersLine.add(scope);
        JLabel demoMark=new JLabel(data.synthetic?"● TRÌNH DIỄN 2026":"● CHẾ ĐỘ VẬN HÀNH");
        demoMark.setForeground(data.synthetic?new Color(192,96,20):new Color(16,139,105));demoMark.setFont(new Font("Segoe UI",Font.BOLD,12));filtersLine.add(demoMark);
        filtersLine.add(btn("Áp dụng",()->{dashboardSynthetic=scope.getSelectedIndex()==1;reportYear=dashboardSynthetic?2026:(Integer)year.getValue();showPage("dashboard");}));
        filtersLine.add(btn("Xuất Excel",()->exportDashboard(data)));
        actionsLine.add(quickAction("Xem biểu đồ trực quan →",()->showPage("charts")));
        actionsLine.add(quickAction("Nạp danh mục 128 SKU",()->importBundledCatalog()));
        actionsLine.add(quickAction("Quản lý sản phẩm →",()->showPage("products")));
        actionsLine.add(quickAction("Khởi tạo dữ liệu 2026",()->{
            if(!confirm("Tạo 128 SKU tham khảo, 12.000 đơn, 3.000 khách hàng và tồn kho GIẢ LẬP từ 01–12/2026?\n"
                +"Tất cả giao dịch là mô phỏng, kể cả tháng 12/2026.\n"
                +"Chỉ dùng SKU DEMO; KHÔNG tạo doanh thu thật, KHÔNG xóa dữ liệu.\n"
                +"Thao tác không thay thế kiểm kê thật. Tiếp tục?"))return;
            runWrite("dashboard",()->{
                // Explicit consent above authorizes only INSERT of DEMO catalogue and
                // future simulation, never an edit of operational rows.
                ProductBatchImport.Report catalog=BundledCatalog.importAfterConsent(null);
                Demo2026Seeder.Report report=Demo2026Seeder.seed();
                dashboardSynthetic=true;stockSynthetic=true;reportYear=2026;demoProductView=null;demoSupplierView=null;
                reportSynthetic=true;reportGrain=PeriodReports.Grain.MONTH; aiSynthetic=true; marketSynthetic=true; stockProSynthetic=true;
                reportAnchor=Demo2026Seeder.AS_OF;
                return "ĐÃ TẠO TRÌNH DIỄN 2026 01–12/2026.\n"+
                    "Catalog thêm: "+catalog.added()+" SKU; DEMO đang có: "+report.products()+" SKU.\n"+
                    "Đơn mới: "+report.orders()+", dòng hàng: "+report.details()+
                    ", đơn đã có: "+report.skipped()+".\n"+
                    "Chứng từ tồn kho DEMO mới: "+report.stockEvents()+".\n"+
                    "Đang chuyển sang chế độ DEMO để biểu đồ hiện số liệu.";
            });
        }));
        if(data.productCount==0 && !data.synthetic)
            actionsLine.add(quickAction("128 tên hàng để tham khảo",this::showOfflineReferenceCatalog));
        JLabel note=new JLabel("Sản phẩm: "+data.productCount+" SKU  •  "+data.categoryCount+" danh mục  •  "+data.customerCount+
            " khách hàng  •  "+data.referenceCount+" SKU tham khảo  |  " +
            (data.synthetic?"Kỳ trình diễn 2026":"KPI chỉ tính vận hành thật."));note.setForeground(data.synthetic?new Color(190,90,23):MUTED);
        JPanel filter=new JPanel(new BorderLayout());filter.setOpaque(false);filter.add(tools,BorderLayout.NORTH);filter.add(note,BorderLayout.SOUTH);
        JPanel top=new JPanel(new BorderLayout(0,10));top.setOpaque(false);top.add(filter,BorderLayout.NORTH);
        long profit=data.revenue-data.cost;
        double margin=data.revenue==0?0:profit*100.0/data.revenue;
        long aov=data.orderCount==0?0:Math.round(data.revenue/(double)data.orderCount);
        JPanel cards=new JPanel(new GridLayout(2,4,11,11));cards.setOpaque(false);
        JPanel revenueKpi=kpi("DOANH THU",compactVnd(data.revenue)+" đ",(data.synthetic?"Năm ":"Năm ")+data.year,BLUE);
        revenueKpi.setToolTipText("Doanh thu đầy đủ: "+money.format(data.revenue)+" VND");cards.add(revenueKpi);
        JPanel profitKpi=kpi("LỢI NHUẬN GỘP",compactVnd(profit)+" đ","Chưa trừ chi phí vận hành",new Color(17,151,105));
        profitKpi.setToolTipText("Lãi gộp đầy đủ: "+money.format(profit)+" VND");cards.add(profitKpi);
        cards.add(kpi("ĐƠN HOÀN THÀNH",money.format(data.orderCount),"Bộ lọc đã chọn",new Color(127,87,216)));
        cards.add(kpi("SỐ LƯỢNG BÁN",money.format(data.itemsSold),"Sản phẩm trong đơn",CYAN));
        cards.add(kpi("BIÊN LÃI GỘP",String.format(Locale.ROOT,"%.1f%%",margin),"Tính từ giá vốn giao dịch",new Color(17,151,105)));
        JPanel aovKpi=kpi("GIÁ TRỊ ĐƠN TB",compactVnd(aov)+" đ","Chỉ đơn hoàn thành",new Color(127,87,216));
        aovKpi.setToolTipText("Giá trị đơn trung bình: "+money.format(aov)+" VND");cards.add(aovKpi);
        cards.add(kpi(data.synthetic?"TỒN KHO":"TỒN THEO SỔ",money.format(data.stockCount),data.synthetic?"Theo sổ trình diễn":"Cần kiểm kê trước vận hành",BLUE));
        cards.add(kpi("SKU SẮP/HẾT",money.format(data.lowStockCount),data.synthetic?"Ngưỡng cảnh báo ≤ 5":"Ngưỡng cảnh báo ≤ 5",new Color(227,116,36)));
        top.add(cards,BorderLayout.CENTER);
        JPanel topWrap=new JPanel(new BorderLayout(0,13));topWrap.setOpaque(false);
        topWrap.add(new PremiumUI.Hero(data.synthetic?"Trung tâm điều hành":"Trung tâm điều hành",data.synthetic?
            "Theo dõi hoạt động cửa hàng • Kỳ trình diễn 2026":
            "Theo dõi hoạt động cửa hàng và ra quyết định từ dữ liệu chính thức"),BorderLayout.NORTH);
        topWrap.add(top,BorderLayout.CENTER);
        if(data.productCount==0 || (data.synthetic && data.orderCount==0)){
            JLabel onboarding=new JLabel(data.synthetic && data.orderCount==0?
                "Chưa có giao dịch mô phỏng 2026. Bấm 'Khởi tạo dữ liệu 2026' để điền dữ liệu minh họa.":data.referenceCount==0?
                "Chưa có hàng vận hành trong SQL. Dùng 'Nạp danh mục 128 SKU' để có danh mục tham khảo, sau đó nhập hàng THỰC TẾ từ Excel.":
                "SQL đang có "+data.referenceCount+" SKU DEMO nhưng chưa có giao dịch. Bấm 'KHỞI TẠO DEMO 2026' để xem biểu đồ; không tự tạo doanh thu thật.");
            onboarding.setOpaque(true);onboarding.setBackground(new Color(231,242,255));onboarding.setForeground(new Color(25,71,129));
            onboarding.setBorder(new EmptyBorder(11,16,11,12));
            topWrap.add(onboarding,BorderLayout.SOUTH);
        }
        p.add(topWrap,BorderLayout.NORTH);
        JTabbedPane tabs=new PremiumUI.Tabs();tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.addTab("Xu hướng doanh thu",dashboardSection("Doanh thu theo tháng • VND",new DashboardTrend(data.monthDetail)));
        DefaultTableModel m=model("Tháng","Số đơn","Số lượng","Doanh thu","Giá vốn","Lãi gộp","Biên gộp %","TB/đơn");
        Map<Integer,Object[]> byMonth=new HashMap<>();for(Object[] row:data.monthDetail)byMonth.put(((Number)row[0]).intValue(),row);
        for(int month=1;month<=12;month++){
            Object[] r=byMonth.get(month);long orders=r==null?0:((Number)r[1]).longValue();
            long sold=r==null?0:((Number)r[2]).longValue();
            BigDecimal revenue=r==null?BigDecimal.ZERO:PeriodReports.asDecimal(r[3]);
            BigDecimal cost=r==null?BigDecimal.ZERO:PeriodReports.asDecimal(r[4]);
            BigDecimal gain=revenue.subtract(cost);
            m.addRow(new Object[]{String.format("Tháng %02d",month),orders,sold,revenue,cost,gain,
                 revenue.signum()==0?"—":gain.multiply(BigDecimal.valueOf(100)).divide(revenue,1,RoundingMode.HALF_UP)+"%",
                 orders==0?"—":revenue.divide(BigDecimal.valueOf(orders),0,RoundingMode.HALF_UP)});
        }
        tabs.addTab("Chi tiết 12 tháng",dashboardSection("Bảng đối chiếu doanh thu, giá vốn và biên lợi nhuận",new JScrollPane(grid(m))));
        DefaultTableModel topProducts=model("SKU","Tên sản phẩm","Đã bán","Doanh thu","Lãi gộp");
        for(Object[] row:data.top)topProducts.addRow(row);
        tabs.addTab("Top 10 sản phẩm",dashboardSection("Sản phẩm bán chạy và khả năng sinh lời",new JScrollPane(grid(topProducts))));
        DefaultTableModel byCat=model("Danh mục","Đơn có danh mục","SL bán","Doanh thu","Lãi gộp");
        for(Object[] row:data.categoriesSales)byCat.addRow(row);
        tabs.addTab("Theo danh mục",dashboardSection("So sánh hiệu quả kinh doanh từng nhóm hàng",new JScrollPane(grid(byCat))));
        p.add(tabs,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    /** Dedicated inventory analytics: real SQL for both modes, never conflates simulated and operational data. */
    private void chartCenter(PageData data){
        JPanel root=page("Biểu đồ kho & phân tích doanh thu",
            "Theo dõi kinh doanh và tồn kho theo năm.");
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,12,3));controls.setOpaque(false);
        JComboBox<String> scope=new JComboBox<>(new String[]{"Vận hành", "Trình diễn 2026"});scope.setSelectedIndex(data.synthetic?1:0);
        JSpinner year=new JSpinner(new SpinnerNumberModel(data.year,2000,2100,1));
        year.setEditor(new JSpinner.NumberEditor(year,"0"));
        controls.add(new JLabel("Năm"));controls.add(year);controls.add(new JLabel("Nguồn số liệu"));controls.add(scope);
        controls.add(btn("Xem biểu đồ",()->{dashboardSynthetic=scope.getSelectedIndex()==1;reportYear=dashboardSynthetic?2026:(Integer)year.getValue();showPage("charts");}));
        controls.add(btn("Tổng quan",()->showPage("dashboard"))); controls.add(btn("Xuất Excel",()->exportDashboard(data)));
        JLabel label=new JLabel(data.synthetic?"● TRÌNH DIỄN 2026": "● BIỂU ĐỒ DỮ LIỆU VẬN HÀNH");
        label.setFont(new Font("Segoe UI",Font.BOLD,11));label.setForeground(data.synthetic?new Color(189,92,18):new Color(15,133,101));controls.add(label);
        List<String> months=new ArrayList<>();List<Double> revenues=new ArrayList<>(),units=new ArrayList<>(),profits=new ArrayList<>(),orders=new ArrayList<>(),inbound=new ArrayList<>(),balances=new ArrayList<>();
        Map<Integer,Object[]> stockMonths=new HashMap<>();for(Object[] r:data.demoMonthlyStock)stockMonths.put(((Number)r[0]).intValue(),r);
        Map<Integer,Object[]> lookup=new HashMap<>();for(Object[] row:data.monthDetail)lookup.put(((Number)row[0]).intValue(),row);
        for(int month=1;month<=12;month++){
            months.add("T"+month);Object[] row=lookup.get(month);
            revenues.add(row==null?0:PeriodReports.asDecimal(row[3]).doubleValue());
            units.add(row==null?0:((Number)row[2]).doubleValue());
            profits.add(row==null?0:PeriodReports.asDecimal(row[3]).subtract(PeriodReports.asDecimal(row[4])).doubleValue());
            orders.add(row==null?0:((Number)row[1]).doubleValue());
            Object[] stockRow=stockMonths.get(month);inbound.add(stockRow==null?0:((Number)stockRow[1]).doubleValue());balances.add(stockRow==null?0:((Number)stockRow[3]).doubleValue());
        }
        List<String> skuLabels=new ArrayList<>(),categoryLabels=new ArrayList<>(),stockLabels=new ArrayList<>();
        List<Double> skuCount=new ArrayList<>(),categoryCount=new ArrayList<>(),stockCount=new ArrayList<>();
        for(Object[] row:data.top){skuLabels.add(String.valueOf(row[0]));skuCount.add(((Number)row[2]).doubleValue());}
        double otherCategories=0;for(Object[] row:data.categoriesInventory){if(categoryLabels.size()<7){categoryLabels.add(String.valueOf(row[0]));categoryCount.add(((Number)row[1]).doubleValue());}else otherCategories+=((Number)row[1]).doubleValue();}if(otherCategories>0){categoryLabels.add("Khác");categoryCount.add(otherCategories);}
        for(Object[] row:data.stockStatus){stockLabels.add(String.valueOf(row[0]));stockCount.add(((Number)row[1]).doubleValue());}
        JPanel charts=new JPanel(new GridLayout(0,2,12,12));charts.setOpaque(false);
        
        charts.add(new MarketCharts(MarketCharts.Style.AREA,"Doanh thu từng tháng (VND)",months,revenues));
        charts.add(new MarketCharts(MarketCharts.Style.VERTICAL,"Số sản phẩm bán mỗi tháng",months,units));
        charts.add(new MarketCharts(MarketCharts.Style.HORIZONTAL,"Top SKU bán chạy nhất",skuLabels,skuCount));
        charts.add(new MarketCharts(MarketCharts.Style.DONUT,"Cơ cấu SKU theo danh mục",categoryLabels,categoryCount));
        if(profits.stream().allMatch(v->v>=0))charts.add(new MarketCharts(MarketCharts.Style.AREA,"Lợi nhuận gộp từng tháng (VND)",months,profits));
        charts.add(new MarketCharts(MarketCharts.Style.VERTICAL,"Số đơn hoàn thành mỗi tháng",months,orders));
        if(!data.demoMonthlyStock.isEmpty()){
            charts.add(new MarketCharts(MarketCharts.Style.VERTICAL,"Nhập kho mỗi tháng (đơn vị)",months,inbound));
            charts.add(new MarketCharts(MarketCharts.Style.LINE,"Tồn cuối tháng (đơn vị)",months,balances));
        }
        List<Double> costs=new ArrayList<>(),quarter=new ArrayList<>();List<String> qLabels=List.of("Q1","Q2","Q3","Q4");
        for(int m=1;m<=12;m++){Object[] r=lookup.get(m);costs.add(r==null?0:PeriodReports.asDecimal(r[4]).doubleValue());}
        for(int q=0;q<4;q++)quarter.add(revenues.subList(q*3,q*3+3).stream().mapToDouble(Double::doubleValue).sum());
        charts.add(new MarketCharts(MarketCharts.Style.AREA,"Giá vốn theo tháng (VND)",months,costs));
        charts.add(new MarketCharts(MarketCharts.Style.VERTICAL,"Doanh thu theo quý (VND)",qLabels,quarter));
        addRankChart(charts,"Doanh thu theo danh mục (Top 8)",data.categoriesSales,0,3);
        addRankChart(charts,"Doanh thu theo thương hiệu (Top 8)",data.brandSales,0,1);
        if(!data.stockRank.isEmpty())addRankChart(charts,"SKU tồn kho cao (Top 8)",data.stockRank,0,1);
        charts.setPreferredSize(new Dimension(1050,Math.max(300,((charts.getComponentCount()+1)/2)*300)));
        JPanel content=new JPanel(new BorderLayout(0,12));content.setOpaque(false);
        content.add(controls,BorderLayout.NORTH);content.add(charts,BorderLayout.CENTER);
        JLabel inventoryHeadline=new JLabel(data.synthetic?"Tồn kho • Nhập – xuất":"Theo dõi tình trạng tồn kho thực tế");
        inventoryHeadline.setFont(new Font("Segoe UI",Font.BOLD,13));inventoryHeadline.setForeground(INK);
        JPanel stockPanel=new JPanel(new BorderLayout(0,8));stockPanel.setOpaque(false);stockPanel.add(inventoryHeadline,BorderLayout.NORTH);
        if(!data.synthetic || !stockLabels.isEmpty()){
            MarketCharts chart=new MarketCharts(MarketCharts.Style.DONUT,data.synthetic?
                "Phân nhóm tồn kho":"Tình trạng tồn theo số lượng SKU",stockLabels,stockCount);
            chart.setPreferredSize(new Dimension(620,250));stockPanel.add(chart,BorderLayout.CENTER);
        }else{
            JLabel disclaimer=new JLabel("Chưa có chứng từ kho DEMO. Nhấn KHỞI TẠO DEMO 2026 trên Tổng quan.");
            disclaimer.setFont(new Font("Segoe UI",Font.PLAIN,12));disclaimer.setForeground(MUTED);
            stockPanel.add(disclaimer,BorderLayout.CENTER);
        }
        content.add(stockPanel,BorderLayout.SOUTH);
        JScrollPane scroll=new JScrollPane(content);scroll.setBorder(null);scroll.getVerticalScrollBar().setUnitIncrement(24);
        root.add(scroll,BorderLayout.CENTER);body.add(root,BorderLayout.CENTER);
    }

    private void addRankChart(JPanel charts,String title,List<Object[]> rows,int label,int metric){
        List<String> names=new ArrayList<>();List<Double> values=new ArrayList<>();
        for(Object[] r:rows.stream().limit(8).toList()){double v=PeriodReports.asDecimal(r[metric]).doubleValue();if(v<0)continue;names.add(Objects.toString(r[label],"—"));values.add(v);}
        charts.add(new MarketCharts(MarketCharts.Style.HORIZONTAL,title,names,values));
    }

    /** PRO inventory is driven by real SQL rows and deliberately separates demo vs other sales. */
    private void stockProPage(PageData data){
        InventoryPro.Result r=data.stockPro;
        JPanel p=page("Kho thông minh PRO • ABC/XYZ",
            "Xếp hạng theo doanh thu 90 ngày, độ biến động 12 tuần và chất lượng danh mục. Không tự đặt hàng.");
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,9,4));controls.setOpaque(false);
        JComboBox<String> source=new JComboBox<>(new String[]{"Vận hành chính thức", "Trình diễn 2026"});
        source.setSelectedIndex(stockProSynthetic?1:0);
        JSpinner lead=new JSpinner(new SpinnerNumberModel(r.leadDays(),1,90,1));
        JSpinner reserve=new JSpinner(new SpinnerNumberModel(r.reserveDays(),0,90,1));
        controls.add(new JLabel("Nguồn doanh số"));controls.add(source);
        controls.add(new JLabel("Giao hàng (ngày)"));controls.add(lead);
        controls.add(new JLabel("Dự phòng (ngày)"));controls.add(reserve);
        controls.add(btn("Phân tích lại",()->{stockProSynthetic=source.getSelectedIndex()==1;
            stockProLeadDays=(Integer)lead.getValue();stockProReserveDays=(Integer)reserve.getValue();showPage("stockpro");}));
        controls.add(btn("Xuất Excel PRO",()->saveXlsx(InventoryPro.workbook(r),true)));
        JLabel warning=new JLabel(r.synthetic()?"Trình diễn 2026 • Chỉ tham khảo":
            "Nguồn: giao dịch vận hành  •  Doanh thu 90 ngày  •  Tồn kho theo sổ  •  Cần duyệt đề xuất");
        warning.setFont(new Font("Segoe UI",Font.PLAIN,12));warning.setForeground(MUTED);
        JPanel filters=new JPanel(new BorderLayout());filters.setOpaque(false);
        filters.add(controls,BorderLayout.NORTH);filters.add(warning,BorderLayout.SOUTH);
        JPanel cards=new JPanel(new GridLayout(1,4,10,8));cards.setOpaque(false);
        cards.add(kpi("DOANH THU 90 NGÀY",money.format(r.totalRevenue())+" đ","Theo nguồn được chọn",BLUE));
        cards.add(kpi("GIÁ TRỊ TỒN ƯỚC TÍNH",money.format(r.inventoryValue())+" đ","Giá nhập hiện tại; chỉ ước tính",new Color(17,151,105)));
        cards.add(kpi("SKU CẦN XEM XÉT",money.format(r.atRisk()),"Chỉ nhóm có đủ lịch sử",new Color(227,116,36)));
        cards.add(kpi("CẢNH BÁO DỮ LIỆU",money.format(r.qualityWarnings()),"Giá, tồn, nguồn hàng hoặc trạng thái",new Color(127,87,216)));
        JPanel header=new JPanel(new BorderLayout(0,10));header.setOpaque(false);
        header.add(filters,BorderLayout.NORTH);header.add(cards,BorderLayout.CENTER);
        Component heading=p.getComponent(0);JPanel top=new JPanel(new BorderLayout(0,12));top.setOpaque(false);
        top.add(heading,BorderLayout.NORTH);top.add(header,BorderLayout.CENTER);p.add(top,BorderLayout.NORTH);
        JTabbedPane tabs=new PremiumUI.Tabs();tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        DefaultTableModel detail=model("SKU","Sản phẩm","Tồn","Bán 90 ngày","Doanh thu","ABC","XYZ",
            "Ngày đủ hàng","Đề xuất nhập","Trạng thái","Lợi nhuận gộp","Danh mục","Hãng","Tuần có bán");
        DefaultTableModel quality=model("SKU","Sản phẩm","Vấn đề cần kiểm tra");
        int[][] matrix=new int[4][4];
        for(InventoryPro.Line l:r.lines()){
            var product=l.product();
            detail.addRow(new Object[]{product.sku(),product.name(),product.stock(),l.units90(),l.revenue90(),
                l.abc(),l.xyz(),l.coverageDays()==null?"—":Math.round(l.coverageDays()*10)/10.0,
                l.reorderQuantity()==null?"—":l.reorderQuantity(),l.status(),l.profit90(),
                product.category(),product.brand(),l.activeWeeks()});
            for(String note:l.warnings())quality.addRow(new Object[]{product.sku(),product.name(),note});
            int ai=switch(l.abc()){case "A" -> 0;case "B" -> 1;case "C" -> 2;default -> 3;};
            int xi=switch(l.xyz()){case "X" -> 0;case "Y" -> 1;case "Z" -> 2;default -> 3;};
            matrix[ai][xi]++;
        }
        tabs.addTab("Quyết định theo SKU",detail.getRowCount()==0?emptyState("Kho thông minh PRO",()->showPage("products")):
            dashboardSection("Doanh thu, phân lớp, tồn kho và khuyến nghị có kiểm soát",new JScrollPane(grid(detail))));
        DefaultTableModel matrixTable=model("Nhóm ABC","X (ổn định)","Y (biến động)","Z (rất biến động)","N/A (thiếu mẫu)","Tổng SKU");
        String[] classes={"A – đóng góp lớn","B – đóng góp vừa","C – đóng góp nhỏ","N/A – không có doanh thu"};
        for(int i=0;i<4;i++)matrixTable.addRow(new Object[]{classes[i],matrix[i][0],matrix[i][1],matrix[i][2],matrix[i][3],
            matrix[i][0]+matrix[i][1]+matrix[i][2]+matrix[i][3]});
        tabs.addTab("Ma trận ABC × XYZ",dashboardSection("Ưu tiên xem xét theo đóng góp doanh thu và mức ổn định",new JScrollPane(grid(matrixTable))));
        tabs.addTab("Chất lượng dữ liệu",dashboardSection("Các cảnh báo cần xử lý trước khi tin vào kết luận",new JScrollPane(grid(quality))));
        JTextArea guidance=new JTextArea("ABC: dựa trên tỷ trọng doanh thu 90 ngày đã hoàn thành, nhóm A/B/C theo mức tích lũy 80% và 95%.\n\n"
            +"XYZ: dựa trên hệ số biến thiên lượng bán ở 12 tuần gần nhất. Chỉ phân lớp khi có ít nhất 8 đơn vị bán và 4 tuần có phát sinh.\n\n"
            +"Số ngày đủ hàng: tồn / tốc độ bán 90 ngày; không áp dụng với sản phẩm thiếu lịch sử.\n\n"
            +"Đề xuất nhập: max(0, ceil(bán/ngày × (ngày giao hàng + dự phòng)) − tồn). Chỉ tham khảo, không tự đặt hàng.\n\n"
            +"Giá trị tồn sử dụng giá nhập HIỆN TẠI; không phải định giá kế toán hoặc giá vốn lịch sử.\n\n"
            +"Khảo sát thị trường và phân tích khách hàng không được suy ra từ dữ liệu thử nghiệm.\n\n"
            +"Mọi bảng này là phân tích định lượng, chưa phải mô hình ML được huấn luyện và chưa có kiểm thử tích hợp trên Windows.");
        guidance.setFont(new Font("Segoe UI",Font.PLAIN,15));guidance.setEditable(false);
        guidance.setLineWrap(true);guidance.setWrapStyleWord(true);guidance.setBorder(new EmptyBorder(12,12,12,12));
        tabs.addTab("Giải thích phương pháp",dashboardSection("Minh bạch dữ liệu và giới hạn dự báo",new JScrollPane(guidance)));
        p.add(tabs,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }

    private static final class DashboardTrend extends JPanel {
        private final List<Object[]> data;
        DashboardTrend(List<Object[]> data){this.data=data;setOpaque(false);setPreferredSize(new Dimension(750,280));}
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);
            Graphics2D gg=(Graphics2D)g.create();gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int left=66,right=getWidth()-24,top=24,bottom=getHeight()-42;int w=right-left,h=bottom-top;
            if(data.isEmpty()){
                gg.setColor(new Color(100,116,139));gg.setFont(new Font("Segoe UI",Font.PLAIN,15));
                gg.drawString("Chưa có giao dịch trong bộ lọc này. Chọn DEMO và tạo mẫu 12 tháng để xem biểu đồ.",30,90);
                gg.dispose();return;
            }
            double[] revenue=new double[12],profit=new double[12];
            Arrays.fill(revenue,Double.NaN);Arrays.fill(profit,Double.NaN);double high=1;
            for(Object[] r:data){int i=((Number)r[0]).intValue()-1;if(i>=0&&i<12){
                revenue[i]=PeriodReports.asDecimal(r[3]).doubleValue();
                profit[i]=PeriodReports.asDecimal(r[3]).subtract(PeriodReports.asDecimal(r[4])).doubleValue();
                high=Math.max(high,revenue[i]);}}
            gg.setFont(new Font("Segoe UI",Font.PLAIN,11));gg.setColor(new Color(145,157,178));
            for(int j=0;j<5;j++){int y=bottom-j*h/4;gg.setColor(new Color(232,238,246));gg.drawLine(left,y,right,y);
                gg.setColor(MUTED);gg.drawString(String.format(Locale.ROOT,"%.0fM",(high*j/4)/1_000_000.0),4,y+4);}
            for(int i=0;i<12;i++){int x=left+i*w/11;gg.setColor(MUTED);gg.drawString("T"+(i+1),x-8,bottom+18);}
            // Missing buckets are gaps, not automatically zero revenue.  Do not plot a fabricated collapse.
            gg.setColor(new Color(45,111,239,25));
            for(int i=0;i<12;){
                if(Double.isNaN(revenue[i])){i++;continue;}
                int start=i;while(i<12&&!Double.isNaN(revenue[i]))i++;int finish=i-1;
                java.awt.geom.Path2D area=new java.awt.geom.Path2D.Double();
                area.moveTo(left+start*w/11,bottom);
                for(int m=start;m<=finish;m++)area.lineTo(left+m*w/11,bottom-Math.max(0,revenue[m])/high*h);
                area.lineTo(left+finish*w/11,bottom);area.closePath();gg.fill(area);
            }
            for(int series=0;series<2;series++){
                double[] vals=series==0?revenue:profit;Color c=series==0?BLUE:new Color(22,164,126);
                gg.setColor(c);gg.setStroke(new BasicStroke(series==0?3.1f:2.3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                java.awt.geom.Path2D line=new java.awt.geom.Path2D.Double();boolean inLine=false;
                for(int i=0;i<12;i++){
                    if(Double.isNaN(vals[i])){inLine=false;continue;}
                    int x=left+i*w/11;int y=bottom-(int)Math.round(Math.max(0,vals[i])/high*h);
                    if(!inLine){line.moveTo(x,y);inLine=true;}else line.lineTo(x,y);
                }
                gg.draw(line);
                for(int i=0;i<12;i++){if(Double.isNaN(vals[i]))continue;
                    int x=left+i*w/11;int y=bottom-(int)Math.round(Math.max(0,vals[i])/high*h);
                    gg.fillOval(x-3,y-3,6,6);
                }
            }
            gg.setStroke(new BasicStroke(1));gg.setColor(BLUE);gg.fillOval(right-220,8,9,9);
            gg.setColor(INK);gg.drawString("Doanh thu",right-205,17);
            gg.setColor(new Color(22,164,126));gg.fillOval(right-110,8,9,9);
            gg.setColor(INK);gg.drawString("Lãi gộp",right-95,17);gg.dispose();
        }
    }
    private static String signedChange(java.math.BigDecimal current,java.math.BigDecimal previous){
        if(previous.signum()==0)return "Không có kỳ trước để so sánh";
        java.math.BigDecimal diff=current.subtract(previous).multiply(java.math.BigDecimal.valueOf(100))
            .divide(previous.abs(),1,java.math.RoundingMode.HALF_UP);
        return (diff.signum()>0?"+":"")+diff.stripTrailingZeros().toPlainString()+"% so với kỳ trước";
    }
    private void reports(PageData data){
        PeriodReports.Result r=data.report;
        JPanel p=page("Báo cáo theo ngày • tuần • tháng • quý • năm",
            "Có thể xem riêng giao dịch vận hành hoặc mô phỏng; không trộn dữ liệu DEMO với số liệu thật.");
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,7));controls.setOpaque(false);
        JComboBox<PeriodReports.Grain> grain=new JComboBox<>(PeriodReports.Grain.values());grain.setSelectedItem(r.grain());
        JTextField anchor=new JTextField(r.anchor().toString(),11);
        JComboBox<String> scope=new JComboBox<>(new String[]{"Vận hành chính thức", "Trình diễn 2026"});scope.setSelectedIndex(reportSynthetic?1:0);
        controls.add(new JLabel("Xem theo:"));controls.add(grain);
        controls.add(new JLabel("Ngày tham chiếu (yyyy-MM-dd):"));controls.add(anchor);
        controls.add(new JLabel("Nguồn dữ liệu:"));controls.add(scope);
        controls.add(btn("Lọc báo cáo",()->{
            try{LocalDate selected=LocalDate.parse(anchor.getText().trim());
                if(selected.getYear()<2000||selected.getYear()>2100)throw new IllegalArgumentException("Chọn năm 2000–2100");
                reportGrain=(PeriodReports.Grain)grain.getSelectedItem();reportAnchor=selected;
                reportSynthetic=scope.getSelectedIndex()==1;showPage("reports");
            }catch(Exception ex){warn("Ngày không hợp lệ. Nhập theo yyyy-MM-dd, ví dụ 2026-11-21.");}
        }));
        JPanel top=new JPanel(new BorderLayout(0,9));top.setOpaque(false);top.add(controls,BorderLayout.NORTH);
        JPanel stats=new JPanel(new GridLayout(1,4,10,0));stats.setOpaque(false);
        PeriodReports.Bucket b=r.selected();
        metric(stats,"DOANH THU KỲ",money.format(b.revenue())+" đ");
        metric(stats,"LỢI NHUẬN GỘP",money.format(b.profit())+" đ");
        metric(stats,"ĐƠN HOÀN THÀNH",String.valueOf(b.orders()));
        metric(stats,"SẢN PHẨM ĐÃ BÁN",String.valueOf(b.items()));top.add(stats,BorderLayout.CENTER);
        JLabel compare=new JLabel("Kỳ đang xem: "+b.label()+"    |    "+signedChange(b.revenue(),r.previous().revenue())+
                "    |    "+(r.synthetic()?"TRÌNH DIỄN 2026":"Nguồn vận hành"));
        compare.setForeground(new Color(71,85,105));top.add(compare,BorderLayout.SOUTH);
        p.add(top,BorderLayout.NORTH);
        JPanel content=new JPanel(new BorderLayout(0,10));content.setOpaque(false);
        content.add(card(new PeriodBarPanel(r.trend(),r.grain())),BorderLayout.NORTH);
        DefaultTableModel trend=model("Kỳ","Doanh thu","Giá vốn","Lãi gộp","Số đơn","Số lượng");
        for(PeriodReports.Bucket v:r.trend())trend.addRow(new Object[]{v.label(),v.revenue(),v.cost(),v.profit(),v.orders(),v.items()});
        JTable table=grid(trend);content.add(card(new JScrollPane(table)),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);
        actions.add(btn("Top sản phẩm",()->{
            DefaultTableModel m=model("Mã SP","Sản phẩm","SL","Doanh thu","Lãi gộp");
            for(Object[] row:r.top())m.addRow(row);
            JScrollPane pane=new JScrollPane(grid(m));pane.setPreferredSize(new Dimension(900,360));
            JOptionPane.showMessageDialog(this,pane,"Top sản phẩm trong kỳ",JOptionPane.PLAIN_MESSAGE);
        }));
        actions.add(btn("Xuất Excel theo kỳ",()->saveXlsx(PeriodReports.workbook(r),true)));
        content.add(actions,BorderLayout.SOUTH);
        p.add(content,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private final class PeriodBarPanel extends JPanel {
        private final List<PeriodReports.Bucket> rows;private final PeriodReports.Grain grain;
        PeriodBarPanel(List<PeriodReports.Bucket> rows,PeriodReports.Grain grain){this.rows=rows;this.grain=grain;setBackground(Color.WHITE);setPreferredSize(new Dimension(800,195));}
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
            try{g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(INK);g.setFont(new Font("Segoe UI",Font.BOLD,14));g.drawString("Xu hướng doanh thu / "+grain.label+" (VNĐ)",12,20);
                int w=getWidth(),h=getHeight(),left=38,right=w-16,top=38,bottom=h-34;
                java.math.BigDecimal max=java.math.BigDecimal.ONE;
                for(var b:rows)if(b.revenue().compareTo(max)>0)max=b.revenue();
                int n=Math.max(rows.size(),1),step=Math.max(1,(right-left)/n);
                for(int i=0;i<rows.size();i++){
                    var b=rows.get(i);int bar=(int)(b.revenue().doubleValue()/max.doubleValue()*Math.max(1,bottom-top));
                    int x=left+i*step+2;
                    g.setColor(i==rows.size()-1?new Color(6,182,212):BLUE);
                    if(bar>0)g.fillRoundRect(x,bottom-bar,Math.max(3,step-5),bar,4,4);
                    if(i%Math.max(1,n/7)==0||i==rows.size()-1){
                        g.setColor(new Color(90,105,123));g.setFont(new Font("Segoe UI",Font.PLAIN,10));
                        String label=grain==PeriodReports.Grain.DAY?""+b.start().getDayOfMonth():
                                     grain==PeriodReports.Grain.WEEK?"T"+(i+1):b.label();
                        g.drawString(label,x,bottom+15);
                    }
                }
            }finally{g.dispose();}
        }
    }
    private void inventoryAI(PageData data){
        InventoryAdvisor.Result r=data.ai;
        JPanel p=page("AI hỗ trợ phân tích tồn kho",
             "Mô hình "+InventoryAdvisor.MODEL_VERSION+" cục bộ; có thể xem DEMO riêng. Không tự tạo phiếu nhập.");
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,6));controls.setOpaque(false);
        JSpinner lead=new JSpinner(new SpinnerNumberModel(r.leadDays(),1,90,1));
        JSpinner reserve=new JSpinner(new SpinnerNumberModel(r.safetyDays(),0,90,1));
        controls.add(new JLabel("Thời gian nhập hàng (ngày):"));controls.add(lead);
        controls.add(new JLabel("Dự phòng (ngày):"));controls.add(reserve);
        JComboBox<String> sourceMode=new JComboBox<>(new String[]{"Vận hành chính thức", "Trình diễn 2026"});
        sourceMode.setSelectedIndex(aiSynthetic?1:0);
        controls.add(new JLabel("Nguồn:"));controls.add(sourceMode);
        controls.add(btn("Phân tích lại",()->{
            aiLeadDays=(Integer)lead.getValue();aiSafetyDays=(Integer)reserve.getValue();
            aiSynthetic=sourceMode.getSelectedIndex()==1;showPage("ai");
        }));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(controls,BorderLayout.NORTH);
        long suggested=r.advice().stream().filter(a->a.suggestedReorder()!=null&&a.suggestedReorder()>0).count();
        long insufficient=r.advice().stream().filter(a->a.suggestedReorder()==null).count();
        JPanel stats=new JPanel(new GridLayout(1,3,10,0));stats.setOpaque(false);
        metric(stats,"SKU ĐÃ PHÂN TÍCH",String.valueOf(r.advice().size()));
        metric(stats,"CẦN CÂN NHẮC NHẬP",String.valueOf(suggested));
        metric(stats,"THIẾU DỮ LIỆU",String.valueOf(insufficient));top.add(stats,BorderLayout.CENTER);
        p.add(top,BorderLayout.NORTH);
        DefaultTableModel m=model("SKU","Sản phẩm","Tồn","Bán 28 ngày","Dự báo/ngày","Đủ hàng (ngày)","Đề xuất nhập","Sai số MAE","Trạng thái");
        for(InventoryAdvisor.Advice a:r.advice())m.addRow(new Object[]{a.sku(),a.name(),r.synthetic()?a.onHand()+" (DEMO)":a.onHand(),a.units28(),
              a.suggestedReorder()==null?"—":String.format(Locale.ROOT,"%.3f",a.dailyForecast()),
              a.coverageDays()==null?"—":a.coverageDays(),
              a.suggestedReorder()==null?"—":a.suggestedReorder(),
              a.mae()==null?"—":String.format(Locale.ROOT,"%.3f",a.mae()),a.status()});
        JTable table=grid(m);table.setRowHeight(36);JScrollPane scroller=new JScrollPane(table);
        JPanel center=new JPanel(new BorderLayout(0,10));center.setOpaque(false);
        center.add(m.getRowCount()==0?emptyState("AI Tồn kho",()->showPage("products")):card(scroller),BorderLayout.CENTER);
        JTextArea note=new JTextArea("Phương pháp: 70% nhu cầu 28 ngày gần + 30% 28 ngày trước. " +
            "Đánh giá MAE/WAPE trên 14 ngày gần; quá ít giao dịch sẽ hiển thị ‘THIẾU DỮ LIỆU’. " +
            (r.synthetic()?"Trình diễn 2026 • Dự báo tham khảo, không tự nhập kho.":
                "Chỉ sử dụng lịch sử vận hành; khi thiếu dữ liệu không xuất khuyến nghị nhập tự động."));
        note.setLineWrap(true);note.setWrapStyleWord(true);note.setEditable(false);note.setRows(2);
        note.setBackground(new Color(239,246,255));note.setForeground(INK);note.setBorder(new EmptyBorder(9,12,9,12));
        center.add(note,BorderLayout.NORTH);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);
        actions.add(btn("Giải thích SKU đã chọn",()->{
            int row=table.getSelectedRow();if(row<0){warn("Chọn một sản phẩm trước.");return;}
            int idx=table.convertRowIndexToModel(row);InventoryAdvisor.Advice a=r.advice().get(idx);
            JTextArea detail=new JTextArea("Sản phẩm: "+a.sku()+" — "+a.name()+"\n"+a.reason()+"\n"+
               "MAE: "+(a.mae()==null?"chưa tính":String.format(Locale.ROOT,"%.3f",a.mae()))+
               "; WAPE: "+(a.wape()==null?"không xác định":String.format(Locale.ROOT,"%.1f%%",a.wape()*100)));
            detail.setEditable(false);detail.setWrapStyleWord(true);detail.setLineWrap(true);detail.setBackground(Color.WHITE);
            detail.setPreferredSize(new Dimension(620,170));
            JOptionPane.showMessageDialog(this,detail,"Giải thích và sai số dự báo",JOptionPane.INFORMATION_MESSAGE);
        }));
        actions.add(btn("Xuất AI ra Excel",()->saveXlsx(InventoryAdvisor.workbook(r),true)));
        center.add(actions,BorderLayout.SOUTH);p.add(center,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    /** Internal data ≠ representative external market survey; all SQL-loaded data comes from SwingWorker. */
    private void marketPage(PageData data){
        MarketIntelligence.Result r=data.market;
        JPanel p=page("AI Phân tích kinh doanh & kế hoạch marketing",
            "Đề xuất có giải thích dựa trên đơn hàng; khảo sát tự nguyện là nguồn riêng. Không tự giảm giá hay đặt hàng.");
        JPanel top=new JPanel(new BorderLayout(0,10));top.setOpaque(false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,7,3));controls.setOpaque(false);
        JComboBox<Integer> period=new JComboBox<>(new Integer[]{30,90,180});period.setSelectedItem(r.days());
        JComboBox<String> source=new JComboBox<>(new String[]{"Vận hành chính thức", "Trình diễn 2026"});
        source.setSelectedIndex(marketSynthetic?1:0);
        controls.add(new JLabel("Lịch sử:"));controls.add(period);controls.add(new JLabel("ngày"));
        controls.add(new JLabel("Nguồn:"));controls.add(source);
        controls.add(btn("Phân tích lại",()->{
            marketDays=(Integer)period.getSelectedItem();marketSynthetic=source.getSelectedIndex()==1;showPage("market");
        }));
        controls.add(btn("Xuất báo cáo Excel",()->saveXlsx(MarketIntelligence.workbook(r),true)));
        top.add(controls,BorderLayout.NORTH);
        if(marketSynthetic){JLabel simulation=new JLabel("● Trình diễn 2026 — KHÔNG DÙNG DỮ LIỆU NÀY ĐỂ RA QUYẾT ĐỊNH KINH DOANH");
            simulation.setForeground(new Color(173,87,14));simulation.setFont(new Font("Segoe UI",Font.BOLD,12));
            top.add(simulation,BorderLayout.SOUTH);}
        JPanel stats=new JPanel(new GridLayout(1,4,9,0));stats.setOpaque(false);
        long push=r.products().stream().filter(x->x.classification().contains("ĐẨY TỒN")||x.classification().contains("BÁN CHẬM")).count();
        long restock=r.products().stream().filter(x->x.classification().contains("ƯU TIÊN NHẬP")).count();
        metric(stats,"MÃ CẦN XỬ LÝ TỒN",String.valueOf(push));
        metric(stats,"MÃ ƯU TIÊN NHẬP",String.valueOf(restock));
        metric(stats,"PHẢN HỒI KHẢO SÁT",String.valueOf(r.surveyResponses()));
        metric(stats,"NHÓM TUỔI ĐỦ MẪU",String.valueOf(r.ageGroups().size()));
        top.add(stats,BorderLayout.CENTER);
        p.add(top,BorderLayout.NORTH);
        JTabbedPane tabs=new PremiumUI.Tabs();tabs.setFont(new Font("Segoe UI",Font.PLAIN,13));
        DefaultTableModel m=model("SKU","Sản phẩm","Nhóm hàng","Tồn","Bán trong kỳ","Doanh thu","Trạng thái","Ưu tiên","Gợi ý nhập");
        for(MarketIntelligence.Product a:r.products())m.addRow(new Object[]{a.sku(),a.name(),a.category(),a.stock(),a.sold(),a.revenue(),a.classification(),a.priority(),
            a.reorderSuggestion()==null?"Chưa đủ dữ liệu":a.reorderSuggestion()});
        JTable table=grid(m);table.setRowHeight(34);
        JPanel plans=new JPanel(new BorderLayout(8,8));plans.setBackground(Color.WHITE);
        plans.add(m.getRowCount()==0?emptyState("AI Kinh doanh",()->showPage("products")):new JScrollPane(table),BorderLayout.CENTER);
        JPanel actionButtons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionButtons.add(btn("Giải thích & kế hoạch SKU",()->{
            int selected=table.getSelectedRow();if(selected<0){warn("Chọn một sản phẩm trong danh sách.");return;}
            var insight=r.products().get(table.convertRowIndexToModel(selected));
            JTextArea area=new JTextArea("SKU: "+insight.sku()+" — "+insight.name()+"\n\n"+
              "NHẬN XÉT: "+insight.classification()+" ("+insight.priority()+")\n"+
              "CĂN CỨ: "+insight.explanation()+"\n\n"+
              "GỢI Ý MARKETING: "+insight.marketing()+"\n\n"+
              "TRẦN GIẢM GIÁ THAM KHẢO: "+(insight.safeDiscountPct()==null?"Chưa có cơ sở tính":"tối đa "+String.format(Locale.ROOT,"%.1f",insight.safeDiscountPct())+"%")+
              " — giữ tối thiểu 5% biên gộp dựa trên giá nhập hiện tại, chưa tính phí, thuế, vận chuyển. Cần duyệt trước khi áp dụng.");
            area.setFont(new Font("Segoe UI",Font.PLAIN,13));area.setLineWrap(true);area.setWrapStyleWord(true);
            area.setEditable(false);area.setRows(14);area.setColumns(68);
            JOptionPane.showMessageDialog(this,new JScrollPane(area),"Giải thích AI quy tắc — không tự thực hiện",JOptionPane.INFORMATION_MESSAGE);
        }));
        JLabel warning=new JLabel("Lưu ý: trạng thái & ý tưởng chỉ là gợi ý từ lịch sử bán; tồn kho là số hiện tại, không phải tồn tại ngày quá khứ.");
        warning.setForeground(new Color(99,109,128));
        JPanel footer=new JPanel(new BorderLayout());footer.setBackground(Color.WHITE);footer.add(actionButtons,BorderLayout.NORTH);footer.add(warning,BorderLayout.SOUTH);
        plans.add(footer,BorderLayout.SOUTH);
        tabs.addTab("Kế hoạch theo sản phẩm",plans);
        List<MarketingPlanner.Campaign> campaignList=MarketingPlanner.propose(r);
        DefaultTableModel campaigns=model("SKU","Mục tiêu","Chiến dịch","Kênh","Thời gian","Phê duyệt");
        for(var c:campaignList)campaigns.addRow(new Object[]{c.sku(),c.objective(),c.experiment(),c.channel(),c.duration(),c.approval()});
        JTable campaignTable=grid(campaigns);campaignTable.setRowHeight(32);
        JPanel marketing=new JPanel(new BorderLayout(8,8));marketing.setBackground(Color.WHITE);
        marketing.add(new JScrollPane(campaignTable),BorderLayout.CENTER);
        JPanel marketingButtons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        marketingButtons.add(btn("Xem kế hoạch chi tiết",()->{
            int selected=campaignTable.getSelectedRow();if(selected<0){warn("Chọn một chiến dịch dự thảo.");return;}
            var plan=campaignList.get(campaignTable.convertRowIndexToModel(selected));
            JTextArea detail=new JTextArea("SKU: "+plan.sku()+" — "+plan.name()+"\n"+
                "Mục tiêu: "+plan.objective()+"\n"+"Đề xuất thử nghiệm: "+plan.experiment()+"\n"+
                "Kênh: "+plan.channel()+"\n"+"Đối tượng: "+plan.audience()+"\n"+
                "Thời gian: "+plan.duration()+"\n"+"KPI: "+plan.kpi()+"\n"+
                "Trần giảm giá: "+plan.discountLimit()+"\n"+"Ngân sách: "+plan.budget()+"\n\n"+
                "Căn cứ: "+plan.evidence()+"\n\n"+plan.approval());
            detail.setEditable(false);detail.setWrapStyleWord(true);detail.setLineWrap(true);
            detail.setFont(new Font("Segoe UI",Font.PLAIN,13));detail.setRows(15);detail.setColumns(70);
            JOptionPane.showMessageDialog(this,new JScrollPane(detail),"Kế hoạch marketing — bản nháp",JOptionPane.INFORMATION_MESSAGE);
        }));
        marketingButtons.add(btn("Xuất kế hoạch Excel",()->saveXlsx(List.of(MarketingPlanner.worksheet(campaignList)),false)));
        marketing.add(marketingButtons,BorderLayout.SOUTH);
        tabs.addTab("Kế hoạch marketing",marketing);
        JPanel charts=new JPanel(new GridLayout(0,2,14,14));charts.setBackground(BG);
        charts.add(MarketCharts.salesTrend(r));charts.add(MarketCharts.categoryDonut(r));
        charts.add(MarketCharts.topProducts(r));charts.add(MarketCharts.ageGroups(r));
        charts.add(MarketCharts.survey(r));
        charts.add(MarketCharts.salesVolumeArea(r));
        charts.add(MarketCharts.ageCategoryHeatmap(r));
        JPanel chartWrap=new JPanel(new BorderLayout());chartWrap.setBackground(BG);chartWrap.add(charts,BorderLayout.NORTH);
        JScrollPane chartScroll=new JScrollPane(chartWrap);chartScroll.setBorder(null);
        chartScroll.getVerticalScrollBar().setUnitIncrement(20);
        tabs.addTab("Biểu đồ đa dạng",chartScroll);
        JPanel research=new JPanel(new BorderLayout(8,8));research.setBackground(Color.WHITE);
        JLabel details=new JLabel("Nhóm tuổi chỉ hiển thị khi ≥5 người mua khác nhau đồng ý cung cấp; khảo sát chỉ hiển thị nhóm ≥5 phản hồi.");
        details.setForeground(new Color(94,108,128));details.setBorder(new EmptyBorder(8,8,8,8));research.add(details,BorderLayout.NORTH);
        DefaultTableModel a=model("Nhóm tuổi tự khai","Số khách","Số lượng mua","Doanh thu");
        for(var seg:r.ageGroups())a.addRow(new Object[]{seg.label(),seg.buyers(),seg.units(),seg.revenue()});
        DefaultTableModel b=model("Danh mục quan tâm","Số phản hồi","Điểm quan tâm (1-5)");
        for(var surv:r.surveys())b.addRow(new Object[]{surv.category(),surv.responses(),String.format(Locale.ROOT,"%.2f",surv.meanInterest())});
        JPanel pair=new JPanel(new GridLayout(3,1,8,8));
        JPanel agePanel=new JPanel(new BorderLayout());agePanel.add(new JLabel("ĐỘ TUỔI KHÁCH MUA — KHÔNG SUY TỪ TÊN"),BorderLayout.NORTH);agePanel.add(new JScrollPane(grid(a)),BorderLayout.CENTER);
        JPanel surveyPanel=new JPanel(new BorderLayout());surveyPanel.add(new JLabel("KHẢO SÁT TỰ NGUYỆN — KHÔNG ĐẠI DIỆN THỊ TRƯỜNG BÊN NGOÀI"),BorderLayout.NORTH);surveyPanel.add(new JScrollPane(grid(b)),BorderLayout.CENTER);
        DefaultTableModel c=model("Nhóm tuổi","Danh mục","Khách mua","SL mua","Doanh thu");
        for(var ac:r.ageCategories())c.addRow(new Object[]{ac.group(),ac.category(),ac.buyers(),ac.units(),ac.revenue()});
        JPanel ageCategoryPanel=new JPanel(new BorderLayout());
        ageCategoryPanel.add(new JLabel("NHU CẦU THEO TUỔI VÀ DANH MỤC (chỉ hiển thị nhóm ≥5 khách)"),BorderLayout.NORTH);
        ageCategoryPanel.add(new JScrollPane(grid(c)),BorderLayout.CENTER);
        pair.add(agePanel);pair.add(ageCategoryPanel);pair.add(surveyPanel);research.add(pair,BorderLayout.CENTER);
        JPanel researchButtons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        researchButtons.add(btn("Nhập phản hồi khảo sát",()->addMarketSurvey()));
        researchButtons.add(btn("Khai báo nhóm tuổi có đồng ý",()->recordCustomerSegment()));
        research.add(researchButtons,BorderLayout.SOUTH);
        tabs.addTab("Nhóm tuổi & khảo sát",research);
        p.add(tabs,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    /** Survey form contains no names, birth dates, phone numbers or contact lists. */
    private void addMarketSurvey(){try{
        String[] categories=Db.query("SELECT Name FROM dbo.DemoCategories ORDER BY Name").stream().map(x->String.valueOf(x[0])).toArray(String[]::new);
        if(categories.length==0){warn("Chưa có danh mục để khảo sát.");return;}
        JComboBox<String> category=new JComboBox<>(categories);
        JComboBox<String> age=new JComboBox<>(new String[]{"Không cung cấp","18-24","25-34","35-44","45+"});
        JSpinner interest=new JSpinner(new SpinnerNumberModel(3,1,5,1));
        JCheckBox consent=new JCheckBox("Người trả lời tự nguyện đồng ý lưu dữ liệu khảo sát tổng hợp");
        JPanel f=new JPanel(new GridLayout(5,1,5,5));
        JPanel fields=new JPanel(new GridLayout(3,2,8,6));
        fields.add(new JLabel("Danh mục quan tâm"));fields.add(category);
        fields.add(new JLabel("Độ tuổi (tùy chọn)"));fields.add(age);
        fields.add(new JLabel("Mức quan tâm (1–5)"));fields.add(interest);
        f.add(fields);f.add(consent);
        JLabel remind=new JLabel("Không nhập dữ liệu tự bịa và gọi là khảo sát thị trường thật.");
        f.add(remind);f.add(new JLabel("Không lưu họ tên, số điện thoại hay ngày sinh."));
        if(JOptionPane.showConfirmDialog(this,f,"Thêm phản hồi khảo sát",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(!consent.isSelected())throw new IllegalArgumentException("Cần có sự đồng ý của người trả lời.");
        String group=age.getSelectedIndex()==0?null:age.getSelectedItem().toString();
        String ct=category.getSelectedItem().toString();int score=(Integer)interest.getValue();boolean demo=false;
        runWrite("market",()->{Db.update("INSERT INTO dbo.DemoMarketSurveys(AgeGroup,Category,InterestScore,IsSynthetic,Consent) VALUES(?,?,?,?,1)",group,ct,score,demo);return "Đã lưu phản hồi khảo sát ("+"vận hành"+").";});
    }catch(Exception ex){error(ex);}}
    private void recordCustomerSegment(){try{
        List<Object[]> customers=Db.query("SELECT MaKH,HoTen FROM dbo.DemoCustomers WHERE IsSynthetic=0 ORDER BY MaKH");
        if(customers.isEmpty()){warn("Chưa có khách hàng vận hành. Không được tự suy đoán độ tuổi khách hàng.");return;}
        JComboBox<String> select=new JComboBox<>();for(Object[] r:customers)select.addItem(r[0]+" — "+r[1]);
        JComboBox<String> age=new JComboBox<>(MarketIntelligence.AGE_GROUPS);
        JCheckBox consent=new JCheckBox("Khách hàng chủ động khai nhóm tuổi và đồng ý dùng để thống kê tổng hợp");
        JPanel f=new JPanel(new GridLayout(3,2,8,8));f.add(new JLabel("Khách hàng"));f.add(select);f.add(new JLabel("Nhóm tuổi"));f.add(age);f.add(new JLabel("Xác nhận đồng ý"));f.add(consent);
        if(JOptionPane.showConfirmDialog(this,f,"Ghi nhận nhóm tuổi tự nguyện",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(!consent.isSelected())throw new IllegalArgumentException("Không được thu thập nhóm tuổi nếu chưa có sự đồng ý.");
        String sku=customers.get(select.getSelectedIndex())[0].toString(),group=age.getSelectedItem().toString();
        runWrite("market",()->{Db.update("IF EXISTS(SELECT 1 FROM dbo.DemoCustomerSegments WHERE MaKH=?) "+
            "UPDATE dbo.DemoCustomerSegments SET AgeGroup=?,Consent=1,RecordedAt=SYSDATETIME() WHERE MaKH=? "+
            "ELSE INSERT INTO dbo.DemoCustomerSegments(MaKH,AgeGroup,Consent) VALUES(?,?,1)",sku,group,sku,sku,group);
            return "Đã lưu nhóm tuổi được khai báo tự nguyện.";});
    }catch(Exception ex){error(ex);}}
    private void copilot(){
        JPanel p=page("Trợ lý quản lý • hỏi dữ liệu bằng tiếng Việt",
            "V3.5 • SQL đối chiếu + Ollama/Qwen cục bộ • Không huấn luyện lại • Không tự thay đổi dữ liệu");
        JPanel header=new JPanel(new BorderLayout(8,5));header.setOpaque(false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));controls.setOpaque(false);
        JComboBox<String> source=new JComboBox<>(new String[]{"Vận hành chính thức","Trình diễn 2026"});
        source.setSelectedIndex(dashboardSynthetic?1:0);
        JComboBox<String> mode=new JComboBox<>(new String[]{"Tự động: Ollama → SQL","Chỉ SQL (không gọi LLM)","Ollama cục bộ (dự phòng SQL)"});
        mode.setSelectedIndex(switch(BusinessCopilot.configuredMode()){case SQL_ONLY->1;case OLLAMA_LOCAL->2;default->0;});
        controls.add(new JLabel("Nguồn:"));controls.add(source);
        controls.add(new JLabel("Chế độ:"));controls.add(mode);
        JButton verify=new JButton("Kiểm tra Ollama");controls.add(verify);
        header.add(controls,BorderLayout.NORTH);
        JLabel privacy=new JLabel("Chỉ dữ liệu tổng hợp được gửi tới Ollama trên 127.0.0.1; không gửi mật khẩu và không tự chạy SQL do AI tạo.");
        privacy.setForeground(MUTED);header.add(privacy,BorderLayout.SOUTH);
        verify.addActionListener(e->{verify.setEnabled(false);privacy.setText("Đang kiểm tra Ollama cục bộ...");
            new SwingWorker<String,Void>(){
                @Override protected String doInBackground()throws Exception{
                    Properties c=Db.config();int port=BusinessCopilot.parseInteger(c.getProperty("ollama.port","11434"),11434,1,65535);
                    OllamaLocalClient llm=new OllamaLocalClient(port,c.getProperty("ollama.model","qwen2.5:3b"),10);
                    return llm.checkInstalled();
                }
                @Override protected void done(){verify.setEnabled(true);try{privacy.setText(get());}
                    catch(Exception ex){privacy.setText("Không kết nối Ollama: hãy chạy 'ollama serve' hoặc chọn Chỉ SQL.");}}
            }.execute();
        });
        Component heading=p.getComponent(0);JPanel copilotHead=new JPanel(new BorderLayout(0,12));copilotHead.setOpaque(false);
        copilotHead.add(heading,BorderLayout.NORTH);copilotHead.add(header,BorderLayout.SOUTH);
        p.add(copilotHead,BorderLayout.NORTH);
        JTextArea transcript=new JTextArea();transcript.setEditable(false);transcript.setLineWrap(true);transcript.setWrapStyleWord(true);
        transcript.setFont(new Font("Segoe UI",Font.PLAIN,14));transcript.setBackground(Color.WHITE);
        transcript.setBorder(new EmptyBorder(16,20,18,20));
        if(chatHistory.isEmpty())chatHistory.add("TECHSTORE AI BUSINESS COPILOT V3.5\nTôi lấy số liệu từ SQL Server và có thể diễn giải bằng Qwen 3B cục bộ (nếu Ollama sẵn sàng). Không tự sửa dữ liệu.\n");
        transcript.setText(String.join("\n\n",chatHistory));transcript.setCaretPosition(transcript.getDocument().getLength());
        source.addActionListener(e->{chatHistory.clear();chatQuestions.clear();transcript.setText("Đã đổi nguồn dữ liệu. Hãy nhập câu hỏi mới.");});
        JScrollPane scroll=new JScrollPane(transcript);scroll.setBorder(new LineBorder(BORDER,1,true));p.add(scroll,BorderLayout.CENTER);
        JTextField entry=new JTextField();entry.putClientProperty("JTextField.placeholderText","Ví dụ: Top sản phẩm bán chạy tháng này và doanh thu?");
        JButton send=btn("Gửi câu hỏi",()->{});
        Runnable submit=()->{
            String q=entry.getText().trim();if(q.isBlank()){warn("Hãy nhập một câu hỏi.");return;}
            if(q.length()>500){warn("Câu hỏi tối đa 500 ký tự.");return;}
            boolean demo=source.getSelectedIndex()==1;
            BusinessCopilot.Mode requested=switch(mode.getSelectedIndex()){
                case 1->BusinessCopilot.Mode.SQL_ONLY;
                case 2->BusinessCopilot.Mode.OLLAMA_LOCAL;
                default->BusinessCopilot.Mode.AUTO;
            };
            List<String> context=List.copyOf(chatQuestions);
            entry.setText("");entry.setEnabled(false);send.setEnabled(false);source.setEnabled(false);
            chatHistory.add("BẠN  •  "+q);transcript.setText(String.join("\n\n",chatHistory)+"\n\nĐang truy vấn SQL Server...");
            new SwingWorker<String,Void>(){
                @Override protected String doInBackground()throws Exception{
                    return BusinessCopilot.local().answer(q,demo,requested,context).text();
                }
                @Override protected void done(){
                    try{chatHistory.add("TRỢ LÝ  •  "+get());chatQuestions.add(q);
                        while(chatQuestions.size()>3)chatQuestions.remove(0);
                    }
                    catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();
                        chatHistory.add("TRỢ LÝ  •  Không truy vấn được: "+Objects.toString(cause.getMessage(),"Không rõ lỗi")+"\nKhông có số liệu giả thay thế.");}
                    while(chatHistory.size()>25)chatHistory.remove(1);
                    transcript.setText(String.join("\n\n──────────────────────\n\n",chatHistory));
                    transcript.setCaretPosition(transcript.getDocument().getLength());entry.setEnabled(true);send.setEnabled(true);source.setEnabled(true);entry.requestFocusInWindow();
                }
            }.execute();
        };
        for(ActionListener listener:send.getActionListeners())send.removeActionListener(listener);
        send.addActionListener(e->submit.run());entry.addActionListener(e->submit.run());
        JPanel footer=new JPanel(new BorderLayout(0,10));footer.setOpaque(false);
        JPanel quick=new JPanel(new FlowLayout(FlowLayout.LEFT,6,1));quick.setOpaque(false);
        for(String sample:new String[]{"Doanh thu tháng này","Top bán chạy","Hàng sắp hết","Nên nhập mặt hàng nào?","Marketing đẩy tồn"}){
            JButton b=new JButton(sample);b.setFont(new Font("Segoe UI",Font.PLAIN,11));b.putClientProperty("JButton.buttonType","roundRect");
            b.addActionListener(e->entry.setText(sample));quick.add(b);
        }
        footer.add(quick,BorderLayout.NORTH);
        JPanel composer=new JPanel(new BorderLayout(8,0));composer.setOpaque(false);composer.add(entry,BorderLayout.CENTER);composer.add(send,BorderLayout.EAST);
        footer.add(composer,BorderLayout.CENTER);
        JLabel warning=new JLabel("Ollama chỉ diễn giải chứng cứ; SQL là nguồn số liệu gốc. Không tự giảm giá, nhập kho hoặc gửi quảng cáo.");warning.setForeground(MUTED);
        footer.add(warning,BorderLayout.SOUTH);p.add(footer,BorderLayout.SOUTH);
        body.add(p,BorderLayout.CENTER);
    }
    private void reportScheduler(){
        JPanel p=page("Báo cáo tự động & lịch xuất Excel",
            "Mỗi kỳ đã KẾT THÚC được xuất một lần • Chỉ chạy tự động khi bạn bật lịch • Có thể dùng Windows Task Scheduler");
        ScheduledReports.Settings cfg;
        try{cfg=ScheduledReports.load();}catch(Exception ex){error(ex);return;}
        JCheckBox enabled=new JCheckBox("Bật tự động xuất báo cáo theo lịch",cfg.enabled());enabled.setOpaque(false);
        JTextField time=new JTextField(cfg.time().toString(),6);
        JComboBox<String> source=new JComboBox<>(new String[]{"Vận hành chính thức"});source.setSelectedIndex(0);
        JPanel form=new JPanel(new GridLayout(0,2,16,12));form.setOpaque(false);
        form.add(new JLabel("Trạng thái"));form.add(enabled);
        form.add(new JLabel("Giờ dự kiến (HH:mm)"));form.add(time);
        form.add(new JLabel("Nguồn dữ liệu"));form.add(source);
        form.add(new JLabel("Thư mục xuất"));JTextField folder=new JTextField(ScheduledReports.HOME.toString());folder.setEditable(false);form.add(folder);
        EnumMap<PeriodReports.Grain,JCheckBox> boxes=new EnumMap<>(PeriodReports.Grain.class);
        JPanel options=new JPanel(new FlowLayout(FlowLayout.LEFT,14,6));options.setOpaque(false);
        for(PeriodReports.Grain g:PeriodReports.Grain.values()){
            JCheckBox cb=new JCheckBox(g.label,cfg.grains().contains(g));cb.setOpaque(false);options.add(cb);boxes.put(g,cb);
        }
        JPanel container=new JPanel(new BorderLayout(0,14));container.setOpaque(false);
        container.add(card(form),BorderLayout.NORTH);
        JPanel periods=new JPanel(new BorderLayout());periods.setOpaque(false);
        periods.add(new JLabel("Chọn các kỳ cần lập báo cáo:"),BorderLayout.NORTH);periods.add(card(options),BorderLayout.CENTER);
        container.add(periods,BorderLayout.CENTER);
        JPanel command=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));command.setOpaque(false);
        JTextArea status=new JTextArea("Lịch: "+(cfg.enabled()?"Đang bật":"Đang tắt")+"\nMục tiêu: xuất Excel sau khi mỗi kỳ kết thúc.\n"+
            "Khi ứng dụng đóng: cần thiết lập Windows Task Scheduler một lần; xem docs/HUONG_DAN_REPORT_SCHEDULER_V34.md.");
        status.setEditable(false);status.setFont(new Font("Segoe UI",Font.PLAIN,13));status.setLineWrap(true);status.setWrapStyleWord(true);
        status.setBackground(new Color(245,249,254));status.setBorder(new EmptyBorder(13,13,13,13));
        Runnable save=()->{
            try{
                EnumSet<PeriodReports.Grain> chosen=EnumSet.noneOf(PeriodReports.Grain.class);
                boxes.forEach((g,b)->{if(b.isSelected())chosen.add(g);});
                ScheduledReports.Settings s=new ScheduledReports.Settings(enabled.isSelected(),LocalTime.parse(time.getText().trim()),false,chosen);
                ScheduledReports.save(s);status.setText("Đã lưu lịch. "+(s.enabled()?"Đã bật":"Đã tắt")+"\n"+
                    "Giờ: "+s.time()+" | Kỳ: "+s.grains()+" | Nguồn: giao dịch vận hành"+"\n"+
                    "Chưa tạo báo cáo nào nếu chưa đến giờ. Chạy 'Tạo thử' để kiểm tra kết nối SQL Server.");
            }catch(Exception ex){warn("Không lưu được lịch: "+ex.getMessage());}
        };
        command.add(btn("Lưu cấu hình",save));
        JComboBox<PeriodReports.Grain> manual=new JComboBox<>(PeriodReports.Grain.values());manual.setSelectedItem(PeriodReports.Grain.MONTH);
        command.add(new JLabel("Xuất thử kỳ:"));command.add(manual);
        command.add(btn("Tạo báo cáo ngay",()->{
            status.setText("Đang xuất báo cáo kỳ đã hoàn tất...");
            PeriodReports.Grain g=(PeriodReports.Grain)manual.getSelectedItem();boolean demo=false;
            new SwingWorker<Path,Void>(){
                @Override protected Path doInBackground()throws Exception{return ScheduledReports.generateNow(g,demo);}
                @Override protected void done(){try{status.setText("Đã tạo file: "+get()+"\n\nTất cả số liệu lấy từ SQL Server; chưa thể nghiệm thu trên Windows nếu chưa chạy thử.");}
                    catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();status.setText("Không tạo được: "+Objects.toString(cause.getMessage(),"Lỗi kết nối"));}}
            }.execute();
        }));
        command.add(btn("Mở thư mục",()->{
            try{Files.createDirectories(ScheduledReports.HOME);if(Desktop.isDesktopSupported())Desktop.getDesktop().open(ScheduledReports.HOME.toFile());
                else status.setText("Thư mục: "+ScheduledReports.HOME);}
            catch(Exception ex){error(ex);}
        }));
        JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(container,BorderLayout.NORTH);
        JPanel result=new JPanel(new BorderLayout(0,6));result.setOpaque(false);
        result.add(new JLabel("LỊCH SỬ / TRẠNG THÁI XUẤT"),BorderLayout.NORTH);result.add(new JScrollPane(status),BorderLayout.CENTER);
        center.add(result,BorderLayout.CENTER);
        center.add(command,BorderLayout.SOUTH);
        p.add(center,BorderLayout.CENTER);
        JLabel caveat=new JLabel("Tự động chạy khi ứng dụng mở. Khi máy tắt hoặc ứng dụng đóng, Windows phải được cấu hình lịch riêng; không gửi báo cáo qua mạng.");
        caveat.setForeground(MUTED);p.add(caveat,BorderLayout.SOUTH);body.add(p,BorderLayout.CENTER);
    }
    private void metric(JPanel root,String name,String value){JPanel c=new JPanel();c.setBackground(Color.WHITE);c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));c.setBorder(new CompoundBorder(new LineBorder(new Color(224,231,241),1,true),new EmptyBorder(20,20,20,20)));JLabel n=new JLabel(name);n.setForeground(new Color(112,128,153));JLabel v=new JLabel(value);v.setFont(new Font("Segoe UI",Font.BOLD,24));v.setForeground(INK);c.add(n);c.add(Box.createVerticalStrut(7));c.add(v);root.add(c);}
    private class BarPanel extends JPanel{
        private final long[] vals=new long[12]; private final int year; BarPanel(List<Object[]> r,int year){this.year=year;setBackground(Color.WHITE);for(Object[] x:r)vals[((Number)x[0]).intValue()-1]=((Number)x[1]).longValue();}
        protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int w=getWidth(),h=getHeight(),left=55,bottom=h-55,top=65; a.setColor(INK);a.setFont(new Font("Segoe UI",Font.BOLD,17));a.drawString("Doanh thu theo tháng — năm "+year,20,30);long max=1;for(long v:vals)max=Math.max(max,v);int plot=Math.max(1,bottom-top),step=Math.max(1,(w-left-40)/12);for(int i=0;i<12;i++){int bh=(int)((double)vals[i]/max*plot);int x=left+i*step+4;a.setColor(new Color(50,110,230));a.fillRoundRect(x,bottom-bh,Math.max(4,step-12),bh,6,6);a.setColor(new Color(86,101,121));a.setFont(new Font("Segoe UI",Font.PLAIN,11));a.drawString("T"+(i+1),x,bottom+20);}a.setColor(new Color(130,145,160));a.drawString("Cao nhất: "+money.format(max)+" đ",left,49);a.dispose();}
    }
    private void products(PageData data){
        if(data.synthetic){
            DefaultTableModel sim=model("SKU","Tên sản phẩm","Danh mục","Thương hiệu","Tồn cuối 2026","Giá nhập mẫu","Giá bán mẫu","Trạng thái");
            for(Object[] r:data.rows){long bal=((Number)r[4]).longValue();sim.addRow(new Object[]{r[0],r[1],r[2],r[3],r[4],r[5],r[6],bal==0?"HẾT":bal<=5?"SẮP HẾT":"CÒN"});}
            tablePage("Sản phẩm • Trình diễn 2026","Giá và tồn kho theo giao dịch • Chỉ xem",sim,null,null,null,null);
            addModeButton("Danh mục & nhập Excel vận hành",()->{demoProductView=false;showPage("products");});return;
        }
        DefaultTableModel m=model(InventoryView.COLUMNS);
        for(Object[] row:data.rows)m.addRow(InventoryView.displayRow(row));
        InventoryView.Summary summary=InventoryView.summarize(data.rows);
        tablePage("Quản lý sản phẩm",
            "Danh sách văn bản tối ưu cho quản lý kho • SKU DEMO không phải tồn thực tế • Không yêu cầu ảnh sản phẩm",m,
            ()->productForm(null),()->editSelected(m,this::productForm),()->deleteProduct(selected(m,"Mã SP")),null);
        addModeButton("Xem giá & tồn 2026",()->{demoProductView=true;showPage("products");});
        JTable t=currentTable;
        if(t!=null){
            t.setRowHeight(44);
            t.getColumnModel().getColumn(0).setPreferredWidth(128);
            t.getColumnModel().getColumn(1).setPreferredWidth(310);
            t.getColumnModel().getColumn(2).setPreferredWidth(146);
            t.getColumnModel().getColumn(3).setPreferredWidth(142);
            t.getColumnModel().getColumn(4).setPreferredWidth(182);
            t.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer(){
                @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){
                    JLabel label=(JLabel)super.getTableCellRendererComponent(table,value,selected,focus,row,col);
                    label.setBorder(new EmptyBorder(0,12,0,12));
                    String state=String.valueOf(value);
                    label.setFont(new Font("Segoe UI",Font.BOLD,12));
                    if(!selected){
                        label.setBackground(row%2==0?Color.WHITE:new Color(248,250,255));
                        label.setForeground(state.equals("CÒN HÀNG")?new Color(15,129,89):
                            state.equals("SẮP HẾT")?new Color(188,118,32):
                            state.equals("HẾT HÀNG")||state.equals("ÂM / CẦN ĐỐI SOÁT")?new Color(190,56,69):MUTED);
                    }
                    return label;
                }
            });
        }
        if(body.getComponentCount()>0 && body.getComponent(0) instanceof JPanel page){
            Component tableContent=((BorderLayout)page.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            if(!(tableContent instanceof JPanel))return;
            JPanel content=(JPanel)tableContent;
            JPanel cards=new JPanel(new GridLayout(1,4,10,0));cards.setOpaque(false);
            cards.add(kpi("SKU VẬN HÀNH",money.format(summary.official()),"Chỉ tính IsDemo = 0",BLUE));
            cards.add(kpi("SKU THAM KHẢO",money.format(summary.demo()),"Chưa có số liệu kho thật",new Color(129,91,200)));
            cards.add(kpi("SẮP / HẾT HÀNG",money.format(summary.low()+summary.out()),"Trạng thái tồn theo sổ",new Color(221,114,37)));
            cards.add(kpi("TỔNG TỒN THEO SỔ",money.format(summary.units()),"Chỉ SKU vận hành, chưa kiểm kê",new Color(20,139,104)));
            JPanel wrapper=new JPanel(new BorderLayout(0,12));wrapper.setOpaque(false);
            page.remove(content);wrapper.add(cards,BorderLayout.NORTH);wrapper.add(content,BorderLayout.CENTER);
            page.add(wrapper,BorderLayout.CENTER);page.revalidate();page.repaint();
        }
    }

    /** A data-filled offline text table, never confused with SQL inventory. */
    private JPanel buildOfflineInventoryList(){
        JPanel root=new JPanel(new BorderLayout(0,12));root.setOpaque(false);
        DefaultTableModel m=model(InventoryView.COLUMNS);
        try(ProductBatchImport.Prepared prepared=BundledCatalog.prepare()){
            for(ProductBatchImport.Item item:prepared.items){
                m.addRow(InventoryView.displayRow(new Object[]{item.sku(),item.name(),item.category(),item.brand(),
                    item.purchase(),item.price(),item.initialStock(),item.sourceUrl(),item.supplier(),
                    item.warranty(),item.active(),true}));
            }
        }catch(Exception ex){
            JLabel failure=new JLabel("Không đọc được bộ SKU tham khảo: "+ex.getMessage());
            failure.setForeground(new Color(185,28,28));root.add(failure,BorderLayout.NORTH);
            return root;
        }
        JPanel bar=new JPanel(new BorderLayout(12,0));bar.setOpaque(false);
        JLabel count=new JLabel(""+m.getRowCount()+" SKU THAM KHẢO  •  KHÔNG PHẢI HÀNG TRONG KHO");
        count.setForeground(BLUE);count.setFont(new Font("Segoe UI",Font.BOLD,13));
        bar.add(count,BorderLayout.WEST);
        JTextField search=new JTextField();search.setPreferredSize(new Dimension(330,44));
        search.putClientProperty("JTextField.placeholderText","Tìm tên, SKU, thương hiệu, danh mục...");
        search.putClientProperty("JTextField.leadingIcon",new PremiumUI.Symbol("search",MUTED,17));
        JPanel input=new JPanel(new BorderLayout(6,0));input.setOpaque(false);
        JLabel caption=new JLabel("TÌM NHANH");caption.setForeground(MUTED);
        caption.setFont(new Font("Segoe UI",Font.BOLD,11));input.add(caption,BorderLayout.WEST);
        input.add(search,BorderLayout.CENTER);
        bar.add(input,BorderLayout.CENTER);
        root.add(bar,BorderLayout.NORTH);
        JTable table=grid(m);table.setRowHeight(44);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(m);table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            private void update(){sorter.setRowFilter(RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(search.getText())));}
            public void insertUpdate(javax.swing.event.DocumentEvent e){update();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){update();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){update();}
        });
        JPanel panel=new JPanel(new BorderLayout(0,8));panel.setOpaque(false);
        panel.add(card(new JScrollPane(table)),BorderLayout.CENTER);
        JLabel help=new JLabel("Dữ liệu DEMO: không có giá, số lượng hoặc doanh thu đã xác minh • Kết nối SQL để quản lý kho thật.");
        help.setForeground(new Color(174,105,36));help.setFont(new Font("Segoe UI",Font.PLAIN,12));
        panel.add(help,BorderLayout.SOUTH);root.add(panel,BorderLayout.CENTER);
        return root;
    }

    /** Legacy visual catalog kept for backward compatibility only; not linked from the warehouse UI. */
    private JPanel buildInlineCatalog(List<Object[]> sqlRows){
        JPanel root=new JPanel(new BorderLayout(0,14));root.setOpaque(false);
        java.util.List<Object[]> items=new ArrayList<>(sqlRows);
        final boolean referenceMode=items.isEmpty();
        if(referenceMode){
            try(ProductBatchImport.Prepared prepared=BundledCatalog.prepare()){
                for(ProductBatchImport.Item item:prepared.items)
                    items.add(new Object[]{item.sku(),item.name(),item.category(),item.brand(),
                        item.purchase(),item.price(),item.initialStock(),item.sourceUrl(),
                        item.supplier(),item.warranty(),item.active(),item.isDemo()});
            }catch(Exception ex){System.err.println("Catalog reference unavailable: "+ex.getMessage());}
        }
        // Read-only gallery: interleave categories to showcase catalog variety.
        // SQL-backed operational rows preserve their database order.
        if(referenceMode && !items.isEmpty()) {
            java.util.List<String> preferred=java.util.List.of("Laptop","Màn hình","Card đồ họa","CPU Intel","SSD","Bàn phím","Chuột","Tai nghe","RAM","Webcam","Mainboard","CPU AMD","CPU");
            java.util.LinkedHashMap<String,java.util.ArrayDeque<Object[]>> grouped=new java.util.LinkedHashMap<>();
            for(String cat:preferred)grouped.put(cat,new java.util.ArrayDeque<>());
            for(Object[] row:items)grouped.computeIfAbsent(String.valueOf(row[2]),k->new java.util.ArrayDeque<>()).addLast(row);
            java.util.List<Object[]> showcase=new java.util.ArrayList<>(items.size());
            boolean more;
            do {
                more=false;
                for(java.util.ArrayDeque<Object[]> queue:grouped.values())if(!queue.isEmpty()) {
                    showcase.add(queue.removeFirst());more=true;
                }
            } while(more);
            items.clear();items.addAll(showcase);
        }
        int localImages=0,approved=0;long demoCount=items.stream().filter(r->r.length>11&&Boolean.TRUE.equals(r[11])).count();
        for(Object[] row:items){String sku=String.valueOf(row[0]);
            if(ProductImages.existing(sku)!=null)localImages++;
            if(ProductImages.isApproved(sku))approved++;
        }
        JPanel header=new JPanel(new BorderLayout(15,12));header.setOpaque(false);
        JPanel summary=new JPanel();summary.setOpaque(false);summary.setLayout(new BoxLayout(summary,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("KHÁM PHÁ SẢN PHẨM");title.setForeground(INK);
        title.setFont(new Font("Segoe UI",Font.BOLD,19));summary.add(title);
        summary.add(Box.createVerticalStrut(4));
        JLabel sub=new JLabel(referenceMode?
            "Đang hiển thị hồ sơ model tham khảo • Chưa có sản phẩm vận hành trong SQL Server":
            (items.size()-demoCount)+" sản phẩm vận hành  •  "+demoCount+" mẫu DEMO  •  "+localImages+" có ảnh  •  "+approved+" ảnh đã duyệt");
        sub.setForeground(referenceMode?new Color(165,93,35):MUTED);
        sub.setFont(new Font("Segoe UI",Font.PLAIN,12));summary.add(sub);header.add(summary,BorderLayout.WEST);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,0));actions.setOpaque(false);
        actions.add(quickAction("Nạp danh mục 128 SKU",()->importBundledCatalog()));
        actions.add(quickAction("Ảnh CC (4 mã cũ)",()->downloadProductImages()));
        actions.add(quickAction("Nhập Excel + ảnh",()->importProductWorkbook()));
        actions.add(btn("Thêm sản phẩm",()->productForm(null)));
        header.add(actions,BorderLayout.EAST);
        root.add(header,BorderLayout.NORTH);
        JPanel middle=new JPanel(new BorderLayout(0,12));middle.setOpaque(false);
        JPanel filters=new JPanel(new BorderLayout(10,0));filters.setOpaque(false);
        JTextField search=new JTextField();search.setPreferredSize(new Dimension(220,42));
        search.putClientProperty("JTextField.placeholderText","Tìm SKU, tên sản phẩm, thương hiệu...");
        search.putClientProperty("JTextField.leadingIcon",new PremiumUI.Symbol("products",MUTED,18));
        filters.add(search,BorderLayout.CENTER);
        JComboBox<String> status=new JComboBox<>(new String[]{"Tất cả sản phẩm","Sản phẩm thực tế","Catalog DEMO","Có ảnh cục bộ","Chưa có ảnh","Ảnh đã xác minh"});
        status.setPreferredSize(new Dimension(180,42));
        java.util.TreeSet<String> cats=new java.util.TreeSet<>(),brands=new java.util.TreeSet<>();
        for(Object[] item:items){cats.add(String.valueOf(item[2]));brands.add(String.valueOf(item[3]));}
        JComboBox<String> catFilter=new JComboBox<>(),brandFilter=new JComboBox<>();
        catFilter.addItem("Mọi danh mục");for(String v:cats)catFilter.addItem(v);
        brandFilter.addItem("Mọi thương hiệu");for(String v:brands)brandFilter.addItem(v);
        catFilter.setPreferredSize(new Dimension(160,42));brandFilter.setPreferredSize(new Dimension(158,42));
        JPanel select=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,0));select.setOpaque(false);
        select.add(catFilter);select.add(brandFilter);select.add(status);
        filters.add(select,BorderLayout.EAST);
        middle.add(filters,BorderLayout.NORTH);
        JPanel cards=new JPanel(new GridLayout(0,3,17,18));cards.setOpaque(false);
        cards.setBorder(new EmptyBorder(2,2,12,14));
        JScrollPane scroll=new JScrollPane(cards);scroll.setBorder(null);scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(23);
        middle.add(scroll,BorderLayout.CENTER);
        final List<Object[]> rows=List.copyOf(items);
        Runnable rebuild=()->{
            cards.removeAll();String needle=search.getText().strip().toLowerCase(Locale.ROOT);int count=0;
            for(Object[] item:rows){
                String sku=String.valueOf(item[0]);String name=String.valueOf(item[1]);
                String brand=String.valueOf(item[3]);String category=String.valueOf(item[2]);
                Path photo=ProductImages.existing(sku);boolean has=photo!=null,ok=ProductImages.isApproved(sku);
                if(!(sku+" "+name+" "+brand+" "+category).toLowerCase(Locale.ROOT).contains(needle))continue;
                if(catFilter.getSelectedIndex()>0&&!category.equals(catFilter.getSelectedItem()))continue;
                if(brandFilter.getSelectedIndex()>0&&!brand.equals(brandFilter.getSelectedItem()))continue;
                int mode=status.getSelectedIndex();boolean demo=item.length>11&&Boolean.TRUE.equals(item[11]);
                if((mode==1&&demo)||(mode==2&&!demo)||(mode==3&&!has)||(mode==4&&has)||(mode==5&&!ok))continue;
                count++;
                JPanel tile=new PremiumUI.Surface(new BorderLayout(0,11));
                tile.setBorder(new EmptyBorder(14,15,22,15));
                JPanel picture=new JPanel(new BorderLayout()){
                    @Override protected void paintComponent(Graphics g){Graphics2D q=(Graphics2D)g.create();
                        q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        int w=getWidth(),h=getHeight();
                        q.setPaint(new GradientPaint(0,0,new Color(238,244,255),w,h,new Color(244,250,255)));
                        q.fillRoundRect(0,0,w,h,16,16);
                        q.setColor(new Color(62,116,215,12));q.fillOval(w-90,-45,155,155);
                        q.setColor(new Color(62,116,215,17));q.drawOval(w-150,30,170,170);
                        q.dispose();}
                };
                picture.setOpaque(false);picture.setPreferredSize(new Dimension(190,164));
                JLabel preview=new JLabel("",SwingConstants.CENTER);preview.setForeground(MUTED);
                if(has){try{preview.setIcon(ProductImages.cardPreview(photo,250,153));}
                    catch(IOException ex){preview.setText("Không đọc được ảnh");}}
                else {
                    // Category art is ILLUSTRATION only, not treated as verified product photo.
                    picture.add(new ProductArt(category, brand), BorderLayout.CENTER);
                }
                if(has)picture.add(preview,BorderLayout.CENTER);
                tile.add(picture,BorderLayout.NORTH);
                JPanel meta=new JPanel();meta.setLayout(new BoxLayout(meta,BoxLayout.Y_AXIS));meta.setOpaque(false);
                JLabel tag=new JLabel("  "+brand.toUpperCase(Locale.ROOT)+"   /   "+category.toUpperCase(Locale.ROOT)+"  ");
                tag.setOpaque(true);tag.setBackground(new Color(232,239,255));tag.setForeground(BLUE);
                tag.setFont(new Font("Segoe UI",Font.BOLD,10));tag.setBorder(new EmptyBorder(5,7,5,7));
                JLabel nameLabel=new JLabel("<html><div style='width:235px'>"+escapeHtml(name)+"</div></html>");
                nameLabel.setForeground(INK);nameLabel.setFont(new Font("Segoe UI",Font.BOLD,14));
                JLabel skuLabel=new JLabel(sku+(referenceMode||demo?"  •  DEMO / CHƯA KINH DOANH":"  •  THỰC TẾ"));
                skuLabel.setForeground(MUTED);skuLabel.setFont(new Font("Segoe UI",Font.PLAIN,10));
                long price=item[5] instanceof Number n?n.longValue():0L;
                JLabel moneyLabel=new JLabel(referenceMode||demo||price==0?"Giá: chưa xác minh":money.format(price)+" đ");
                moneyLabel.setForeground(referenceMode||demo||price==0?MUTED:BLUE);
                moneyLabel.setFont(new Font("Segoe UI",Font.BOLD,17));
                JLabel label=new JLabel(ok?"● Ảnh đã duyệt":has?"● Cần kiểm duyệt ảnh":"○ Chưa có ảnh");
                label.setForeground(ok?new Color(13,150,109):has?new Color(168,112,23):new Color(150,99,95));
                label.setFont(new Font("Segoe UI",Font.PLAIN,11));
                for(Component c:new Component[]{tag,nameLabel,skuLabel,moneyLabel,label}){
                    ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);meta.add(c);meta.add(Box.createVerticalStrut(7));
                }
                JButton open=quickAction("Xem hồ sơ sản phẩm   →",()->showProductStudioDetails(item));
                open.setAlignmentX(Component.LEFT_ALIGNMENT);meta.add(open);
                tile.add(meta,BorderLayout.CENTER);cards.add(tile);
            }
            if(count==0){JLabel empty=new JLabel("Chưa có mặt hàng phù hợp. Thử bộ lọc khác hoặc nhập Excel.",SwingConstants.CENTER);
                empty.setForeground(MUTED);cards.add(empty);}
            cards.revalidate();cards.repaint();
            SwingUtilities.invokeLater(()->scroll.getVerticalScrollBar().setValue(0));
        };
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
        });status.addActionListener(e->rebuild.run());
        catFilter.addActionListener(e->rebuild.run());brandFilter.addActionListener(e->rebuild.run());rebuild.run();
        root.add(middle,BorderLayout.CENTER);
        return root;
    }

    /** Product Studio: searchable real photo gallery with SKU-specific, locally validated images. */
    private void showProductGallery(){
        final java.util.List<Object[]> products;
        try{products=Db.query(SQL_PRODUCTS);}catch(Exception e){error(e);return;}
        final JDialog dialog=new JDialog(this,"TECHSTORE • Product Studio",false);
        dialog.setLayout(new BorderLayout(0,0));dialog.getContentPane().setBackground(BG);
        JPanel header=new JPanel(new BorderLayout(16,10));header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(16,22,16,22));
        JPanel info=new JPanel();info.setOpaque(false);info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        JLabel heading=new JLabel("PRODUCT STUDIO  /  REAL PHOTO CATALOG");
        heading.setForeground(INK);heading.setFont(new Font("Segoe UI",Font.BOLD,24));
        JLabel coverage=new JLabel();coverage.setFont(new Font("Segoe UI",Font.PLAIN,12));coverage.setForeground(MUTED);
        int withPhoto=0,verified=0;long demoCount=products.stream().filter(x->x.length>11&&Boolean.TRUE.equals(x[11])).count();
        for(Object[] row:products){String code=String.valueOf(row[0]);if(ProductImages.existing(code)!=null){withPhoto++;if(ProductImages.isApproved(code))verified++;}}
        coverage.setText((products.size()-demoCount)+" SKU vận hành + "+demoCount+" SKU DEMO  •  "+withPhoto+" có ảnh  •  "+verified+" ảnh được duyệt model/quyền  •  Nhấn Xem chi tiết để mở album");
        info.add(heading);info.add(Box.createVerticalStrut(6));info.add(coverage);header.add(info,BorderLayout.NORTH);
        JPanel controls=new JPanel(new BorderLayout(10,0));controls.setOpaque(false);
        JTextField search=new JTextField();search.putClientProperty("JTextField.placeholderText","Tìm tên sản phẩm, mã SKU, thương hiệu, danh mục...");
        controls.add(search,BorderLayout.CENTER);
        JComboBox<String> filter=new JComboBox<>(new String[]{"Tất cả sản phẩm","Có ảnh","Chưa có ảnh","Ảnh đã duyệt"});
        controls.add(filter,BorderLayout.EAST);header.add(controls,BorderLayout.CENTER);
        JButton openFolder=quickAction("Thư mục hình ảnh",()->{try{Files.createDirectories(ProductImages.imageDirectory());Desktop.getDesktop().open(ProductImages.imageDirectory().toFile());}catch(Exception ex){warn(ex.getMessage());}});
        header.add(openFolder,BorderLayout.EAST);
        dialog.add(header,BorderLayout.NORTH);
        JPanel tiles=new JPanel(new GridLayout(0,4,18,18));tiles.setBackground(BG);tiles.setBorder(new EmptyBorder(17,19,20,19));
        JScrollPane scroller=new JScrollPane(tiles);scroller.setBorder(null);scroller.getVerticalScrollBar().setUnitIncrement(22);
        dialog.add(scroller,BorderLayout.CENTER);
        Runnable rebuild=()->{
            tiles.removeAll();int matching=0;
            String needle=search.getText().strip().toLowerCase(Locale.ROOT);
            for(Object[] item:products){
                String sku=String.valueOf(item[0]);String title=String.valueOf(item[1]);
                String category=String.valueOf(item[2]);String brand=String.valueOf(item[3]);
                Path path=ProductImages.existing(sku);boolean has=path!=null;boolean trusted=ProductImages.isApproved(sku);
                if(!((sku+" "+title+" "+category+" "+brand).toLowerCase(Locale.ROOT).contains(needle)))continue;
                int idx=filter.getSelectedIndex();if(idx==1&&!has||idx==2&&has||idx==3&&!trusted)continue;
                matching++;
                JPanel tile=new JPanel(new BorderLayout(0,9));tile.setBackground(Color.WHITE);
                tile.setBorder(new CompoundBorder(new LineBorder(new Color(211,225,242),1,true),new EmptyBorder(14,14,14,14)));
                JLabel visual=new JLabel("",SwingConstants.CENTER);visual.setOpaque(true);visual.setBackground(new Color(247,249,253));
                visual.setPreferredSize(new Dimension(208,162));
                if(has){try{visual.setIcon(ProductImages.cardPreview(path,208,162));}
                    catch(Exception ex){visual.setText("Không đọc được ảnh");}}
                else {visual.setText("CHƯA CÓ ẢNH THẬT");visual.setFont(new Font("Segoe UI",Font.PLAIN,11));visual.setForeground(MUTED);}
                tile.add(visual,BorderLayout.NORTH);
                JPanel data=new JPanel();data.setOpaque(false);data.setLayout(new BoxLayout(data,BoxLayout.Y_AXIS));
                JLabel name=new JLabel("<html><div style='width:184px'><b>"+escapeHtml(title)+"</b></div></html>");
                name.setFont(new Font("Segoe UI",Font.PLAIN,12));name.setForeground(INK);
                JLabel description=new JLabel(sku+"  •  "+brand);description.setFont(new Font("Segoe UI",Font.PLAIN,11));description.setForeground(MUTED);
                JLabel price=new JLabel((item.length>11&&Boolean.TRUE.equals(item[11]))||((Number)item[5]).longValue()==0?"Giá chưa xác minh":money.format(((Number)item[5]).longValue())+" đ");price.setForeground(BLUE);price.setFont(new Font("Segoe UI",Font.BOLD,16));
                JLabel badge=new JLabel(trusted?"✓ Ảnh đã kiểm duyệt":has?"● Ảnh cần duyệt":"○ Thiếu ảnh");
                badge.setForeground(trusted?new Color(21,140,104):has?new Color(180,105,23):new Color(166,82,59));
                badge.setFont(new Font("Segoe UI",Font.PLAIN,11));
                for(Component comp:new Component[]{name,description,price,badge}){data.add(comp);data.add(Box.createVerticalStrut(5));}
                JButton detail=quickAction("Xem chi tiết / album  →",()->showProductStudioDetails(item));
                data.add(detail);tile.add(data,BorderLayout.CENTER);tiles.add(tile);
            }
            if(matching==0){JLabel none=new JLabel("Không có sản phẩm phù hợp với bộ lọc",SwingConstants.CENTER);none.setForeground(MUTED);tiles.add(none);}
            tiles.revalidate();tiles.repaint();scroller.getVerticalScrollBar().setValue(0);
        };
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){rebuild.run();}
        });filter.addActionListener(e->rebuild.run());rebuild.run();
        dialog.setSize(1200,790);dialog.setMinimumSize(new Dimension(860,600));dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }
    private void showProductStudioDetails(Object[] item){
        String sku=String.valueOf(item[0]);
        JDialog detail=new JDialog(this,"Thông tin & album — "+sku,false);
        detail.getContentPane().setBackground(BG);detail.setLayout(new BorderLayout(14,14));
        JLabel title=new JLabel("  "+String.valueOf(item[1]));title.setForeground(INK);title.setFont(new Font("Segoe UI",Font.BOLD,21));
        title.setBorder(new EmptyBorder(15,14,8,12));detail.add(title,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(12,10));center.setOpaque(false);center.setBorder(new EmptyBorder(10,20,20,20));
        java.util.List<Path> paths=ProductImages.allPhotos(sku);
        JLabel large=new JLabel("Chưa có ảnh được tải cho SKU này",SwingConstants.CENTER);
        large.setOpaque(true);large.setBackground(Color.WHITE);large.setForeground(MUTED);large.setPreferredSize(new Dimension(560,400));
        Runnable loadImage=()->{};
        if(!paths.isEmpty()){
            try{large.setIcon(ProductImages.previewFile(paths.get(0)));large.setText("");}
            catch(Exception ex){large.setText("Ảnh không đọc được: "+ex.getMessage());}
        }
        center.add(large,BorderLayout.CENTER);
        JPanel gallery=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));gallery.setBackground(Color.WHITE);
        if(paths.isEmpty()){gallery.add(new JLabel("Đặt ảnh tại assets/products/"+sku+".jpg và "+sku+"_2.jpg"));}
        for(int i=0;i<paths.size();i++){
            final Path file=paths.get(i);JButton view=new JButton("Ảnh "+(i+1));
            view.addActionListener(e->{try{large.setIcon(ProductImages.previewFile(file));large.setText("");}catch(Exception ex){large.setIcon(null);large.setText(ex.getMessage());}});gallery.add(view);
        }
        center.add(gallery,BorderLayout.SOUTH);detail.add(center,BorderLayout.CENTER);
        String provenance=ProductImages.originLabel(ProductImages.existing(sku));
        String html="<html><body style='font-family:Segoe UI;font-size:12px;width:270px'>"+
            "<h2 style='color:#1c3767'>Chi tiết sản phẩm</h2>"+
            "<b>Mã SKU:</b> "+escapeHtml(sku)+"<br><br>"+
            "<b>Trạng thái dữ liệu:</b> "+(item.length>11&&Boolean.TRUE.equals(item[11])?"DEMO / CHƯA KINH DOANH":"THỰC TẾ")+"<br><br>"+
            "<b>Danh mục:</b> "+escapeHtml(String.valueOf(item[2]))+"<br><br>"+
            "<b>Thương hiệu:</b> "+escapeHtml(String.valueOf(item[3]))+"<br><br>"+
            "<b>Giá nhập:</b> "+money.format(((Number)item[4]).longValue())+" đ<br><br>"+
            "<b>Giá bán:</b> "+money.format(((Number)item[5]).longValue())+" đ<br><br>"+
            "<b>Tồn hiện tại:</b> "+escapeHtml(String.valueOf(item[6]))+"<br><br>"+
            "<b>Bảo hành:</b> "+escapeHtml(String.valueOf(item[9]))+" tháng<br><br>"+
            "<b>Ảnh:</b> "+paths.size()+" ảnh cục bộ<br><br>"+
            "<b>Xuất xứ ảnh:</b><br>"+escapeHtml(provenance)+"<br><br>"+
            "<span style='color:#b45309'>Ảnh và mô tả phải kiểm tra đúng model/biến thể trước khi công bố.</span>"+
            "</body></html>";
        JLabel info=new JLabel(html);info.setVerticalAlignment(SwingConstants.TOP);info.setBorder(new EmptyBorder(12,12,12,12));
        JPanel side=new JPanel(new BorderLayout());side.setBackground(Color.WHITE);side.setPreferredSize(new Dimension(310,450));side.add(info,BorderLayout.NORTH);
        if(item[7] instanceof String url && url.startsWith("https://") &&
           (((Number)item[4]).longValue()==0 && ((Number)item[5]).longValue()==0)){
            JPanel link=new JPanel(new FlowLayout(FlowLayout.LEFT,9,12));link.setOpaque(false);
            link.add(quickAction("Xem trang tham khảo hãng  →",()->{
                try{openHttps(url);}catch(Exception ex){error(ex);}
            }));side.add(link,BorderLayout.SOUTH);
        }
        detail.add(side,BorderLayout.EAST);detail.setSize(1050,650);detail.setLocationRelativeTo(this);detail.setVisible(true);
    }
    private static String escapeHtml(String input){return input.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
    private String selected(DefaultTableModel m,String name){JTable t=currentTable;int r=t==null?-1:t.getSelectedRow();if(r<0){warn("Vui lòng chọn một dòng trong bảng.");return null;}return String.valueOf(m.getValueAt(t.convertRowIndexToModel(r),0));}
    private void editSelected(DefaultTableModel m,java.util.function.Consumer<String> f){String id=selected(m,"");if(id!=null)f.accept(id);}
    private JTable currentTable;
    /** Professional empty state: SQL is reachable, but there are no operational records. Never fabricates rows. */
    private JPanel emptyState(String title,Runnable add){
        JPanel pane=new JPanel(new GridBagLayout());pane.setOpaque(false);
        JPanel center=new JPanel();center.setOpaque(false);
        center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));
        JLabel symbol=new JLabel(new PremiumUI.Symbol("products",BLUE,40));
        symbol.setAlignmentX(Component.CENTER_ALIGNMENT);center.add(symbol);
        center.add(Box.createVerticalStrut(14));
        JLabel heading=new JLabel("CHƯA CÓ DỮ LIỆU VẬN HÀNH");
        heading.setFont(new Font("Segoe UI",Font.BOLD,18));heading.setForeground(INK);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);center.add(heading);
        center.add(Box.createVerticalStrut(10));
        String message=switch(title){
            case "Tồn kho" -> "Danh sách tồn kho thật chưa có. Các SKU DEMO trong SQL chỉ để tham khảo, chưa được kiểm kê.";
            case "Đơn hàng" -> "Chưa có đơn hàng vận hành. Giao dịch thử nghiệm không được tính thành doanh thu thật.";
            case "Phiếu nhập kho" -> "Chưa phát sinh phiếu nhập kho. Hãy tạo sản phẩm vận hành rồi lập phiếu nhập.";
            case "Quản lý khách hàng" -> "Chưa có khách hàng vận hành. Các bản ghi DEMO chỉ để xem, không được dùng trong đơn thật.";
            case "Nhà cung cấp" -> "Chưa có nhà cung cấp. Thêm thông tin thật để quản lý nguồn hàng.";
            default -> "SQL Server kết nối thành công nhưng bảng nghiệp vụ này hiện không có bản ghi.";
        };
        JLabel explanation=new JLabel("<html><div style='text-align:center;width:520px'>"+message+"</div></html>");
        explanation.setForeground(MUTED);explanation.setFont(new Font("Segoe UI",Font.PLAIN,13));
        explanation.setAlignmentX(Component.CENTER_ALIGNMENT);center.add(explanation);
        center.add(Box.createVerticalStrut(18));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.CENTER,10,0));actions.setOpaque(false);
        if(add!=null) actions.add(quickAction("Tạo bản ghi mới",add));
        actions.add(quickAction("Danh sách 128 SKU tham khảo",this::showOfflineReferenceCatalog));
        center.add(actions);pane.add(center);return card(pane);
    }
    private void tablePage(String title,String description,DefaultTableModel m,Runnable add,Runnable edit,Runnable remove,Runnable extra){
        JPanel p=page(title,description);JPanel commands=new JPanel(new BorderLayout(0,8));commands.setOpaque(false);JTextField search=new JTextField();search.putClientProperty("JTextField.placeholderText",title.equals("Quản lý sản phẩm")?"Tìm sản phẩm, mã SKU, thương hiệu...":"Tìm kiếm theo cột trong bảng...");
        search.putClientProperty("JTextField.leadingIcon",new PremiumUI.Symbol("products",MUTED,18));
        search.setPreferredSize(new Dimension(200,43));commands.add(search,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,6,3));actions.setOpaque(false);if(add!=null)actions.add(btn("Thêm",add));if(edit!=null)actions.add(btn(title.startsWith("Đơn hàng")?"Chi tiết":"Sửa",edit));if(remove!=null)actions.add(btn("Xóa",remove));if(extra!=null) actions.add(btn("Chi tiết",extra));
        JPanel toolRows=new JPanel();toolRows.setOpaque(false);toolRows.setLayout(new BoxLayout(toolRows,BoxLayout.Y_AXIS));
        actions.add(btn("Làm mới",()->showPage(activePage)));actions.add(btn("Xuất Excel",()->exportXlsx(m)));actions.add(btn("Xuất CSV",()->export(m)));
        toolRows.add(actions);
        EntityBatchImport.Kind bulkKind=switch(title){
            case "Quản lý khách hàng" -> EntityBatchImport.Kind.CUSTOMERS;
            case "Nhà cung cấp" -> EntityBatchImport.Kind.SUPPLIERS;
            case "Phiếu nhập kho" -> EntityBatchImport.Kind.RECEIPTS;
            case "Đơn hàng" -> EntityBatchImport.Kind.DEMO_ORDERS;
            default -> null;
        };
        if(bulkKind!=null){
            JPanel importTools=new JPanel(new FlowLayout(FlowLayout.LEFT,8,3));importTools.setOpaque(false);
            importTools.add(btn("Nhập Excel / CSV",()->importEntityWorkbook(bulkKind)));
            importTools.add(btn("Tải mẫu Excel",()->saveEntityTemplate(bulkKind)));
            toolRows.add(importTools);
        }
        if(title.equals("Quản lý sản phẩm")) {
            JPanel importRow=new JPanel(new FlowLayout(FlowLayout.LEFT,6,3));importRow.setOpaque(false);
            importRow.add(btn("Nhập Excel",()->importProductWorkbook()));
            importRow.add(btn("Nạp danh mục 128 SKU",()->importBundledCatalog()));
            importRow.add(btn("Tải mẫu Excel",()->saveBatchTemplate()));
            toolRows.add(importRow);
        }
        commands.add(toolRows,BorderLayout.SOUTH);
        JTable table=grid(m);currentTable=table;
        TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(m);table.setRowSorter(sorter);
        if(title.equals("Quản lý sản phẩm")){
            java.util.Comparator<Object> amounts=(a,b)->{
                boolean left=a instanceof Number,right=b instanceof Number;
                if(!left||!right)return left==right?0:left?-1:1;
                return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString()));
            };
            for(int col:new int[]{3,5,6})sorter.setComparator(col,amounts);
        }
        JComboBox<String> typeFilter=null,stockFilter=null;
        if(title.equals("Quản lý sản phẩm")){
            typeFilter=new JComboBox<>(new String[]{"Tất cả nguồn", "Vận hành", "DEMO"});
            stockFilter=new JComboBox<>(new String[]{"Tất cả tồn kho", "Còn hàng", "Sắp hết", "Hết hàng", "Chưa kiểm kê"});
            typeFilter.setPreferredSize(new Dimension(132,43));stockFilter.setPreferredSize(new Dimension(150,43));
            JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));filterBar.setOpaque(false);
            filterBar.add(typeFilter);filterBar.add(stockFilter);commands.add(filterBar,BorderLayout.EAST);
        }
        final JComboBox<String> origin=typeFilter,stock=stockFilter;
        Runnable refresh=()->sorter.setRowFilter(new RowFilter<DefaultTableModel,Integer>(){
            @Override public boolean include(Entry<? extends DefaultTableModel,? extends Integer> entry){
                String needle=search.getText().strip().toLowerCase(Locale.ROOT);
                boolean matches=needle.isEmpty();
                for(int i=0;i<entry.getValueCount()&&!matches;i++)
                    matches=String.valueOf(entry.getValue(i)).toLowerCase(Locale.ROOT).contains(needle);
                if(!matches)return false;
                if(origin==null)return true;
                String dataset=String.valueOf(entry.getValue(10)),state=String.valueOf(entry.getValue(4));
                int type=origin.getSelectedIndex();
                if(type==1&&dataset.contains("DEMO") || type==2&&!dataset.contains("DEMO"))return false;
                int sel=stock.getSelectedIndex();
                return sel==0||sel==1&&state.equals("CÒN HÀNG")||sel==2&&state.equals("SẮP HẾT")
                    ||sel==3&&(state.equals("HẾT HÀNG")||state.startsWith("ÂM"))
                    ||sel==4&&state.equals("CHƯA KIỂM KÊ");
            }
        });
        javax.swing.Timer filterDelay=new javax.swing.Timer(180,e->refresh.run());filterDelay.setRepeats(false);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){filterDelay.restart();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){filterDelay.restart();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){filterDelay.restart();}
        });
        if(origin!=null){origin.addActionListener(e->refresh.run());stock.addActionListener(e->refresh.run());}
        table.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&edit!=null)edit.run();}});
        JPanel mid=new JPanel(new BorderLayout(0,12));mid.setOpaque(false);mid.add(commands,BorderLayout.NORTH);mid.add(m.getRowCount()==0?emptyState(title,add):card(new JScrollPane(table)),BorderLayout.CENTER);p.add(mid,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private void productForm(String code){
        try{
            Object[] old=null;
            if(code!=null){
                List<Object[]> found=Db.query("SELECT MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL,MaNCC,BaoHanhThang,MoTa,DangKinhDoanh,IsDemo FROM DemoProducts WHERE MaSP=?",code);
                if(found.isEmpty()){warn("Không tìm thấy sản phẩm. Vui lòng làm mới.");return;}
                old=found.get(0);
            }
            String[] keys={"Mã sản phẩm","Tên sản phẩm","Danh mục","Thương hiệu","Giá nhập (VND)","Giá bán (VND)","Tổng nguồn hàng","Nguồn model (HTTPS, không bắt buộc)","Mã NCC (không bắt buộc)","Bảo hành (tháng)","Mô tả / ghi chú","Trạng thái kinh doanh"};
            JTextField[] fields=new JTextField[keys.length];
            JPanel form=new JPanel(new GridLayout(0,2,18,12));form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(14,18,12,18));
            for(int i=0;i<keys.length;i++){
                JLabel caption=new JLabel(keys[i]);caption.setFont(new Font("Segoe UI",Font.BOLD,12));
                caption.setForeground(MUTED);
                int original=i>=8?i+1:i; // Hidden legacy image URL column at old[8].
                String value=old==null?"":old[original]==null?"":String.valueOf(old[original]);
                if(old==null && Set.of(4,5,6,9).contains(i))value="0";
                if(old==null && i==11)value="1";
                if(old!=null && i==11)value=Boolean.TRUE.equals(old[original])?"1":"0";
                fields[i]=new JTextField(value);fields[i].setFont(new Font("Segoe UI",Font.PLAIN,13));
                fields[i].putClientProperty("JComponent.roundRect",true);
                fields[i].setPreferredSize(new Dimension(350,39));
                JPanel entry=new JPanel(new BorderLayout(0,6));entry.setOpaque(false);
                entry.add(caption,BorderLayout.NORTH);
                if(i==11){
                    JComboBox<String> activeSelect=new JComboBox<>(new String[]{"Đang kinh doanh", "Ngừng kinh doanh"});
                    activeSelect.setSelectedIndex("1".equals(value)?0:1);
                    JTextField hiddenValue=fields[i];
                    activeSelect.addActionListener(ev->hiddenValue.setText(activeSelect.getSelectedIndex()==0?"1":"0"));
                    entry.add(activeSelect,BorderLayout.CENTER);
                }else entry.add(fields[i],BorderLayout.CENTER);
                form.add(entry);
            }
            if(code!=null)fields[0].setEditable(false);
            JComboBox<String> dataMode=new JComboBox<>(new String[]{"DEMO / chưa xác minh", "VẬN HÀNH / dữ liệu đã kiểm kê"});
            dataMode.setSelectedIndex(old!=null && Boolean.FALSE.equals(old[13])?1:0);
            JLabel modeLabel=new JLabel("Loại dữ liệu / tình trạng kiểm kê");modeLabel.setFont(new Font("Segoe UI",Font.BOLD,12));modeLabel.setForeground(MUTED);
            JPanel dataset=new JPanel(new BorderLayout(0,6));dataset.setOpaque(false);dataset.add(modeLabel,BorderLayout.NORTH);dataset.add(dataMode,BorderLayout.CENTER);
            JLabel hint=new JLabel("Mã & tên bắt buộc  •  Giá / tồn chưa có: chọn DEMO  •  Không cần ảnh sản phẩm");
            hint.setFont(new Font("Segoe UI",Font.PLAIN,12));hint.setForeground(new Color(72,103,156));
            JPanel foot=new JPanel(new BorderLayout(0,12));foot.setOpaque(false);foot.setBorder(new EmptyBorder(6,18,15,18));
            foot.add(dataset,BorderLayout.NORTH);foot.add(hint,BorderLayout.SOUTH);
            JPanel container=new JPanel(new BorderLayout(0,8));container.setBackground(Color.WHITE);
            JLabel header=new JLabel(code==null?"  Thêm sản phẩm mới — Quản lý kho":"  Chỉnh sửa hồ sơ sản phẩm");
            header.setFont(new Font("Segoe UI",Font.BOLD,20));header.setForeground(INK);header.setBorder(new EmptyBorder(12,18,0,18));
            container.add(header,BorderLayout.NORTH);container.add(form,BorderLayout.CENTER);container.add(foot,BorderLayout.SOUTH);
            JScrollPane scroll=new JScrollPane(container);scroll.setBorder(new LineBorder(BORDER,1,true));
            scroll.setPreferredSize(new Dimension(900,Math.min(610,keys.length/2*73+135)));
            // Preserve entered values when validation fails instead of discarding the entire form.
            while(true){
            int ok=JOptionPane.showOptionDialog(this,scroll,code==null?"Thêm sản phẩm":"Sửa sản phẩm",
                JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,new String[]{"Lưu sản phẩm","Hủy"},"Lưu sản phẩm");
            if(ok!=0)return;
            try{
            String id=code==null?DomainRules.sku(fields[0].getText()):code;
            String name=DomainRules.required(fields[1].getText(),"Tên sản phẩm",220);
            String cat=DomainRules.required(fields[2].getText(),"Danh mục",80);
            String brand=DomainRules.required(fields[3].getText(),"Thương hiệu",80);
            long buy=parseNonNegative(fields[4].getText()),sell=parseNonNegative(fields[5].getText());
            if(buy>999999999999999999L||sell>999999999999999999L)throw new IllegalArgumentException("Giá vượt DECIMAL(18,0).");
            int qty=DomainRules.quantity(fields[6].getText());
            String source=DomainRules.https(fields[7].getText(),"Nguồn sản phẩm");
            if(source.length()>1000)throw new IllegalArgumentException("Nguồn sản phẩm không được quá 1000 ký tự.");
            String supplier=fields[8].getText().strip();
            if(supplier.length()>20)throw new IllegalArgumentException("Mã nhà cung cấp không được quá 20 ký tự.");
            int warranty=DomainRules.warranty(fields[9].getText());
            String description=fields[10].getText().strip();
            if(description.length()>1200)throw new IllegalArgumentException("Mô tả không được quá 1200 ký tự.");
            String activeText=fields[11].getText().strip();
            if(!activeText.equals("0")&&!activeText.equals("1"))throw new IllegalArgumentException("Trạng thái kinh doanh phải là 1 hoặc 0.");
            boolean active=activeText.equals("1");
            boolean isDemo=dataMode.getSelectedIndex()==0;
            if(!isDemo && (buy<=0 || sell<=0))throw new IllegalArgumentException("Dữ liệu VẬN HÀNH cần giá mua và giá bán đã xác minh (> 0). Với dữ liệu chưa biết giá hãy chọn DEMO.");
            if(!isDemo && code!=null && Boolean.TRUE.equals(old[13]) && !confirm("Chuyển SKU từ DEMO sang vận hành thật?\nChỉ thực hiện nếu giá và tồn kho đã kiểm kê, nguồn hàng đã xác minh."))return;
            runWrite("products",()->{
                try(Connection c=Db.open()){
                c.setAutoCommit(false);c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                try{
                    // Auto-create missing category and brand so adding a new SKU works immediately.
                    // In this dedicated transaction, no hidden external migration is needed.
                    try(PreparedStatement ps=c.prepareStatement("IF NOT EXISTS (SELECT 1 FROM dbo.DemoCategories WITH(UPDLOCK,HOLDLOCK) WHERE Name=?) INSERT INTO dbo.DemoCategories(Name) VALUES(?)")){
                        Db.bind(ps,cat,cat);ps.executeUpdate();
                    }
                    try(PreparedStatement ps=c.prepareStatement("IF NOT EXISTS (SELECT 1 FROM dbo.DemoBrands WITH(UPDLOCK,HOLDLOCK) WHERE Name=?) INSERT INTO dbo.DemoBrands(Name) VALUES(?)")){
                        Db.bind(ps,brand,brand);ps.executeUpdate();
                    }
                    if(!supplier.isEmpty())checkLookup(c,"DemoSuppliers",supplier,"Nhà cung cấp");
                    if(code==null){
                        try(PreparedStatement ps=c.prepareStatement("INSERT INTO DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL,MaNCC,BaoHanhThang,MoTa,DangKinhDoanh,IsDemo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)")){
                            Db.bind(ps,id,name,cat,brand,buy,sell,qty,source,"",supplier.isEmpty()?null:supplier,warranty,description,active,isDemo);ps.executeUpdate();
                        }
                    }else{
                        long sold;
                        try(PreparedStatement ps=c.prepareStatement("SELECT COALESCE(SUM(CASE WHEN o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0 THEN d.SoLuong ELSE 0 END),0) FROM DemoProducts p WITH(UPDLOCK,HOLDLOCK) LEFT JOIN DemoOrderDetails d ON d.MaSP=p.MaSP LEFT JOIN DemoOrders o ON o.MaDon=d.MaDon WHERE p.MaSP=? GROUP BY p.MaSP")){
                            ps.setString(1,id);try(ResultSet r=ps.executeQuery()){
                                if(!r.next())throw new IllegalArgumentException("Sản phẩm đã bị xóa; hãy làm mới.");
                                sold=r.getLong(1);
                            }
                        }
                        if(qty<sold)throw new IllegalArgumentException("Tổng nguồn hàng phải >= số đã bán ("+sold+").");
                        try(PreparedStatement ps=c.prepareStatement("UPDATE DemoProducts SET TenSanPham=?,DanhMuc=?,ThuongHieu=?,GiaNhap=?,GiaBan=?,TonDau=?,TrangNguon=?,MaNCC=?,BaoHanhThang=?,MoTa=?,DangKinhDoanh=?,IsDemo=? WHERE MaSP=?")){
                            Db.bind(ps,name,cat,brand,buy,sell,qty,source,supplier.isEmpty()?null:supplier,warranty,description,active,isDemo,id);
                            if(ps.executeUpdate()!=1)throw new IllegalStateException("Không cập nhật được sản phẩm.");
                        }
                    }
                    c.commit();
                }catch(Exception ex){c.rollback();throw ex;}
                }
                return "Đã lưu sản phẩm vào SQL Server.";
            });
            return;
            }catch(IllegalArgumentException ex){
                JOptionPane.showMessageDialog(this,ex.getMessage(),"Dữ liệu chưa hợp lệ — kiểm tra và sửa",JOptionPane.WARNING_MESSAGE);
            }
            }
        }catch(Exception ex){error(ex);}
    }
    private void checkLookup(Connection c,String table,String value,String label)throws SQLException{
        // The table identifier is chosen only from trusted constants above, never user input.
        if(!Set.of("DemoCategories","DemoBrands","DemoSuppliers").contains(table))throw new IllegalArgumentException("Bảng không được phép.");
        String column=table.equals("DemoSuppliers")?"MaNCC":"Name";
        try(PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM dbo."+table+" WHERE "+column+"=?")){
            ps.setString(1,value);
            try(ResultSet r=ps.executeQuery()){r.next();if(r.getInt(1)==0)throw new IllegalArgumentException(label+" không tồn tại: "+value);}
        }
    }
    private long parseNonNegative(String s){return DomainRules.nonNegativeLong(s,"Số tiền hoặc số lượng");}
    private void deleteProduct(String id){if(id==null)return;try{if(Db.scalarLong("SELECT (SELECT COUNT(*) FROM DemoOrderDetails WHERE MaSP=?)+(SELECT COUNT(*) FROM DemoStockReceipts WHERE MaSP=?)",id,id)>0){warn("Sản phẩm đã có trong lịch sử bán/nhập hàng; hãy sửa trạng thái sang ngừng bán.");return;}if(confirm("Xóa sản phẩm "+id+" khỏi SQL Server?")){Db.update("DELETE FROM DemoProducts WHERE MaSP=?",id);showPage("products");}}catch(Exception ex){error(ex);}}
    /** Save an actual filled workbook by default. The empty template is still optional. */
    private void saveBatchTemplate(){
        Object[] options={"128 SKU có dữ liệu tham khảo", "Mẫu trống", "Hủy"};
        int selection=JOptionPane.showOptionDialog(this,
            "Chọn mẫu Excel cần lưu. 128 SKU là DEMO, chưa xác minh giá và tồn kho. Không cần ảnh.",
            "Tải mẫu nhập sản phẩm",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,
            null,options,options[0]);
        if(selection<0||selection==2)return;
        boolean filled=selection==0;
        JFileChooser file=new JFileChooser();
        file.setDialogTitle("Lưu file mẫu nhập sản phẩm (.xlsx)");
        file.setSelectedFile(new File(filled?"TECHSTORE_128_SKU_DEMO_CO_DU_LIEU.xlsx":"TECHSTORE_MAU_TRONG.xlsx"));
        if(file.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path path=file.getSelectedFile().toPath();
        if(Files.exists(path)&&!confirm("File đã có. Ghi đè mẫu tại:\n"+path+"?"))return;
        try(InputStream in=Main.class.getResourceAsStream(filled?
            "/templates/SAN_PHAM_128_CO_DU_LIEU.xlsx":"/templates/SAN_PHAM_MAU.xlsx")){
            if(in==null)throw new IOException("JAR thiếu file Excel mẫu. Vui lòng build lại source V5.4.");
            Files.copy(in,path,StandardCopyOption.REPLACE_EXISTING);
            info("Đã lưu Excel tại:\n"+path+"\n\n"+
                (filled?"Gồm 128 SKU DEMO có tên/model/nguồn, chưa có giá/tồn/ảnh xác minh.":"Mẫu trống, điền từ dòng 2.")+
                "\nMở Nhập Excel để xem trước và chủ động xác nhận ghi SQL. Không cần ảnh.");
        }catch(Exception e){error(e);}
    }
    /** Explicit, auditable import of product REFERENCE records bundled with the application. */
    private void importBundledCatalog(){
        String question="Nhập 128 SKU từ danh mục tham khảo có sẵn vào SQL Server?\n\n"
            +"Nguồn: 100 model cần kiểm duyệt + 28 model tham khảo trong dự án.\n"
            +"Tất cả ghi nhãn DEMO, KHÔNG kinh doanh, giá 0, tồn kho 0, chưa có ảnh duyệt.\n"
            +"Mã SKU đã tồn tại sẽ BỎ QUA (không ghi đè dữ liệu).\n\n"
            +"Đây là thao tác ghi SQL có chủ đích, không phải giao dịch bán hàng.";
        if(!confirm(question))return;
        JDialog dialog=new JDialog(this,"Nhập catalog tham khảo — SQL Server",false);
        dialog.setLayout(new BorderLayout(10,12));
        JTextArea log=new JTextArea("Đang kiểm tra 128 SKU và ghi vào SQL...\n");
        log.setFont(new Font("Consolas",Font.PLAIN,13));log.setEditable(false);
        log.setBorder(new EmptyBorder(16,18,16,18));
        dialog.add(new JScrollPane(log),BorderLayout.CENTER);
        JProgressBar progress=new JProgressBar();progress.setIndeterminate(true);
        JButton close=new PremiumUI.Action("Đóng",BLUE,true);close.setEnabled(false);
        JPanel footer=new JPanel(new BorderLayout(12,0));footer.setBorder(new EmptyBorder(5,18,16,18));
        footer.add(progress,BorderLayout.CENTER);footer.add(close,BorderLayout.EAST);
        dialog.add(footer,BorderLayout.SOUTH);dialog.setSize(720,440);dialog.setLocationRelativeTo(this);
        close.addActionListener(e->dialog.dispose());
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        new SwingWorker<ProductBatchImport.Report,String>(){
            @Override protected ProductBatchImport.Report doInBackground()throws Exception{
                return BundledCatalog.importAfterConsent(this::publish);
            }
            @Override protected void process(List<String> msgs){for(String msg:msgs)log.append(msg+"\n");}
            @Override protected void done(){
                progress.setIndeterminate(false);close.setEnabled(true);
                try{
                    ProductBatchImport.Report r=get();
                    log.append("\nSQL COMMIT: "+r.added()+" SKU thêm mới, "+r.skipped()+" đã có, "+r.updated()+" cập nhật.\n");
                    log.append("Đây là dữ liệu DEMO, giá/tồn thật: CHƯA CÓ. Ảnh sản phẩm KHÔNG BẮT BUỘC.\n");
                    showPage("products");
                }catch(Exception ex){
                    Throwable cause=ex.getCause()==null?ex:ex.getCause();
                    log.append("\nKHÔNG THÀNH CÔNG: "+cause.getMessage()+"\nKiểm tra JDBC và schema SQL; không tự xóa hay reset CSDL.\n");
                }
            }
        }.execute();dialog.setVisible(true);
    }
    /** Safe one-click Excel/CSV/ZIP importer: previews SQL state, then confirms. */
    private void importProductWorkbook(){
        JFileChooser chooser=new JFileChooser();
        chooser.setDialogTitle("Nhập sản phẩm + ảnh: Excel / CSV / ZIP");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Sản phẩm (*.xlsx, *.csv, *.zip)","xlsx","csv","zip"));
        if(chooser.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path input=chooser.getSelectedFile().toPath();
        JDialog dialog=new JDialog(this,"Nhập Excel + ảnh — TechStore Manager",false);
        dialog.setLayout(new BorderLayout(8,8));
        JTextArea info=new JTextArea("Đang đọc file và kiểm tra với SQL Server...\n");
        info.setEditable(false);info.setFont(new Font("Monospaced",Font.PLAIN,12));
        dialog.add(new JScrollPane(info),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JCheckBox update=new JCheckBox("Cho phép cập nhật mã đã có (không đổi tồn đầu)");
        update.setSelected(false);
        JButton importBtn=new JButton("Xác nhận nhập"),close=new JButton("Đóng");
        importBtn.setEnabled(false);bottom.add(update);bottom.add(importBtn);bottom.add(close);
        dialog.add(bottom,BorderLayout.SOUTH);
        dialog.setSize(790,530);dialog.setLocationRelativeTo(this);
        final ProductBatchImport.Prepared[] prepared=new ProductBatchImport.Prepared[1];
        final boolean[] busy={true};
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        close.addActionListener(e->{if(!busy[0])dialog.dispose();});
        dialog.addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){if(!busy[0])dialog.dispose();}
            @Override public void windowClosed(WindowEvent e){
            if(prepared[0]!=null){prepared[0].close();prepared[0]=null;}
        }});
        new SwingWorker<String,Void>(){
            @Override protected String doInBackground()throws Exception{
                ProductBatchImport.Prepared p=ProductBatchImport.prepare(input);
                try{String preview=ProductBatchImport.preview(p);prepared[0]=p;return preview;}
                catch(Exception ex){p.close();throw ex;}
            }
            @Override protected void done(){
                try{info.setText(get());importBtn.setEnabled(true);}
                catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();info.setText("KHÔNG THỂ NHẬP — chưa thay đổi CSDL:\n"+cause.getMessage());}
                finally{busy[0]=false;}
            }
        }.execute();
        importBtn.addActionListener(e->{
            ProductBatchImport.Prepared p=prepared[0];if(p==null)return;
            String confirmText="Nhập "+p.items.size()+" sản phẩm vào SQL Server?\n"
                +(update.isSelected()?"Các mã đã có sẽ cập nhật thông tin, không thay đổi tồn đầu.\n":"Các mã đã có sẽ được BỎ QUA.\n")
                +"Ảnh cục bộ sẽ được nhập sau khi SQL commit; có thể cần xử lý lỗi ảnh riêng.\n"
                +"Không tải ảnh URL. Chỉ sử dụng ảnh đúng model và có quyền sử dụng.";
            if(!confirm(confirmText))return;
            busy[0]=true;importBtn.setEnabled(false);update.setEnabled(false);
            info.append("\n\nĐANG GHI DỮ LIỆU...\n");
            boolean doUpdate=update.isSelected();
            new SwingWorker<ProductBatchImport.Report,String>(){
                @Override protected ProductBatchImport.Report doInBackground()throws Exception{
                    return ProductBatchImport.apply(p,doUpdate,this::publish);
                }
                @Override protected void process(List<String> messages){for(String m:messages)info.append(m+"\n");}
                @Override protected void done(){
                    try{
                        ProductBatchImport.Report r=get();
                        info.append("\nĐÃ NHẬP SQL: +"+r.added()+" | cập nhật "+r.updated()+" | bỏ qua "+r.skipped()+"\n");
                        info.append("Ảnh: +"+r.copiedPhotos()+" | đã có "+r.existingPhotos()+" | không nhập/lỗi "+r.failedPhotos()+"\n");
                        if(r.failedPhotos()>0)info.append("Cần xem log ảnh. SQL đã COMMIT và KHÔNG bị rollback bởi lỗi ảnh.\n");
                        info.append("Ảnh nhập thủ công cần xác minh model và giấy phép trước khi công bố.\n");
                        if("products".equals(activePage))showPage("products");
                    }catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();info.append("\nLỖI GHI SQL — đã rollback giao dịch: "+cause.getMessage()+"\n");}
                    finally{busy[0]=false;if(prepared[0]!=null){prepared[0].close();prepared[0]=null;}}
                }
            }.execute();
        });
        dialog.setVisible(true);
    }
    /** Copy reviewed local photos to assets/products, matched ONLY by exact SQL product code. */
    private void importBulkProductImages(){
        JFileChooser chooser=new JFileChooser();
        chooser.setDialogTitle("Chọn thư mục ảnh (ví dụ: LT001.jpg, RAM001_2.png)");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if(chooser.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path incoming=chooser.getSelectedFile().toPath();
        if(!confirm("Nhập ảnh hàng loạt từ thư mục:\n"+incoming+"\n\n"
            +"Ghép ảnh CHỈ theo đúng mã sản phẩm đang có trong SQL Server.\n"
            +"Ví dụ: LT001.jpg và LT001_2.jpg sẽ gắn cho LT001.\n"
            +"Ảnh đã có sẽ được bỏ qua, không ghi đè.\n\n"
            +"Chỉ nhập ảnh mà bạn được phép sử dụng; cần tự kiểm tra ảnh đúng model."))return;
        JDialog d=new JDialog(this,"Nhập ảnh sản phẩm hàng loạt",false);
        JTextArea status=new JTextArea("Đang lấy mã sản phẩm từ SQL Server...\n");
        status.setEditable(false);status.setFont(new Font("Monospaced",Font.PLAIN,12));
        d.add(new JScrollPane(status),BorderLayout.CENTER);
        JProgressBar bar=new JProgressBar();bar.setIndeterminate(true);
        d.add(bar,BorderLayout.SOUTH);d.setSize(660,335);d.setLocationRelativeTo(this);
        new SwingWorker<BulkPhotoImport.Outcome,String>(){
            @Override protected BulkPhotoImport.Outcome doInBackground() throws Exception{
                List<Object[]> rows=Db.query("SELECT MaSP FROM DemoProducts ORDER BY MaSP");
                List<String> sku=new ArrayList<>();
                for(Object[] row:rows)sku.add(String.valueOf(row[0]));
                if(sku.isEmpty())throw new IllegalStateException("SQL Server chưa có sản phẩm. Hãy nhập sản phẩm trước.");
                publish("Đối chiếu "+sku.size()+" mã sản phẩm từ CSDL.\n");
                return BulkPhotoImport.importFolder(incoming,ProductImages.imageDirectory(),sku,this::publish);
            }
            @Override protected void process(List<String> lines){for(String line:lines)status.append(line+"\n");}
            @Override protected void done(){
                bar.setIndeterminate(false);
                try{
                    BulkPhotoImport.Outcome out=get();
                    status.append("\nXong: "+out.imported()+" ảnh mới | "+out.existing()+" đã có | "+out.rejected()+" không nhập\n");
                    status.append("Lưu ý: mã file khớp sản phẩm, nội dung ảnh/giấy phép phải tự xác minh.\n");
                    if("products".equals(activePage))showPage("products");
                }catch(Exception ex){status.append("LỖI: "+ex.getMessage()+"\n");}
            }
        }.execute();
        d.setVisible(true);
    }
    /** Downloads the four documented, freely reusable product photos without touching SQL Server. */
    private void downloadProductImages(){
        if(!confirm("Tải tối đa 4 ảnh sản phẩm thật từ Wikimedia Commons theo CC BY-SA 4.0?\n"
                +"Tác giả, giấy phép, nguồn và chỉnh sửa ảnh ghi trong docs/LICENSE_REAL_IMAGES.md.\n"
                +"Chỉ áp dụng SKU cũ: MOU001, MOU005, MOU006, MOU008. "
                +"KHÔNG tự gắn ảnh cho 128 SKU mới (TSMOU...) và không coi ảnh chưa duyệt là ảnh xác minh."))return;
        JDialog dialog=new JDialog(this,"Đang tải ảnh thật",false);
        dialog.setLayout(new BorderLayout(10,10));
        JTextArea status=new JTextArea("Đang kết nối Wikimedia Commons...\n");
        status.setEditable(false);status.setFont(new Font("Monospaced",Font.PLAIN,12));
        dialog.add(new JScrollPane(status),BorderLayout.CENTER);
        JProgressBar bar=new JProgressBar(0,ProductImages.sources().size());bar.setStringPainted(true);
        dialog.add(bar,BorderLayout.SOUTH);
        dialog.setSize(560,255);dialog.setLocationRelativeTo(this);
        new SwingWorker<int[],String>(){
            @Override protected int[] doInBackground(){
                int downloaded=0,existing=0,errors=0,index=0;
                for(ProductImages.Source photo:ProductImages.sources().values()){
                    try{
                        if(ProductImages.downloadOne(photo.sku())){downloaded++;publish("ĐÃ TẢI "+photo.sku());}
                        else {existing++;publish("ĐÃ CÓ "+photo.sku());}
                    }catch(Exception e){errors++;publish("LỖI "+photo.sku()+": "+e.getMessage());}
                    setProgress(++index*100/ProductImages.sources().size());
                }
                return new int[]{downloaded,existing,errors};
            }
            @Override protected void process(List<String> messages){
                for(String line:messages)status.append(line+"\n");
                bar.setValue(Math.min(ProductImages.sources().size(),(int)Math.round(getProgress()*ProductImages.sources().size()/100.0)));
            }
            @Override protected void done(){
                try{int[] r=get();status.append("\nXONG: mới "+r[0]+", đã có "+r[1]+", lỗi "+r[2]+".\n");}
                catch(Exception ex){status.append("LỖI: "+ex.getMessage()+"\n");}
                bar.setValue(ProductImages.sources().size());
                if("products".equals(activePage))showPage("products");
            }
        }.execute();
        dialog.setVisible(true);
    }
    private void imageFromRow(DefaultTableModel m){
        String id=selected(m,"Mã SP");if(id==null)return;
        try{
            List<Object[]> r=Db.query("SELECT HinhAnhURL,TrangNguon FROM DemoProducts WHERE MaSP=?",id);
            if(r.isEmpty())return;
            String url=Objects.toString(r.get(0)[0],"");String source=Objects.toString(r.get(0)[1],"");
            ProductImages.Source attribution=ProductImages.isVerifiedCommons(id)?ProductImages.source(id):null;
            JPanel preview=new JPanel(new BorderLayout(10,10));
            List<Path> photos=ProductImages.allPhotos(id);
            if(!photos.isEmpty()){
                JLabel picture=new JLabel("",SwingConstants.CENTER);
                JLabel count=new JLabel("",SwingConstants.CENTER);
                int[] index={0};
                Runnable refreshPhoto=()->{
                    try{
                        picture.setIcon(ProductImages.previewFile(photos.get(index[0])));
                        picture.setText("");
                        count.setText("Ảnh "+(index[0]+1)+"/"+photos.size()+" • "+ProductImages.originLabel(photos.get(index[0])));
                    }catch(Exception e){picture.setText("Không đọc được ảnh: "+e.getMessage());picture.setIcon(null);}
                };
                refreshPhoto.run();
                picture.setPreferredSize(new Dimension(560,325));
                preview.add(new JScrollPane(picture),BorderLayout.CENTER);
                JButton previous=new JButton("◀ Trước"),next=new JButton("Tiếp ▶");
                previous.addActionListener(e->{index[0]=(index[0]+photos.size()-1)%photos.size();refreshPhoto.run();});
                next.addActionListener(e->{index[0]=(index[0]+1)%photos.size();refreshPhoto.run();});
                JPanel navigation=new JPanel(new BorderLayout());
                navigation.add(previous,BorderLayout.WEST);navigation.add(count,BorderLayout.CENTER);navigation.add(next,BorderLayout.EAST);
                if(photos.size()==1){previous.setEnabled(false);next.setEnabled(false);}
                preview.add(navigation,BorderLayout.NORTH);
            }else{
                JLabel missing=new JLabel("Chưa có ảnh cục bộ cho mã "+id+". Dùng Nhập ảnh loạt / Tải ảnh CC.",SwingConstants.CENTER);
                missing.setPreferredSize(new Dimension(540,250));preview.add(missing,BorderLayout.CENTER);
            }
            String credit=attribution==null?"Ảnh chưa có nguồn/giấy phép CC được xác minh. Nếu nhập thủ công, phải kiểm tra model và quyền sử dụng trước khi báo cáo.":
                "Tác giả: "+attribution.author()+" | "+attribution.license()+"\n"
                +"Nguồn Commons: "+attribution.pageUrl()+"\n"
                +"Thông tin này áp dụng cho ảnh chính từ Commons. Ảnh phụ có nguồn riêng (nếu có).";
            JTextArea refs=new JTextArea(credit+"\nNguồn model: "+(source.isBlank()?"Chưa có":source)
                +"\nURL ảnh bán hàng chưa xác minh quyền: "+(url.isBlank()?"Không có":url));
            refs.setLineWrap(true);refs.setWrapStyleWord(true);refs.setEditable(false);refs.setRows(6);
            preview.add(new JScrollPane(refs),BorderLayout.SOUTH);
            String[] opts={"Đóng","Nguồn ảnh Commons","Nguồn sản phẩm"};
            int choice=JOptionPane.showOptionDialog(this,preview,"Ảnh thật sản phẩm "+id,JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,null,opts,opts[0]);
            if(choice==1&&attribution!=null)openHttps(attribution.pageUrl());
            if(choice==2&&!source.isBlank())openHttps(source);
        }catch(Exception ex){error(ex);}
    }
    private void openHttps(String value)throws Exception{
        URI uri=URI.create(DomainRules.https(value,"Liên kết"));
        if(!Desktop.isDesktopSupported())throw new UnsupportedOperationException("Máy chưa hỗ trợ mở trình duyệt.");
        Desktop.getDesktop().browse(uri);
    }
    private void lookup(String title,String column,PageData data){
        if(!column.equals("DanhMuc")&&!column.equals("ThuongHieu"))throw new IllegalArgumentException("Invalid column");
        String table=column.equals("DanhMuc")?"DemoCategories":"DemoBrands";
        String pageKey=column.equals("DanhMuc")?"categories":"brands";
        DefaultTableModel m=model("Tên","Tổng SKU","Vận hành","Tham khảo");
        for(Object[] r:data.rows)m.addRow(r);
        JPanel p=page(title,"Phân loại sản phẩm theo nhóm hàng và nguồn dữ liệu.");
        JTable t=grid(m);JPanel pane=new JPanel(new BorderLayout(0,12));pane.setOpaque(false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);
        controls.add(btn("Thêm",()->{
            String val=JOptionPane.showInputDialog(this,"Nhập tên "+title.toLowerCase()+":");
            if(val==null)return;val=val.trim();if(val.isEmpty()){warn("Tên không được rỗng.");return;}
            try{Db.update("INSERT INTO "+table+"(Name) VALUES(?)",val);showPage(pageKey);}catch(Exception ex){error(ex);}
        }));
        controls.add(btn("Sửa tên",()->{
            int r=t.getSelectedRow();if(r<0){warn("Chọn một dòng trước.");return;}
            String old=String.valueOf(m.getValueAt(t.convertRowIndexToModel(r),0));
            String value=JOptionPane.showInputDialog(this,"Tên mới:",old);
            if(value==null||value.trim().isEmpty()||value.trim().equals(old))return;
            try(Connection c=Db.open()){
                c.setAutoCommit(false);
                try(PreparedStatement insert=c.prepareStatement("INSERT INTO "+table+"(Name) VALUES(?)");
                    PreparedStatement update=c.prepareStatement("UPDATE DemoProducts SET "+column+"=? WHERE "+column+"=?");
                    PreparedStatement remove=c.prepareStatement("DELETE FROM "+table+" WHERE Name=?")){
                    insert.setString(1,value.trim());insert.executeUpdate();
                    update.setString(1,value.trim());update.setString(2,old);update.executeUpdate();
                    remove.setString(1,old);remove.executeUpdate();c.commit();
                }catch(Exception ex){c.rollback();throw ex;}
                showPage(pageKey);
            }catch(Exception ex){error(ex);}
        }));
        controls.add(btn("Xóa",()->{
            int r=t.getSelectedRow();if(r<0){warn("Chọn một dòng trước.");return;}
            int mr=t.convertRowIndexToModel(r);String val=String.valueOf(m.getValueAt(mr,0));
            if(((Number)m.getValueAt(mr,1)).longValue()>0){warn("Còn sản phẩm thuộc nhóm này. Hãy chuyển sản phẩm trước.");return;}
            if(!confirm("Xóa "+val+"?"))return;
            try{Db.update("DELETE FROM "+table+" WHERE Name=?",val);showPage(pageKey);}catch(Exception ex){error(ex);}
        }));
        EntityBatchImport.Kind bulkKind=column.equals("DanhMuc")?EntityBatchImport.Kind.CATEGORIES:EntityBatchImport.Kind.BRANDS;
        controls.add(btn("Nhập Excel / CSV",()->importEntityWorkbook(bulkKind)));
        controls.add(btn("Tải mẫu Excel",()->saveEntityTemplate(bulkKind)));
        controls.add(btn("Xuất Excel",()->exportXlsx(m)));
        pane.add(controls,BorderLayout.NORTH);pane.add(card(new JScrollPane(t)),BorderLayout.CENTER);
        p.add(pane,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private void customers(PageData data){
        DefaultTableModel m=model("Mã KH","Tên khách hàng","Email","Loại dữ liệu");for(Object[] r:data.rows)m.addRow(r);
        tablePage("Quản lý khách hàng","Danh sách khách hàng theo nguồn dữ liệu",m,()->customerForm(null),()->editSelected(m,this::customerForm),()->deleteCustomer(selected(m,"Mã KH")),null);
    }
    /** Every business module has an independent Excel template, validated preview and atomic import. */
    private void saveEntityTemplate(EntityBatchImport.Kind kind){
        JFileChooser file=new JFileChooser();file.setDialogTitle("Lưu mẫu chuẩn cho "+kind.label);
        file.setSelectedFile(new File(kind.fileName));
        if(file.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path dest=file.getSelectedFile().toPath();
        if(Files.exists(dest)&&!confirm("Ghi đè file mẫu?\n"+dest))return;
        try(InputStream in=Main.class.getResourceAsStream("/imports/"+kind.fileName)){
            if(in==null)throw new IOException("Thiếu tài nguyên mẫu: "+kind.fileName);
            Files.copy(in,dest,StandardCopyOption.REPLACE_EXISTING);
            info("Đã lưu biểu mẫu: "+dest);
        }catch(Exception ex){error(ex);}
    }
    private void importEntityWorkbook(EntityBatchImport.Kind kind){
        JFileChooser chooser=new JFileChooser();chooser.setDialogTitle("Nhập "+kind.label+" từ Excel / CSV");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel hoặc CSV (*.xlsx, *.csv)","xlsx","csv"));
        if(chooser.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path path=chooser.getSelectedFile().toPath();
        JDialog d=new JDialog(this,"Kiểm tra nhập: "+kind.label,false);
        d.setLayout(new BorderLayout(10,10));
        JTextArea details=new JTextArea("Đang đọc và xác minh tập tin, chưa thay đổi SQL...",16,75);
        details.setEditable(false);details.setFont(new Font("Consolas",Font.PLAIN,13));
        details.setMargin(new Insets(14,16,14,16));
        d.add(new JScrollPane(details),BorderLayout.CENTER);
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton apply=btn("XÁC NHẬN NHẬP SQL",()->{});apply.setEnabled(false);
        JButton close=btn("Đóng",d::dispose);
        bar.add(apply);bar.add(close);d.add(bar,BorderLayout.SOUTH);
        d.setSize(850,530);d.setLocationRelativeTo(this);
        final EntityBatchImport.Preview[] ready={null};
        new SwingWorker<EntityBatchImport.Preview,Void>(){
            protected EntityBatchImport.Preview doInBackground()throws Exception{return EntityBatchImport.prepare(kind,path);}
            protected void done(){
                try{ready[0]=get();details.setText(ready[0].report());apply.setEnabled(true);}
                catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();details.setText("ĐÃ DỪNG - KHÔNG GHI SQL\n"+cause.getMessage());}
            }
        }.execute();
        apply.addActionListener(e->{
            if(ready[0]==null)return;
            if(!confirm("Đã xem trước "+ready[0].rows().size()+" dòng "+kind.label+".\n"+
                 "Chỉ nhập các mã chưa tồn tại. Giao dịch DEMO sẽ có cờ mô phỏng.\n"+
                 "Bạn đã sao lưu dữ liệu cần thiết và đồng ý ghi SQL Server?"))return;
            apply.setEnabled(false);details.append("\n\nĐANG LƯU / TRANSACTION...\n");
            new SwingWorker<EntityBatchImport.Result,Void>(){
                protected EntityBatchImport.Result doInBackground()throws Exception{return EntityBatchImport.apply(ready[0]);}
                protected void done(){try{
                    EntityBatchImport.Result r=get();details.append("THÀNH CÔNG: "+r.inserted()+" mới / "+r.skipped()+" mã có sẵn.\n"+
                      "Không thay đổi các bản ghi đã tồn tại; vui lòng làm mới để kiểm tra.\n");
                    showPage(activePage);
                }catch(Exception ex){Throwable cause=ex.getCause()==null?ex:ex.getCause();details.append("ĐÃ ROLLBACK / LỖI: "+cause.getMessage()+"\n");}
                }
            }.execute();
        });
        d.setVisible(true);
    }
    private void customerForm(String id){try{
        Object[] old=null;if(id!=null){List<Object[]> x=Db.query("SELECT MaKH,HoTen,Email FROM DemoCustomers WHERE MaKH=? AND IsSynthetic=0",id);if(x.isEmpty()){warn("Khách hàng DEMO chỉ được xem, không thể sửa. Hãy thêm khách vận hành mới.");return;}old=x.get(0);}
        String[] names={"Mã khách hàng","Họ tên","Email (không bắt buộc)"};JTextField[] f=new JTextField[3];JPanel form=new JPanel(new GridLayout(3,2,10,10));for(int i=0;i<3;i++){form.add(new JLabel(names[i]));f[i]=new JTextField(old==null?"":old[i]==null?"":String.valueOf(old[i]));form.add(f[i]);}if(id!=null)f[0].setEditable(false);
        if(JOptionPane.showConfirmDialog(this,form,id==null?"Thêm khách hàng":"Sửa khách hàng",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        String k=f[0].getText().trim(),name=f[1].getText().trim(),email=f[2].getText().trim();if(k.isEmpty()||name.isEmpty())throw new IllegalArgumentException("Mã và tên không được rỗng.");if(!email.isEmpty()&&!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))throw new IllegalArgumentException("Email không hợp lệ.");
        if(id==null)Db.update("INSERT INTO DemoCustomers(MaKH,HoTen,Email,IsSynthetic) VALUES (?,?,?,0)",k,name,email);else Db.update("UPDATE DemoCustomers SET HoTen=?,Email=? WHERE MaKH=? AND IsSynthetic=0",name,email,id);
        showPage("customers");
    }catch(Exception ex){error(ex);}}
    private void deleteCustomer(String id){if(id==null)return;try{if(Db.scalarLong("SELECT COUNT(*) FROM DemoOrders WHERE MaKH=?",id)>0){warn("Khách đã có đơn hàng; không xóa để bảo toàn lịch sử.");return;}if(confirm("Xóa khách hàng "+id+"?")){int changed=Db.update("DELETE FROM DemoCustomers WHERE MaKH=? AND IsSynthetic=0",id);if(changed==0)warn("Không xóa khách hàng DEMO (chỉ xem).");showPage("customers");}}catch(Exception ex){error(ex);}}
    private void addModeButton(String text,Runnable action){
        if(body.getComponentCount()>0 && body.getComponent(0) instanceof JPanel p){
            JPanel strip=new JPanel(new FlowLayout(FlowLayout.LEFT));strip.setOpaque(false);strip.add(btn(text,action));p.add(strip,BorderLayout.SOUTH);
        }
    }
    private void suppliers(PageData data){
        if(data.synthetic){DefaultTableModel sim=model("Mã NCC","Nhà cung cấp","SKU","Phiếu nhập","SL nhập","Giá trị nhập mẫu");for(Object[] r:data.rows)sim.addRow(r);
            tablePage("Nhà cung cấp • Trình diễn 2026","Danh sách nhà cung cấp • Chỉ xem",sim,null,null,null,null);
            addModeButton("Quản lý NCC vận hành",()->{demoSupplierView=false;showPage("suppliers");});return;}
        DefaultTableModel m=model("Mã NCC","Tên nhà cung cấp","Điện thoại","Email","Địa chỉ");for(Object[] r:data.rows)m.addRow(r);
        tablePage("Nhà cung cấp","Quản lý nhà cung cấp vận hành",m,()->supplierForm(null),()->editSelected(m,this::supplierForm),()->deleteSupplier(selected(m,"Mã NCC")),null);
        addModeButton("Xem nhà cung cấp 2026",()->{demoSupplierView=true;showPage("suppliers");});
    }
    private void supplierForm(String id){try{
        Object[] old=null;if(id!=null){List<Object[]> r=Db.query("SELECT MaNCC,TenNCC,DienThoai,Email,DiaChi FROM DemoSuppliers WHERE MaNCC=?",id);if(r.isEmpty())return;old=r.get(0);}
        String[] keys={"Mã nhà cung cấp","Tên nhà cung cấp","Điện thoại","Email","Địa chỉ"};JTextField[] f=new JTextField[5];JPanel form=new JPanel(new GridLayout(5,2,10,9));for(int i=0;i<5;i++){form.add(new JLabel(keys[i]));f[i]=new JTextField(old==null?"":old[i]==null?"":String.valueOf(old[i]));form.add(f[i]);}if(id!=null)f[0].setEditable(false);
        if(JOptionPane.showConfirmDialog(this,form,id==null?"Thêm NCC":"Sửa NCC",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        String[] v=new String[5];for(int i=0;i<5;i++)v[i]=f[i].getText().trim();if(v[0].isEmpty()||v[1].isEmpty())throw new IllegalArgumentException("Mã và tên nhà cung cấp bắt buộc.");
        if(id==null)Db.update("INSERT INTO DemoSuppliers(MaNCC,TenNCC,DienThoai,Email,DiaChi) VALUES(?,?,?,?,?)",(Object[])v);
        else Db.update("UPDATE DemoSuppliers SET TenNCC=?,DienThoai=?,Email=?,DiaChi=? WHERE MaNCC=?",v[1],v[2],v[3],v[4],id);
        showPage("suppliers");
    }catch(Exception ex){error(ex);}}
    private void deleteSupplier(String id){if(id==null)return;try{if(confirm("Xóa nhà cung cấp "+id+"?")){Db.update("DELETE FROM DemoSuppliers WHERE MaNCC=?",id);showPage("suppliers");}}catch(Exception ex){error(ex);}}
    /** V4.1 audit-only page. All SQL was loaded by SwingWorker, not by the EDT. */
    private void stockLedgerPage(PageData data) {
        JPanel p=page("Nhật ký kho và đối chiếu",
            "Tồn theo sổ = tồn tại lúc cài migration + mọi biến động sau đó; không tự sửa số liệu.");
        JTabbedPane tabs=new PremiumUI.Tabs();
        DefaultTableModel balance=model("SKU","Sản phẩm","Tồn hệ thống","Tồn nhật ký","Chênh lệch");
        for(Object[] r:data.rows)balance.addRow(r);
        long wrong=StockLedger.mismatchedCount(data.rows);
        JPanel summary=new JPanel(new BorderLayout(0,10));summary.setOpaque(false);
        JLabel state=new JLabel(wrong==0?
            "ĐỐI CHIẾU SỔ VẬN HÀNH KHỚP: "+data.rows.size()+" SKU (chưa phải kiểm kê thực tế)":
            "CẢNH BÁO: "+wrong+" / "+data.rows.size()+" SKU có chênh lệch – cần kiểm tra thủ công");
        state.setForeground(wrong==0?new Color(22,140,91):new Color(190,55,40));
        state.setFont(new Font("Segoe UI",Font.BOLD,15));summary.add(state,BorderLayout.NORTH);
        summary.add(card(new JScrollPane(grid(balance))),BorderLayout.CENTER);
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT));bar.setOpaque(false);
        bar.add(btn("Xuất Excel đối chiếu",()->exportXlsx(balance)));
        bar.add(btn("Kiểm tra lại",()->showPage("ledger")));
        summary.add(bar,BorderLayout.SOUTH);
        tabs.addTab("Đối chiếu tồn kho",summary);
        DefaultTableModel history=model("ID","Ngày UTC","SKU","Sự kiện","Tăng / giảm","Chứng từ","Mã chứng từ","Nguồn","Tài khoản SQL");
        for(Object[] event:data.ledgerEvents)history.addRow(event);
        JPanel audit=new JPanel(new BorderLayout(0,8));audit.setOpaque(false);
        audit.add(card(new JScrollPane(grid(history))),BorderLayout.CENTER);
        JButton export=btn("Xuất Excel lịch sử",()->exportXlsx(history));
        JPanel a=new JPanel(new FlowLayout(FlowLayout.LEFT));a.setOpaque(false);a.add(export);
        audit.add(a,BorderLayout.SOUTH);tabs.addTab("Giao dịch gần nhất (500)",audit);
        JTextArea info=new JTextArea("NHẬT KÝ CHỈ ĐỌC – CHƯA PHẢI CƠ SỞ TÍNH TỒN CHÍNH.\n\n"
            +"BASELINE: số dư tại thời điểm cài migration 09.\n"
            +"OPENING: tồn của SKU tạo mới.\n"
            +"SUPPLY_DELTA: thay đổi tổng nguồn hàng (nhập hoặc điều chỉnh trực tiếp).\n"
            +"SALE_DELTA: phát sinh/sửa/xóa dòng hóa đơn đã hoàn thành.\n"
            +"ORDER_STATUS: hủy hoặc kích hoạt lại đơn đã hoàn thành.\n"
            +"CLOSING: đóng SKU chưa có quan hệ đơn hàng.\n\n"
            +"Chênh lệch khác 0 phải kiểm tra tại SSMS. Không sửa bằng cách reset dữ liệu.\n"
            +"Mốc thời gian UTC. Tài khoản SQL chỉ là người dùng kết nối CSDL, không xác định nhân viên ứng dụng.\n"
            +"Cần backup SQL trước migration. Không chạy trên dữ liệu thật khi chưa xác minh.\n"
            +"Dữ liệu lịch sử cần được đối chiếu, không thay thế cho kiểm kê thực tế.");
        info.setLineWrap(true);info.setWrapStyleWord(true);info.setEditable(false);
        info.setFont(new Font("Segoe UI",Font.PLAIN,14));
        tabs.addTab("Nguyên tắc kiểm toán",card(new JScrollPane(info)));
        if(!data.demoJournal.isEmpty()){
            DefaultTableModel sim=model("Ngày mô phỏng","Mã chứng từ","SKU","Loại","Biến động SL");
            for(Object[] r:data.demoJournal)sim.addRow(r);
            JPanel demoPanel=new JPanel(new BorderLayout(0,8));demoPanel.setOpaque(false);
            demoPanel.add(new JLabel("500 biến động gần nhất theo ngày mô phỏng • không phải nhật ký vận hành"),BorderLayout.NORTH);
            demoPanel.add(card(new JScrollPane(grid(sim))),BorderLayout.CENTER);
            demoPanel.add(btn("Xuất Excel",()->exportXlsx(sim)),BorderLayout.SOUTH);tabs.addTab("Biến động 2026",demoPanel);
            if(stockSynthetic)tabs.setSelectedIndex(tabs.getTabCount()-1);
        }
        p.add(tabs,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }

    private void readinessPage(PageData data){
        JPanel p=page("Trung tâm đối soát dữ liệu","Xác thực SKU, giá và tồn kho; hình ảnh không phải điều kiện của hệ thống quản lý kho.");
        JPanel head=new JPanel(new GridLayout(1,4,12,10));head.setOpaque(false);
        long official=0,demo=0,missingPrice=0,zeroStock=0;
        DefaultTableModel table=model("SKU","Tên sản phẩm","Nguồn dữ liệu","Tồn đầu","Giá bán","Trạng thái rà soát");
        for(Object[] row:data.rows){
            boolean reference=Boolean.TRUE.equals(row[3]);
            long starting=row[4] instanceof Number n?n.longValue():0L;
            long salePrice=row[5] instanceof Number n?n.longValue():0L;
            if(reference)demo++;else official++;
            if(salePrice<=0)missingPrice++;
            if(starting<=0&&!reference)zeroStock++;
            table.addRow(new Object[]{String.valueOf(row[0]),String.valueOf(row[1]),reference?"DEMO":"VẬN HÀNH",
                reference?"Chưa kiểm kê":starting,reference?"Chưa xác minh":salePrice,
                ReadinessGate.classify(reference,starting,salePrice)});
        }
        head.add(kpi("SKU VẬN HÀNH",Long.toString(official),"Chỉ trạng thái IsDemo=0",new Color(17,151,105)));
        head.add(kpi("SKU THAM KHẢO",Long.toString(demo),"Không ghi là hàng thật",new Color(145,99,202)));
        head.add(kpi("CHƯA CÓ GIÁ",Long.toString(missingPrice),"Bao gồm mẫu DEMO",new Color(203,130,39)));
        head.add(kpi("VẬN HÀNH TỒN = 0",Long.toString(zeroStock),"Cần kiểm kê thực tế",new Color(190,55,55)));
        JPanel main=new JPanel(new BorderLayout(0,13));main.setOpaque(false);
        main.add(head,BorderLayout.NORTH);
        JTabbedPane tabs=new PremiumUI.Tabs();
        tabs.addTab("SKU trong SQL",card(new JScrollPane(grid(table))));
        try{
            List<CatalogReference.Entry> pending=CatalogReference.load();
            DefaultTableModel sourceModel=model("SKU ứng viên","Model","Danh mục","Hãng","Nguồn hãng","Tình trạng");
            for(CatalogReference.Entry entry:pending)sourceModel.addRow(new Object[]{entry.sku(),entry.model(),entry.category(),entry.brand(),entry.source(),"Chưa có số liệu kho"});
            JTable sourceTable=grid(sourceModel);
            JPanel ref=new JPanel(new BorderLayout(0,8));ref.setOpaque(false);
            ref.add(new JLabel("128 mã model tham khảo: cần xác minh giá nhập, giá bán và số lượng trước khi vận hành."),BorderLayout.NORTH);
            ref.add(card(new JScrollPane(sourceTable)),BorderLayout.CENTER);
            JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);
            actions.add(quickAction("Xem nguồn model",()->{
                int selected=sourceTable.getSelectedRow();if(selected<0){warn("Chọn sản phẩm cần xem nguồn.");return;}
                try{openHttps(String.valueOf(sourceTable.getValueAt(selected,4)));}catch(Exception ex){error(ex);}
            }));ref.add(actions,BorderLayout.SOUTH);
            tabs.addTab("Danh mục tham khảo",ref);
        }catch(Exception ex){tabs.addTab("Danh mục tham khảo",new JLabel("Không đọc được danh mục: "+ex.getMessage()));}
        main.add(tabs,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));actions.setOpaque(false);
        actions.add(btn("Quản lý sản phẩm",()->showPage("products")));
        actions.add(btn("Xuất bảng đối soát",()->exportXlsx(table)));
        actions.add(quickAction("Kiểm tra đối chiếu kho",()->showPage("ledger")));
        main.add(actions,BorderLayout.SOUTH);
        p.add(main,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private void stock(PageData data){
        DefaultTableModel m=model("Mã SP","Sản phẩm","Tổng nguồn hàng","Đã bán","Còn lại","Trạng thái","Nguồn dữ liệu");
        for(Object[] r:data.rows)m.addRow(r);
        JPanel p=page("Tồn kho",data.synthetic?
            "SỐ LIỆU DEMO 2026 • nguồn hàng và xuất kho chỉ mô phỏng, không phản ánh kho thật":"Dữ liệu vận hành • không tính nhập/xuất DEMO vào tồn thực");
        JPanel content=new JPanel(new BorderLayout(0,13));content.setOpaque(false);
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,10,6));tools.setOpaque(false);
        JComboBox<String> mode=new JComboBox<>(new String[]{"Tồn vận hành", "Trình diễn 2026"});
        mode.setSelectedIndex(data.synthetic?1:0);
        tools.add(new JLabel("Nguồn tồn kho"));tools.add(mode);
        tools.add(btn("Áp dụng",()->{stockSynthetic=mode.getSelectedIndex()==1;showPage("stock");}));
        tools.add(btn("Xuất Excel",()->exportXlsx(m)));
        if(data.synthetic){
            JLabel caption=new JLabel(m.getRowCount()+" SKU • Trình diễn 2026");
            caption.setForeground(new Color(186,91,19));tools.add(caption);
        }
        content.add(tools,BorderLayout.NORTH);
        JPanel tablePane=card(new JScrollPane(grid(m)));
        content.add(tablePane,BorderLayout.CENTER);
        p.add(content,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private void orders(PageData data){
        DefaultTableModel m=model("Mã đơn","Ngày","Khách hàng","Trạng thái","Số dòng","Thành tiền","Nguồn dữ liệu");
        for(Object[] r:data.rows){m.addRow(r);}
        tablePage("Đơn hàng","Quản lý đơn bán • Nguồn giao dịch được phân loại riêng",m,()->orderForm(),()->showOrder(selected(m,"Mã đơn")),null,null);
    }
    private void showOrder(String id){
        if(id==null)return;
        try{
            List<Object[]> head=Db.query("SELECT o.MaDon,o.Ngay,c.HoTen,o.TrangThai,o.IsSynthetic FROM dbo.DemoOrders o JOIN dbo.DemoCustomers c ON c.MaKH=o.MaKH WHERE o.MaDon=?",id);
            if(head.isEmpty()) {warn("Không tìm thấy đơn hàng: "+id);return;}
            if(Boolean.TRUE.equals(head.get(0)[4])){
                List<Object[]> details=Db.query("SELECT p.MaSP,p.TenSanPham,d.SoLuong,d.DonGia FROM dbo.DemoOrderDetails d JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE d.MaDon=? ORDER BY p.MaSP",id);
                StringBuilder demo=new StringBuilder("TRÌNH DIỄN 2026 — CHỈ XEM, KHÔNG PHẢI ĐƠN HÀNG THẬT\n\nMã: ").append(id).append("\nKhách hàng: ").append(head.get(0)[2]).append("\n\n");
                for(Object[] line:details)demo.append(line[0]).append(" • ").append(line[1]).append(" • SL: ").append(line[2]).append(" • Giá mẫu: ").append(line[3]).append("\n");
                JTextArea preview=new JTextArea(demo.toString());preview.setEditable(false);preview.setFont(new Font("Segoe UI",Font.PLAIN,13));
                JOptionPane.showMessageDialog(this,new JScrollPane(preview),"Đơn hàng DEMO / chỉ xem",JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<Object[]> rows=Db.query("SELECT d.MaSP,p.TenSanPham,d.SoLuong,d.DonGia FROM dbo.DemoOrderDetails d JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP WHERE d.MaDon=? ORDER BY d.MaSP",id);
            if(rows.isEmpty()){warn("Hóa đơn không có dòng hàng.");return;}
            Path output=InvoiceHtml.write(head.get(0),rows,Path.of("exports","invoices"));
            String text="Đã xuất hóa đơn HTML (in PDF từ trình duyệt):\n"+output+"\n\nKhông tự thêm mã số thuế hoặc thông tin doanh nghiệp chưa khai báo.";
            Object[] options={"Mở hóa đơn", "Đóng"};
            int answer=JOptionPane.showOptionDialog(this,text,"Hóa đơn bán hàng",JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,null,options,options[0]);
            if(answer==0){if(Desktop.isDesktopSupported())Desktop.getDesktop().browse(output.toUri());else warn("Tệp ở: "+output);}
        }catch(Exception ex){error(ex);}
    }
    private void orderForm(){try{
        List<Object[]> users=Db.query("SELECT MaKH,HoTen FROM DemoCustomers WHERE IsSynthetic=0 ORDER BY MaKH"),items=Db.query("SELECT MaSP,TenSanPham,GiaBan FROM DemoProducts WHERE DangKinhDoanh=1 AND IsDemo=0 ORDER BY MaSP");
        if(users.isEmpty()||items.isEmpty()){warn("Cần khách hàng và sản phẩm.");return;}
        JComboBox<String> customer=new JComboBox<>(),product=new JComboBox<>();for(Object[] u:users)customer.addItem(u[0]+" — "+u[1]);for(Object[] i:items)product.addItem(i[0]+" — "+i[1]);
        JTextField qty=new JTextField("1",7);Map<String,Integer> cart=new TreeMap<>();DefaultTableModel m=model("Mã SP","Sản phẩm","SL","Đơn giá");JTable list=grid(m);
        JLabel total=new JLabel("TẠM TÍNH: 0 đ");total.setForeground(BLUE);total.setFont(new Font("Segoe UI",Font.BOLD,16));
        Runnable refresh=()->{m.setRowCount(0);BigDecimal amount=BigDecimal.ZERO;
            for(Object[] i:items){Integer q=cart.get(i[0].toString());if(q!=null){
                m.addRow(new Object[]{i[0],i[1],q,i[2]});
                amount=amount.add(new BigDecimal(String.valueOf(i[2])).multiply(BigDecimal.valueOf(q)));
            }}
            total.setText("TẠM TÍNH: "+money.format(amount)+" đ  •  "+cart.size()+" SKU");
        };
        JPanel top=new JPanel(new GridLayout(3,2,8,8));top.add(new JLabel("Khách hàng"));top.add(customer);top.add(new JLabel("Sản phẩm"));top.add(product);top.add(new JLabel("Số lượng"));top.add(qty);
        JPanel buttons=new JPanel();buttons.add(btn("Thêm vào giỏ",()->{try{int q=DomainRules.quantity(qty.getText());if(q==0)throw new IllegalArgumentException("Số lượng > 0");cart.merge(items.get(product.getSelectedIndex())[0].toString(),q,Math::addExact);refresh.run();}catch(Exception e){error(e);}}));buttons.add(btn("Xóa dòng",()->{if(list.getSelectedRow()>=0){cart.remove(m.getValueAt(list.convertRowIndexToModel(list.getSelectedRow()),0).toString());refresh.run();}}));
        JPanel form=new JPanel(new BorderLayout(10,10));form.add(top,BorderLayout.NORTH);
        JScrollPane sc=new JScrollPane(list);sc.setPreferredSize(new Dimension(620,250));form.add(sc,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout(10,5));bottom.add(buttons,BorderLayout.WEST);bottom.add(total,BorderLayout.EAST);
        form.add(bottom,BorderLayout.SOUTH);
        if(JOptionPane.showConfirmDialog(this,form,"Xác nhận tạo đơn bán hàng",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        String cust=users.get(customer.getSelectedIndex())[0].toString();Map<String,Integer> lines=SalesService.normalize(cart);
        runWrite("orders",()->"Đã tạo đơn "+SalesService.sell(cust,lines));
    }catch(Exception ex){error(ex);}}
    private void receipts(PageData data){
        DefaultTableModel m=model("Mã phiếu","Mã SP","Ngày","SL","Giá nhập","Ghi chú");
        for(Object[] r:data.rows)m.addRow(r);
        JPanel p=page("Phiếu nhập kho",data.synthetic?
            "Lịch sử nhập kho • Kỳ trình diễn 2026":"Lịch sử nhập kho vận hành từ SQL Server");
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));tools.setOpaque(false);
        JComboBox<String> mode=new JComboBox<>(new String[]{"Vận hành chính thức","Trình diễn 2026"});
        mode.setSelectedIndex(data.synthetic?1:0);
        tools.add(new JLabel("Nguồn phiếu"));tools.add(mode);
        tools.add(btn("Áp dụng",()->{stockSynthetic=mode.getSelectedIndex()==1;showPage("receipts");}));
        if(!data.synthetic){tools.add(btn("Thêm phiếu nhập",this::receiptForm));tools.add(btn("Nhập Excel / CSV",()->importEntityWorkbook(EntityBatchImport.Kind.RECEIPTS)));tools.add(btn("Tải mẫu Excel",()->saveEntityTemplate(EntityBatchImport.Kind.RECEIPTS)));}
        else{JLabel flag=new JLabel("Chỉ xem");
            flag.setForeground(new Color(189,92,18));tools.add(flag);}
        tools.add(btn("Xuất Excel",()->exportXlsx(m)));
        JPanel content=new JPanel(new BorderLayout(0,12));content.setOpaque(false);
        content.add(tools,BorderLayout.NORTH);
        content.add(card(new JScrollPane(grid(m))),BorderLayout.CENTER);
        p.add(content,BorderLayout.CENTER);body.add(p,BorderLayout.CENTER);
    }
    private void receiptForm(){try{List<Object[]> items=Db.query("SELECT MaSP,TenSanPham FROM DemoProducts WHERE IsDemo=0 ORDER BY MaSP");if(items.isEmpty()){warn("Chưa có sản phẩm.");return;}JComboBox<String> product=new JComboBox<>();for(Object[] i:items)product.addItem(i[0]+" — "+i[1]);JTextField qty=new JTextField("1"),cost=new JTextField("0"),note=new JTextField();JPanel f=new JPanel(new GridLayout(4,2,8,8));for(Component c:new Component[]{new JLabel("Sản phẩm"),product,new JLabel("Số lượng"),qty,new JLabel("Giá nhập"),cost,new JLabel("Ghi chú"),note})f.add(c);if(JOptionPane.showConfirmDialog(this,f,"Nhập kho",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;String sku=items.get(product.getSelectedIndex())[0].toString(),n=note.getText();if(n.length()>500)throw new IllegalArgumentException("Ghi chú quá dài");int q=DomainRules.quantity(qty.getText());long price=DomainRules.nonNegativeLong(cost.getText(),"Giá nhập");runWrite("receipts",()->"Đã ghi phiếu "+SalesService.receive(sku,q,price,n));}catch(Exception ex){error(ex);}}
    private void runWrite(String page,java.util.concurrent.Callable<String> operation){JDialog dlg=new JDialog(this,"Đang lưu SQL Server",true);JProgressBar bar=new JProgressBar();bar.setIndeterminate(true);dlg.add(bar);dlg.setSize(300,90);dlg.setLocationRelativeTo(this);dlg.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);new SwingWorker<String,Void>(){protected String doInBackground()throws Exception{return operation.call();}protected void done(){dlg.dispose();try{info(get());showPage(page);}catch(Exception e){error(e);}}}.execute();dlg.setVisible(true);}
    private void exportDashboard(PageData data){
        List<Object[]> monthly=new ArrayList<>();Map<Integer,Object[]> map=new HashMap<>();
        for(Object[] r:data.monthDetail)map.put(((Number)r[0]).intValue(),r);
        for(int month=1;month<=12;month++){
            Object[] r=map.get(month);long orders=r==null?0:((Number)r[1]).longValue();
            long qty=r==null?0:((Number)r[2]).longValue();
            BigDecimal rev=r==null?BigDecimal.ZERO:PeriodReports.asDecimal(r[3]);
            BigDecimal cost=r==null?BigDecimal.ZERO:PeriodReports.asDecimal(r[4]);
            BigDecimal profit=rev.subtract(cost);
            monthly.add(new Object[]{month,rev,cost,profit,orders,qty,
                rev.signum()==0?"—":profit.multiply(BigDecimal.valueOf(100)).divide(rev,2,RoundingMode.HALF_UP),
                orders==0?"—":rev.divide(BigDecimal.valueOf(orders),0,RoundingMode.HALF_UP)});
        }
        String source=data.synthetic?"MÔ PHỎNG 2026 — IsSynthetic=1, mã M26":"IsSynthetic=0 (CHƯA XÁC MINH NGUỒN)";
        List<Object[]> summary=List.of(
            new Object[]{"Năm",data.year},new Object[]{"Nguồn",source},
            new Object[]{"Doanh thu",data.revenue},new Object[]{"Giá vốn giao dịch",data.cost},
            new Object[]{"Lợi nhuận gộp",data.revenue-data.cost},new Object[]{"Đơn hoàn thành",data.orderCount},
            new Object[]{"Đã bán",data.itemsSold},new Object[]{"Tồn kho theo nguồn (cuối 2026 nếu trình diễn)",data.stockCount},
            new Object[]{"Mã sắp/hết",data.lowStockCount},new Object[]{"Nguồn tính toán","SQL Server — các bảng đơn hàng, chi tiết và sản phẩm"},
            new Object[]{"Giới hạn","Lãi gộp chưa trừ chi phí vận hành, thuế, phí giao hàng"});
        List<XlsxExport.Sheet> book=new ArrayList<>(List.of(
            new XlsxExport.Sheet("Theo tháng",new String[]{"Tháng","Doanh thu","Giá vốn","Lãi gộp","Đơn","SL","Biên gộp %","TB trên đơn"},monthly),
            new XlsxExport.Sheet("Top sản phẩm",new String[]{"SKU","Sản phẩm","SL bán","Doanh thu","Lãi gộp"},data.top),
            new XlsxExport.Sheet("Theo danh mục",new String[]{"Danh mục","Đơn có danh mục (không cộng gộp)","SL","Doanh thu","Lãi gộp"},data.categoriesSales),
            new XlsxExport.Sheet("Tổng quan",new String[]{"Chỉ số","Giá trị"},summary)));
        book.add(new XlsxExport.Sheet("Theo thương hiệu",new String[]{"Thương hiệu","Doanh thu"},data.brandSales));
        book.add(new XlsxExport.Sheet("Cơ cấu danh mục",new String[]{"Danh mục","Tổng SKU"},data.categoriesInventory));
        book.add(new XlsxExport.Sheet("Tình trạng tồn",new String[]{"Trạng thái","Tổng SKU"},data.stockStatus));
        if(!data.stockRank.isEmpty())book.add(new XlsxExport.Sheet("Top tồn kho",new String[]{"SKU","Tồn kho"},data.stockRank));
        if(!data.demoMonthlyStock.isEmpty())book.add(new XlsxExport.Sheet("Nhập xuất tồn",new String[]{"Tháng","Nhập kho","Xuất kho","Tồn cuối tháng"},data.demoMonthlyStock));
        List<Object[]> quarters=new ArrayList<>();for(int q=0;q<4;q++){BigDecimal rev=BigDecimal.ZERO;for(int m=q*3;m<q*3+3;m++)rev=rev.add(PeriodReports.asDecimal(monthly.get(m)[1]));quarters.add(new Object[]{"Q"+(q+1),rev});}
        book.add(new XlsxExport.Sheet("Theo quý",new String[]{"Quý","Doanh thu"},quarters));saveXlsx(book,true);
    }
    private void exportXlsx(DefaultTableModel m){int start=0;String[] h=new String[m.getColumnCount()-start];for(int c=start;c<m.getColumnCount();c++)h[c-start]=m.getColumnName(c);List<Object[]> rows=new ArrayList<>();for(int i=0;i<m.getRowCount();i++){Object[] row=new Object[h.length];for(int c=start;c<m.getColumnCount();c++)row[c-start]=m.getValueAt(i,c);rows.add(row);}saveXlsx(List.of(new XlsxExport.Sheet("Dữ liệu",h,rows),new XlsxExport.Sheet("Nguồn dữ liệu",new String[]{"Thông tin","Giá trị"},List.<Object[]>of(new Object[]{"Nguồn","Bảng đang xem; có thể gồm dữ liệu mô phỏng. Kiểm tra nguồn trên ứng dụng."}))),true);}
    private void saveXlsx(List<XlsxExport.Sheet> sheets,boolean chart){JFileChooser f=new JFileChooser();f.setSelectedFile(new File("techstore-report.xlsx"));if(f.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;Path path=f.getSelectedFile().toPath();if(!path.toString().toLowerCase(Locale.ROOT).endsWith(".xlsx"))path=Path.of(path+".xlsx");if(Files.exists(path)&&!confirm("Ghi đè file?"))return;final Path output=path;JDialog busy=new JDialog(this,"Đang xuất Excel",true);JProgressBar progress=new JProgressBar();progress.setIndeterminate(true);busy.add(progress);busy.setSize(340,90);busy.setLocationRelativeTo(this);busy.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{XlsxExport.write(output,sheets,chart);return null;}protected void done(){busy.dispose();try{get();info("Đã xuất Excel: "+output);}catch(Exception e){error(e);}}}.execute();busy.setVisible(true);}
    private void export(DefaultTableModel m){JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new File("techstore-export.csv"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        if(chooser.getSelectedFile().exists()&&!confirm("File đã tồn tại. Bạn có muốn ghi đè?"))return;
        try(BufferedWriter w=Files.newBufferedWriter(chooser.getSelectedFile().toPath(),StandardCharsets.UTF_8)){w.write('\ufeff');for(int j=0;j<m.getColumnCount();j++){if(j>0)w.write(',');w.write(csv(m.getColumnName(j)));}w.newLine();for(int i=0;i<m.getRowCount();i++){for(int j=0;j<m.getColumnCount();j++){if(j>0)w.write(',');w.write(csv(Objects.toString(m.getValueAt(i,j),"")));}w.newLine();}info("Đã xuất CSV.");}catch(Exception ex){error(ex);}}
    private String csv(String s){return CsvUtil.cell(s);}
    private boolean confirm(String s){return JOptionPane.showConfirmDialog(this,s,"Xác nhận",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION;}
    private void warn(String s){JOptionPane.showMessageDialog(this,s,"Thông báo",JOptionPane.WARNING_MESSAGE);}
    private void info(String s){JOptionPane.showMessageDialog(this,s,"Thành công",JOptionPane.INFORMATION_MESSAGE);}
    private void error(Exception e){Throwable cause=e instanceof java.util.concurrent.ExecutionException&&e.getCause()!=null?e.getCause():e;JOptionPane.showMessageDialog(this,Objects.toString(cause.getMessage(),cause.getClass().getSimpleName()),"Lỗi",JOptionPane.ERROR_MESSAGE);}
}

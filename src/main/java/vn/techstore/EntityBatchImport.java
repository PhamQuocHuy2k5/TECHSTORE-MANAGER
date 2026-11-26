package vn.techstore;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Strict master-data importer. Reads XLSX/CSV, validates ALL rows first, writes in one transaction. */
public final class EntityBatchImport {
    private EntityBatchImport(){}
    public enum Kind {
        CATEGORIES("Danh mục", "MAU_DANH_MUC.xlsx", new String[]{"TenDanhMuc"}),
        BRANDS("Thương hiệu", "MAU_THUONG_HIEU.xlsx", new String[]{"TenThuongHieu"}),
        SUPPLIERS("Nhà cung cấp", "MAU_NHA_CUNG_CAP.xlsx",new String[]{"MaNCC","TenNCC","DienThoai","Email","DiaChi"}),
        CUSTOMERS("Khách hàng", "MAU_KHACH_HANG.xlsx",new String[]{"MaKH","HoTen","Email"}),
        RECEIPTS("Phiếu nhập kho vận hành", "MAU_PHIEU_NHAP.xlsx",new String[]{"MaPhieu","MaSP","SoLuong","GiaNhap","GhiChu"}),
        DEMO_ORDERS("Đơn bán mô phỏng (KHÔNG phải doanh thu thật)","MAU_DON_HANG_DEMO.xlsx",new String[]{"MaDon","MaKH","Ngay","MaSP","SoLuong","DonGia","GiaVon"});
        public final String label,fileName;
        public final String[] columns;
        Kind(String label,String fileName,String[] columns){this.label=label;this.fileName=fileName;this.columns=columns;}
    }
    public record Preview(Kind kind,List<List<String>> rows,String report){}
    public record Result(int inserted,int skipped){}
    static int positive(String v,String name){
        try {int x=Integer.parseInt(v);if(x<1 || x>100000)throw new NumberFormatException();return x;}
        catch(NumberFormatException e){throw new IllegalArgumentException(name+" phải là số nguyên từ 1 đến 100000.");}
    }
    static long money(String v,String name){
        try {long x=Long.parseLong(v);if(x<0 || x>999_999_999_999_999_999L)throw new NumberFormatException();return x;}
        catch(NumberFormatException e){throw new IllegalArgumentException(name+" phải là số nguyên không âm, tối đa 18 chữ số.");}
    }
    static void code(String v,String name){if(!v.matches("[A-Za-z0-9_-]{1,20}"))throw new IllegalArgumentException(name+" chỉ cho phép 1–20 ký tự A–Z, 0–9, gạch dưới hoặc gạch nối.");}
    static void required(String v,int limit,String name){if(v.isBlank()||v.length()>limit)throw new IllegalArgumentException(name+" bắt buộc (tối đa "+limit+" ký tự).");}
    static void email(String v){if(!v.isBlank() && (v.length()>120||!v.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")))throw new IllegalArgumentException("Email không hợp lệ.");}
    static void validate(Kind kind,List<String> v){
        switch(kind){
            case CATEGORIES,BRANDS -> required(v.get(0),80,"Tên nhóm");
            case SUPPLIERS -> {code(v.get(0),"MaNCC");required(v.get(1),120,"Tên nhà cung cấp");if(v.get(2).length()>30||v.get(4).length()>300)throw new IllegalArgumentException("Điện thoại hoặc địa chỉ quá dài.");email(v.get(3));}
            case CUSTOMERS -> {code(v.get(0),"MaKH");required(v.get(1),120,"Họ tên");email(v.get(2));}
            case RECEIPTS -> {code(v.get(0),"MaPhieu");code(v.get(1),"MaSP");positive(v.get(2),"SoLuong");money(v.get(3),"GiaNhap");if(v.get(4).length()>500)throw new IllegalArgumentException("Ghi chú tối đa 500 ký tự.");}
            case DEMO_ORDERS -> {
                code(v.get(0),"MaDon");code(v.get(1),"MaKH");
                if(!v.get(0).startsWith("M26"))throw new IllegalArgumentException("Mã đơn trình diễn phải bắt đầu M26.");
                LocalDate date;try{date=LocalDate.parse(v.get(2));}catch(Exception ex){throw new IllegalArgumentException("Ngày phải theo YYYY-MM-DD.");}
                if(date.getYear()!=2026)throw new IllegalArgumentException("Mẫu này chỉ cho năm 2026; nhập đơn THẬT bằng chức năng Tạo đơn.");
                code(v.get(3),"MaSP");positive(v.get(4),"SoLuong");money(v.get(5),"DonGia");money(v.get(6),"GiaVon");
            }
        }
    }
    public static Preview prepare(Kind kind,Path input)throws Exception {
        List<List<String>> raw=ProductBatchImport.readSpreadsheet(input);
        if(raw.isEmpty())throw new IOException("Tập tin trống.");
        List<String> heads=raw.get(0);if(heads.size()!=kind.columns.length)throw new IOException("File mẫu "+kind.fileName+" cần "+kind.columns.length+" cột, thấy "+heads.size()+". Hãy tải mẫu đúng hạng mục.");
        for(int i=0;i<heads.size();i++)if(!kind.columns[i].equalsIgnoreCase(heads.get(i).strip()))
            throw new IOException("Sai cột "+(i+1)+": cần '"+kind.columns[i]+"', nhưng thấy '"+heads.get(i)+"'. Hãy tải đúng mẫu.");
        List<List<String>> values=new ArrayList<>();Set<String> unique=new HashSet<>();Map<String,String> orderHeaders=new HashMap<>();
        for(int i=1;i<raw.size();i++){
            List<String> source=raw.get(i);if(source.stream().allMatch(String::isBlank))continue;
            if(values.size()>=2900)throw new IOException("Vượt 2900 dòng trong một lượt; tách file nhỏ hơn.");
            List<String> row=new ArrayList<>();for(int k=0;k<kind.columns.length;k++)row.add(k<source.size()?source.get(k).strip():"");
            if(kind==Kind.DEMO_ORDERS && row.get(2).matches("[0-9]{4,5}")){
                long serial=Long.parseLong(row.get(2));
                row.set(2,LocalDate.of(1899,12,30).plusDays(serial).toString());
            }
            try{
                validate(kind,row);
                String key=kind==Kind.DEMO_ORDERS?(row.get(0)+"|"+row.get(3)).toUpperCase(Locale.ROOT):row.get(0).toUpperCase(Locale.ROOT);
                if(!unique.add(key))throw new IllegalArgumentException("Trùng mã / dòng sản phẩm trong chính tập tin: "+key);
                if(kind==Kind.DEMO_ORDERS){String header=row.get(1)+"/"+row.get(2);
                    if(orderHeaders.putIfAbsent(row.get(0),header)!=null && !orderHeaders.get(row.get(0)).equals(header))
                        throw new IllegalArgumentException("MaDon "+row.get(0)+" có khách/ngày không thống nhất.");}
            }catch(Exception ex){throw new IOException("Dòng "+(i+1)+": "+ex.getMessage(),ex);}
            values.add(List.copyOf(row));
        }
        if(values.isEmpty())throw new IOException("Không có dòng dữ liệu hợp lệ. Điền dữ liệu từ dòng 2 của file mẫu.");
        StringBuilder report=new StringBuilder("XEM TRƯỚC — CHƯA GHI SQL SERVER\n\nLoại: "+kind.label+"\nFile: "+input.getFileName()+"\nTổng dòng: "+values.size()+"\n\n");
        for(List<String> row:values.stream().limit(18).toList())report.append(" • ").append(String.join(" | ",row)).append('\n');
        if(values.size()>18)report.append(" ... +").append(values.size()-18).append(" dòng\n");
        report.append("\nQuy tắc: ghi transaction, rollback toàn bộ nếu lỗi; mã tồn tại được bỏ qua.\n")
          .append(kind==Kind.DEMO_ORDERS?"LƯU Ý: Tất cả đơn nhập qua mẫu này có IsSynthetic=1 (DEMO).":
                  kind==Kind.RECEIPTS?"LƯU Ý: Phiếu nhập sẽ tăng tồn kho THẬT, ngày tạo = ngày hiện tại.":"Dữ liệu này sẽ được thêm vào SQL Server.");
        return new Preview(kind,List.copyOf(values),report.toString());
    }
    private static int write(PreparedStatement stmt,Object... args)throws SQLException{Db.bind(stmt,args);return stmt.executeUpdate();}
    private static boolean exists(Connection c,String sql,String id)throws SQLException{
        try(PreparedStatement stmt=c.prepareStatement(sql)){stmt.setString(1,id);try(ResultSet rs=stmt.executeQuery()){return rs.next();}}
    }
    /** All-or-nothing import; no UPDATE, DROP or modification of existing records. */
    public static Result apply(Preview preview)throws Exception {
        int inserted=0,skipped=0;Kind kind=preview.kind();
        try(Connection c=Db.open()){
            if(preview.rows().stream().anyMatch(r->r.get(0).startsWith("QA26")||r.get(0).startsWith("M26T")))TestDataGuard.check(c);
            if(kind==Kind.DEMO_ORDERS)Demo2026Seeder.acquireDemoLock(c);
            c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);c.setAutoCommit(false);
            try {
                if(kind==Kind.DEMO_ORDERS){
                    // Keep duplicate MaDon rows as line items; SQL checks synthetic references.
                    LinkedHashMap<String,List<List<String>>> groups=new LinkedHashMap<>();
                    for(List<String> row:preview.rows())groups.computeIfAbsent(row.get(0),k->new ArrayList<>()).add(row);
                    for(var group:groups.entrySet()){
                        String id=group.getKey();List<String> header=group.getValue().get(0);
                        if(!id.startsWith("M26"))throw new SQLException("Đơn trình diễn 2026 phải dùng mã bắt đầu M26 để khớp sổ kho.");
                        if(exists(c,"SELECT 1 FROM dbo.DemoOrders WITH(UPDLOCK,HOLDLOCK) WHERE MaDon=?",id)){skipped++;continue;}
                        if(!exists(c,"SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=? AND IsSynthetic=1",header.get(1)))throw new SQLException("Khách DEMO không tồn tại: "+header.get(1));
                        for(List<String> row:group.getValue()){
                            if(!exists(c,"SELECT 1 FROM dbo.DemoProducts WHERE MaSP=? AND IsDemo=1",row.get(3)))throw new SQLException("SKU DEMO không tồn tại: "+row.get(3));
                        }
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai,IsSynthetic) VALUES(?,?,?,N'HOAN_THANH',1)")){
                            write(p,id,header.get(1),java.sql.Date.valueOf(header.get(2)));
                        }
                        try(PreparedStatement p=c.prepareStatement("INSERT INTO dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES(?,?,?,?,?)")){
                            for(List<String> row:group.getValue()){write(p,id,row.get(3),positive(row.get(4),"SL"),money(row.get(5),"Giá"),money(row.get(6),"Vốn"));}
                        }
                        inserted++;
                    }
                } else {
                    String sql=switch(kind){
                        case CATEGORIES -> "IF NOT EXISTS(SELECT 1 FROM dbo.DemoCategories WITH(UPDLOCK,HOLDLOCK) WHERE Name=?) INSERT INTO dbo.DemoCategories(Name) VALUES(?)";
                        case BRANDS -> "IF NOT EXISTS(SELECT 1 FROM dbo.DemoBrands WITH(UPDLOCK,HOLDLOCK) WHERE Name=?) INSERT INTO dbo.DemoBrands(Name) VALUES(?)";
                        case SUPPLIERS -> "IF NOT EXISTS(SELECT 1 FROM dbo.DemoSuppliers WITH(UPDLOCK,HOLDLOCK) WHERE MaNCC=?) INSERT INTO dbo.DemoSuppliers(MaNCC,TenNCC,DienThoai,Email,DiaChi) VALUES(?,?,?,?,?)";
                        case CUSTOMERS -> "IF NOT EXISTS(SELECT 1 FROM dbo.DemoCustomers WITH(UPDLOCK,HOLDLOCK) WHERE MaKH=?) INSERT INTO dbo.DemoCustomers(MaKH,HoTen,Email,IsSynthetic) VALUES(?,?,?,0)";
                        case RECEIPTS -> null;
                        default -> throw new IllegalArgumentException("Unknown kind");
                    };
                    if(kind==Kind.RECEIPTS){
                        for(List<String> r:preview.rows()){
                            String receiptId=r.get(0),sku=r.get(1);
                            if(exists(c,"SELECT 1 FROM dbo.DemoStockReceipts WITH(UPDLOCK,HOLDLOCK) WHERE MaPhieu=?",receiptId)){skipped++;continue;}
                            int qty=positive(r.get(2),"SoLuong");long cost=money(r.get(3),"GiaNhap");
                            try(PreparedStatement p=c.prepareStatement("UPDATE dbo.DemoProducts SET TonDau=TonDau+? WHERE MaSP=? AND IsDemo=0 AND TonDau<=2147483647-?")){
                                if(write(p,qty,sku,qty)!=1)throw new SQLException("Mã sản phẩm vận hành không tồn tại hoặc số lượng vượt giới hạn: "+sku);
                            }
                            try(PreparedStatement p=c.prepareStatement("INSERT INTO dbo.DemoStockReceipts(MaPhieu,MaSP,SoLuong,GiaNhap,GhiChu) VALUES(?,?,?,?,?)")){
                                write(p,receiptId,sku,qty,cost,r.get(4));inserted++;
                            }
                        }
                    } else try(PreparedStatement p=c.prepareStatement(sql)){
                        for(List<String> r:preview.rows()){
                            int n=switch(kind){
                                case CATEGORIES,BRANDS -> write(p,r.get(0),r.get(0));
                                case SUPPLIERS -> write(p,r.get(0),r.get(0),r.get(1),r.get(2),r.get(3),r.get(4));
                                case CUSTOMERS -> write(p,r.get(0),r.get(0),r.get(1),r.get(2));
                                default -> 0;
                            };
                            if(n>0)inserted++;else skipped++;
                        }
                    }
                }
                if(kind==Kind.DEMO_ORDERS)TestDataGuard.verifySimulationStock(c);
                c.commit();return new Result(inserted,skipped);
            }catch(Exception ex){c.rollback();throw ex;}
        }
    }
}

package vn.techstore;

import org.w3c.dom.*;
import org.xml.sax.InputSource;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.zip.*;

/**
 * Import Excel/CSV and photos for the V3.1 Desktop UI. No Office or additional dependencies.
 * SQL changes are committed as one transaction; images are copied after commit with separate results.
 * NEVER changes historical stock on an existing SKU, never overwrites a photo.
 */
public final class ProductBatchImport {
    private ProductBatchImport(){}
    public static final String[] HEADERS={"MaSP","TenSanPham","DanhMuc","ThuongHieu","MaNCC","GiaNhap","GiaBan", "TonDau","BaoHanhThang","MoTa","TrangNguon","HinhAnhURL","DangKinhDoanh","LoaiDuLieu","AnhChinh","AnhPhu"};
    public record Item(int excelRow,String sku,String name,String category,String brand,String supplier,
                       long purchase,long price,int initialStock,int warranty,String description,
                       String sourceUrl,String imageUrl,boolean active,boolean isDemo,List<String> photoNames){}
    public record Report(int added,int updated,int skipped,int copiedPhotos,int existingPhotos,int failedPhotos,List<String> messages){}
    public static final class Prepared implements AutoCloseable {
        public final List<Item> items;
        public final Path imageFolder;
        public final Path input;
        private final Path cleanup;
        private Prepared(List<Item> rows,Path photos,Path input,Path cleanup){this.items=List.copyOf(rows);this.imageFolder=photos;this.input=input;this.cleanup=cleanup;}
        @Override public void close(){if(cleanup!=null){try{deleteTree(cleanup);}catch(IOException ignored){}}}
    }
    private static void deleteTree(Path dir)throws IOException {
        if(!Files.exists(dir))return;
        try(var paths=Files.walk(dir)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}
    }
    private static final long MAX_ZIP_TOTAL=120_000_000L;
    private static final int MAX_PRODUCTS=3000;
    private static final long MAX_WORKBOOK_BYTES=16_000_000L;

    /** For .zip: one workbook (SAN_PHAM.xlsx or .csv) + images/*.jpg. For .xlsx/.csv: sibling images/. */
    public static Prepared prepare(Path input) throws Exception {
        if(input==null || !Files.isRegularFile(input,LinkOption.NOFOLLOW_LINKS))throw new IOException("Không tìm thấy file nhập hợp lệ.");
        String name=input.getFileName().toString().toLowerCase(Locale.ROOT);
        Path workbook=input,folder=input.getParent().resolve("images"),temp=null;
        try {
            if(name.endsWith(".zip")){
                temp=Files.createTempDirectory("techstore-import-");
                folder=temp.resolve("images");Files.createDirectories(folder);
                List<Path> books=new ArrayList<>();long total=0;int count=0;
                try(ZipInputStream zis=new ZipInputStream(Files.newInputStream(input))){
                    ZipEntry entry;
                    while((entry=zis.getNextEntry())!=null){
                        if(entry.isDirectory())continue;
                        if(++count>520)throw new IOException("ZIP có quá nhiều file (tối đa 520).");
                        String normalized=entry.getName().replace('\\','/');
                        if(normalized.startsWith("/") || normalized.matches("^[A-Za-z]:.*") || Arrays.stream(normalized.split("/")).anyMatch(s->s.equals("..")))
                            throw new IOException("ZIP có đường dẫn không an toàn: "+normalized);
                        String base=normalized.substring(normalized.lastIndexOf('/')+1);
                        String low=base.toLowerCase(Locale.ROOT);
                        boolean isBook=low.endsWith(".xlsx")||low.endsWith(".csv");
                        boolean isPhoto=low.endsWith(".jpg")||low.endsWith(".jpeg")||low.endsWith(".png");
                        if(!isBook && !isPhoto)continue;
                        // Only photos under images/ to prevent accidentally importing unrelated assets.
                        if(isPhoto && !("/"+normalized.toLowerCase(Locale.ROOT)).contains("/images/"))continue;
                        if(isPhoto && !base.matches("[A-Za-z0-9_-]{1,30}(?:_[2-9])?\\.(?i:jpg|jpeg|png)"))continue;
                        long limit=isBook?MAX_WORKBOOK_BYTES:14_000_000L;
                        Path dest=isBook?temp.resolve(base):folder.resolve(base);
                        try(OutputStream out=Files.newOutputStream(dest,StandardOpenOption.CREATE_NEW)){
                            byte[] buf=new byte[16_384];long single=0;int n;
                            while((n=zis.read(buf))!=-1){single+=n;total+=n;if(single>limit||total>MAX_ZIP_TOTAL)throw new IOException("Dữ liệu ZIP vượt giới hạn an toàn.");out.write(buf,0,n);}
                        }
                        if(isBook)books.add(dest);
                    }
                }
                if(books.size()!=1)throw new IOException("ZIP phải chứa đúng một file SAN_PHAM.xlsx hoặc SAN_PHAM.csv (hiện có "+books.size()+").");
                workbook=books.get(0);
            }else if(!name.endsWith(".xlsx")&&!name.endsWith(".csv")){
                throw new IOException("Chỉ hỗ trợ .xlsx, .csv hoặc .zip.");
            }
            if(Files.size(workbook)>MAX_WORKBOOK_BYTES)throw new IOException("File bảng tính quá 16 MB.");
            List<List<String>> grid=workbook.toString().toLowerCase(Locale.ROOT).endsWith(".csv")?readCsv(workbook):readXlsx(workbook);
            if(grid.isEmpty())throw new IOException("File sản phẩm trống.");
            Map<String,Integer> col=new HashMap<>();List<String> head=grid.get(0);
            for(int i=0;i<head.size();i++){String h=head.get(i).strip();if(!h.isBlank()){
                if(col.put(h.toLowerCase(Locale.ROOT),i)!=null)throw new IOException("Trùng tiêu đề cột: "+h);
            }}
            // Photo fields are OPTIONAL in inventory-only mode. Legacy worksheets remain compatible.
            for(String h:HEADERS)if(!Set.of("HinhAnhURL","AnhChinh","AnhPhu").contains(h)
                    && !col.containsKey(h.toLowerCase(Locale.ROOT)))
                throw new IOException("Thiếu cột '"+h+"' trong sheet SAN_PHAM.");
            List<Item> records=new ArrayList<>(),ignored=List.of();Set<String> seen=new HashSet<>();
            List<String> problems=new ArrayList<>();
            for(int i=1;i<grid.size();i++){
                List<String> row=grid.get(i);
                if(row.stream().allMatch(s->s==null||s.isBlank()))continue;
                if(records.size()>=MAX_PRODUCTS)throw new IOException("Giới hạn "+MAX_PRODUCTS+" sản phẩm mỗi lần nhập.");
                try {
                    Item item=fromRow(i+1,row,col);
                    if(!seen.add(item.sku()))throw new IllegalArgumentException("Mã "+item.sku()+" xuất hiện nhiều lần trong Excel.");
                    records.add(item);
                }catch(Exception ex){problems.add("Dòng "+(i+1)+": "+ex.getMessage());}
                if(problems.size()>=25)break;
            }
            if(!problems.isEmpty())throw new IOException("Phát hiện "+problems.size()+" lỗi đầu vào (chưa ghi SQL):\n"+String.join("\n",problems));
            if(records.isEmpty())throw new IOException("Sheet SAN_PHAM chưa có sản phẩm. Điền từ dòng 2.");
            return new Prepared(records,Files.isDirectory(folder)?folder:null,input,temp);
        }catch(Exception ex){if(temp!=null)deleteTree(temp);throw ex;}
    }
    private static String get(List<String> row,Map<String,Integer> columns,String name){
        Integer i=columns.get(name.toLowerCase(Locale.ROOT));
        return i!=null && i<row.size()?Objects.toString(row.get(i),"").strip():"";
    }
    private static Item fromRow(int num,List<String> r,Map<String,Integer> cols){
        String sku=DomainRules.sku(get(r,cols,"MaSP"));
        String name=DomainRules.required(get(r,cols,"TenSanPham"),"Tên sản phẩm",220);
        String cat=DomainRules.required(get(r,cols,"DanhMuc"),"Danh mục",80);
        String brand=DomainRules.required(get(r,cols,"ThuongHieu"),"Thương hiệu",80);
        String supplier=get(r,cols,"MaNCC");if(supplier.length()>20)throw new IllegalArgumentException("Mã NCC tối đa 20 ký tự.");
        long buy=number(get(r,cols,"GiaNhap"),"Giá nhập",999_999_999_999_999_999L);
        long sell=number(get(r,cols,"GiaBan"),"Giá bán",999_999_999_999_999_999L);
        int stock=(int)number(get(r,cols,"TonDau"),"Tồn đầu",Integer.MAX_VALUE);
        int warranty=(int)number(get(r,cols,"BaoHanhThang"),"Bảo hành",120);
        String desc=get(r,cols,"MoTa");if(desc.length()>1200)throw new IllegalArgumentException("Mô tả quá 1200 ký tự.");
        String source=DomainRules.https(get(r,cols,"TrangNguon"),"Nguồn model");if(source.length()>1000)throw new IllegalArgumentException("Nguồn model quá dài.");
        String url=DomainRules.https(get(r,cols,"HinhAnhURL"),"URL ảnh tham khảo");if(url.length()>1000)throw new IllegalArgumentException("URL ảnh quá dài.");
        String active=get(r,cols,"DangKinhDoanh");if(!active.equals("1")&&!active.equals("0"))throw new IllegalArgumentException("Đang kinh doanh nhập 1 hoặc 0.");
        String kind=get(r,cols,"LoaiDuLieu").toUpperCase(Locale.ROOT);
        if(!Set.of("DEMO","THUC_TE").contains(kind))throw new IllegalArgumentException("Loại dữ liệu nhập DEMO hoặc THUC_TE; không tự coi dữ liệu là thật.");
        List<String> photos=new ArrayList<>();
        String a=get(r,cols,"AnhChinh"),b=get(r,cols,"AnhPhu");
        if(!a.isBlank())photos.add(a);
        if(!b.isBlank())for(String f:b.split(";"))if(!f.isBlank())photos.add(f.strip());
        for(String photo:photos){
            String safe=photo.replace('\\','/');
            if(safe.contains("/")||!safe.matches("[A-Za-z0-9_-]{1,30}(?:_[2-9])?\\.(?i:jpg|jpeg|png)"))throw new IllegalArgumentException("Tên ảnh không hợp lệ: "+photo);
            String stem=safe.substring(0,safe.lastIndexOf('.'));
            if(!stem.equalsIgnoreCase(sku) && !stem.matches("(?i)"+java.util.regex.Pattern.quote(sku)+"_[2-9]"))
                throw new IllegalArgumentException("Ảnh "+photo+" không khớp mã sản phẩm "+sku+".");
        }
        return new Item(num,sku,name,cat,brand,supplier,buy,sell,stock,warranty,desc,source,url,active.equals("1"),kind.equals("DEMO"),List.copyOf(photos));
    }
    private static long number(String raw,String label,long maximum){
        if(raw.isEmpty())throw new IllegalArgumentException(label+" chưa nhập.");
        try {BigDecimal b=new BigDecimal(raw.replace(",",""));long val=b.longValueExact();if(val<0||val>maximum)throw new NumberFormatException();return val;}
        catch(ArithmeticException|NumberFormatException e){throw new IllegalArgumentException(label+" phải là số nguyên không âm, không quá "+maximum+".");}
    }
    /** Lightweight data preview. Database values are read, not changed. */
    public static String preview(Prepared p) throws Exception {
        Set<String> existing=new HashSet<>(),suppliers=new HashSet<>();
        for(Object[] r:Db.query("SELECT MaSP FROM dbo.DemoProducts"))existing.add(r[0].toString().toUpperCase(Locale.ROOT));
        for(Object[] r:Db.query("SELECT MaNCC FROM dbo.DemoSuppliers"))suppliers.add(r[0].toString().toUpperCase(Locale.ROOT));
        int add=0,update=0,photos=0;List<String> invalid=new ArrayList<>();
        StringBuilder out=new StringBuilder("XEM TRƯỚC — CHƯA THAY ĐỔI SQL SERVER\n\n");
        for(Item item:p.items){
            if(existing.contains(item.sku()))update++;else add++;
            if(!item.supplier().isBlank()&&!suppliers.contains(item.supplier().toUpperCase(Locale.ROOT)))
                invalid.add("Dòng "+item.excelRow()+": Nhà cung cấp '"+item.supplier()+"' không tồn tại trong SQL Server.");
            for(String photo:item.photoNames()) {
                if(p.imageFolder==null||!Files.isRegularFile(p.imageFolder.resolve(photo)))invalid.add("Dòng "+item.excelRow()+": Thiếu ảnh trong thư mục images/: "+photo);
                else photos++;
            }
        }
        if(!invalid.isEmpty())throw new IOException("Lỗi trước nhập (SQL chưa thay đổi):\n"+String.join("\n",invalid));
        out.append("Tổng: ").append(p.items.size()).append(" sản phẩm\n");
        out.append("Sản phẩm mới: ").append(add).append("\n");
        out.append("Mã đã tồn tại: ").append(update).append(" (mặc định KHÔNG cập nhật)\n");
        out.append("Ảnh được khai báo và tìm thấy: ").append(photos).append("\n\n");
        for(Item item:p.items.stream().limit(20).toList())out.append(existing.contains(item.sku())?"[ĐÃ CÓ] ":"[MỚI] ").append(item.sku()).append(" — ").append(item.name()).append("\n");
        if(p.items.size()>20)out.append("... và ").append(p.items.size()-20).append(" sản phẩm khác\n");
        out.append("\nLưu ý: Thêm mới giữ tồn đầu từ Excel; cập nhật KHÔNG thay đổi tồn đầu đã ghi.\n")
           .append("Ảnh chỉ tải từ thư mục/ZIP cục bộ; không tải URL khi chưa xác minh quyền.\n")
           .append("Tên tệp khớp SKU không chứng minh ảnh đúng model hoặc được phép sử dụng.");
        return out.toString();
    }
    private static void lookupInsert(Connection c,String table,String value)throws SQLException{
        if(!Set.of("DemoCategories","DemoBrands").contains(table))throw new IllegalArgumentException("Không cho phép bảng: "+table);
        String sql="IF NOT EXISTS(SELECT 1 FROM dbo."+table+" WITH (UPDLOCK,HOLDLOCK) WHERE Name=?) INSERT INTO dbo."+table+"(Name) VALUES (?)";
        try(PreparedStatement ps=c.prepareStatement(sql)){ps.setString(1,value);ps.setString(2,value);ps.executeUpdate();}
    }
    /** Only import image assets for rows actually added/updated, not skipped existing SKUs. */
    static List<String> importedPhotoSkus(List<Item> items,Set<String> accepted){
        return items.stream().map(Item::sku).filter(accepted::contains).distinct().toList();
    }
    /** Verify source images before any database write; do not claim model/license verified. */
    static void preflightDeclaredPhotos(Prepared p) throws IOException{
        if(p.imageFolder==null)return;
        for(Item item:p.items)for(String filename:item.photoNames()){
            Path img=p.imageFolder.resolve(filename).normalize();
            if(!img.startsWith(p.imageFolder.normalize()))throw new IOException("Đường dẫn ảnh vượt khỏi thư mục images: "+filename);
            try{BulkPhotoImport.validatePhoto(img);}
            catch(IOException ex){throw new IOException("Ảnh của "+item.sku()+" không hợp lệ (dòng "+item.excelRow()+"): "+ex.getMessage(),ex);}
        }
    }
    /** Database part is fully transactional. Photo files are deliberately best effort AFTER SQL commit. */
    public static Report apply(Prepared p,boolean updateExisting,Consumer<String> progress) throws Exception{
        if(p.items.isEmpty())throw new IllegalArgumentException("Không có sản phẩm để nhập.");
        preflightDeclaredPhotos(p); // fail before SQL commit if any explicitly declared image is corrupt
        int added=0,updated=0,skipped=0;List<String> messages=new ArrayList<>();
        Set<String> accepted=new LinkedHashSet<>();
        try(Connection c=Db.open()){
            if(p.items.stream().anyMatch(i->i.sku().startsWith("QA26")))TestDataGuard.check(c);
            c.setAutoCommit(false);c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            try{
                try(PreparedStatement supplier=c.prepareStatement("SELECT 1 FROM dbo.DemoSuppliers WHERE MaNCC=?")){
                    for(Item item:p.items)if(!item.supplier().isBlank()){
                        supplier.setString(1,item.supplier());try(ResultSet r=supplier.executeQuery()){
                            if(!r.next())throw new SQLException("Nhà cung cấp chưa tạo: "+item.supplier()+" (dòng "+item.excelRow()+").");
                        }
                    }
                }
                for(Item item:p.items){
                    boolean exists;
                    try(PreparedStatement lookup=c.prepareStatement("SELECT 1 FROM dbo.DemoProducts WITH(UPDLOCK,HOLDLOCK) WHERE MaSP=?")){
                        lookup.setString(1,item.sku());try(ResultSet rs=lookup.executeQuery()){exists=rs.next();}
                    }
                    if(exists&&!updateExisting){skipped++;messages.add("BỎ QUA ĐÃ CÓ "+item.sku());continue;}
                    lookupInsert(c,"DemoCategories",item.category());lookupInsert(c,"DemoBrands",item.brand());
                    if(!exists){
                        try(PreparedStatement stmt=c.prepareStatement("INSERT INTO dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,MaNCC,GiaNhap,GiaBan,TonDau,BaoHanhThang,MoTa,TrangNguon,HinhAnhURL,DangKinhDoanh,IsDemo) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)")){
                            Db.bind(stmt,item.sku(),item.name(),item.category(),item.brand(),item.supplier().isEmpty()?null:item.supplier(),item.purchase(),item.price(),item.initialStock(),item.warranty(),item.description(),item.sourceUrl(),item.imageUrl(),item.active(),item.isDemo());
                            if(stmt.executeUpdate()!=1)throw new SQLException("Không thể thêm: "+item.sku());added++;
                        }
                    }else{
                        // Explicitly selected THUC_TE/DEMO source type is preserved on UPDATE too.
                        // Formerly IsDemo was omitted, so updating a legacy SKU never made it visible
                        // in the operational product catalog even after the user verified it.
                        try(PreparedStatement stmt=c.prepareStatement("UPDATE dbo.DemoProducts SET TenSanPham=?,DanhMuc=?,ThuongHieu=?,MaNCC=?,GiaNhap=?,GiaBan=?,BaoHanhThang=?,MoTa=?,TrangNguon=?,HinhAnhURL=COALESCE(NULLIF(?,''),HinhAnhURL),DangKinhDoanh=?,IsDemo=? WHERE MaSP=?")){
                            Db.bind(stmt,item.name(),item.category(),item.brand(),item.supplier().isEmpty()?null:item.supplier(),item.purchase(),item.price(),item.warranty(),item.description(),item.sourceUrl(),item.imageUrl(),item.active(),item.isDemo(),item.sku());
                            if(stmt.executeUpdate()!=1)throw new SQLException("Không thể cập nhật: "+item.sku());updated++;
                        }
                    }
                    accepted.add(item.sku());
                    messages.add((exists?"CẬP NHẬT ":"THÊM ")+item.sku());
                }
                c.commit();
            }catch(Exception ex){c.rollback();throw ex;}
        }
        int copied=0,existsPhotos=0,failed=0;
        if(p.imageFolder!=null){
            try{
                List<String> codes=importedPhotoSkus(p.items,accepted);
                if(codes.isEmpty()){
                    messages.add("BỎ QUA NHẬP ẢNH: không có sản phẩm mới/cập nhật; không sửa ảnh của SKU đã bỏ qua.");
                } else {
                BulkPhotoImport.Outcome o=BulkPhotoImport.importFolder(p.imageFolder,ProductImages.imageDirectory(),codes,progress);
                copied=o.imported();existsPhotos=o.existing();failed=o.rejected();
                messages.addAll(o.messages());
                }
            }catch(Exception ex){failed++;messages.add("CẢNH BÁO: SQL đã COMMIT nhưng phần nhập ảnh lỗi: "+ex.getMessage());}
        }
        Report report=new Report(added,updated,skipped,copied,existsPhotos,failed,List.copyOf(messages));
        if(progress!=null)progress.accept("SQL ĐÃ LƯU: +"+added+" | cập nhật "+updated+" | đã có "+skipped+". Ảnh mới "+copied+" / lỗi "+failed);
        return report;
    }

    /** Read common Excel/CSV formats for authorized master-data import forms. */
    static List<List<String>> readSpreadsheet(Path file)throws Exception{
        if(file==null || !Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))throw new IOException("Không tìm thấy file.");
        String n=file.getFileName().toString().toLowerCase(Locale.ROOT);
        if(Files.size(file)>MAX_WORKBOOK_BYTES)throw new IOException("File vượt quá 16 MB.");
        if(n.endsWith(".xlsx"))return readXlsx(file);
        if(n.endsWith(".csv"))return readCsv(file);
        throw new IOException("Chỉ hỗ trợ .xlsx và .csv.");
    }
    private static List<List<String>> readCsv(Path file)throws IOException{
        String source=Files.readString(file,StandardCharsets.UTF_8);
        if(!source.isEmpty()&&source.charAt(0)=='\ufeff')source=source.substring(1);
        List<List<String>> rows=new ArrayList<>();List<String> row=new ArrayList<>();StringBuilder cell=new StringBuilder();boolean quotes=false;
        for(int i=0;i<source.length();i++){
            char ch=source.charAt(i);
            if(ch=='"'){if(quotes&&i+1<source.length()&&source.charAt(i+1)=='"'){cell.append('"');i++;}else quotes=!quotes;}
            else if(ch==','&&!quotes){row.add(cell.toString());cell.setLength(0);}
            else if((ch=='\r'||ch=='\n')&&!quotes){if(ch=='\r'&&i+1<source.length()&&source.charAt(i+1)=='\n')i++;row.add(cell.toString());cell.setLength(0);rows.add(row);row=new ArrayList<>();if(rows.size()>MAX_PRODUCTS+10)throw new IOException("CSV quá dài.");}
            else cell.append(ch);
        }
        if(quotes)throw new IOException("CSV có dấu nháy kép chưa đóng.");
        if(cell.length()>0||!row.isEmpty()){row.add(cell.toString());rows.add(row);}
        return rows;
    }
    private static Document xml(InputStream in)throws Exception{
        DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        f.setFeature("http://xml.org/sax/features/external-general-entities",false);
        f.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING,true);
        f.setXIncludeAware(false);f.setExpandEntityReferences(false);
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD,"");f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
        return f.newDocumentBuilder().parse(in);
    }
    private static byte[] zipRead(ZipFile file,String path,long limit)throws Exception{
        ZipEntry entry=file.getEntry(path);if(entry==null)throw new IOException("XLSX thiếu thành phần "+path);
        if(entry.getSize()>limit)throw new IOException("XLSX có thành phần quá lớn: "+path);
        try(InputStream in=file.getInputStream(entry);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>limit)throw new IOException("XLSX vượt giới hạn XML.");out.write(buf,0,n);}return out.toByteArray();
        }
    }
    private static String rich(Element element){
        StringBuilder text=new StringBuilder();NodeList ts=element.getElementsByTagNameNS("*","t");for(int i=0;i<ts.getLength();i++)text.append(ts.item(i).getTextContent());return text.toString();
    }
    private static String firstText(Element e,String tag){NodeList nodes=e.getElementsByTagNameNS("*",tag);return nodes.getLength()==0?"":nodes.item(0).getTextContent();}
    private static int colNumber(String cell){int result=0;for(int i=0;i<cell.length();i++){char ch=cell.charAt(i);if(ch<'A'||ch>'Z')break;result=result*26+(ch-'A'+1);}return result-1;}
    private static List<List<String>> readXlsx(Path file)throws Exception{
        try(ZipFile zip=new ZipFile(file.toFile())){
            List<String> shared=new ArrayList<>();
            if(zip.getEntry("xl/sharedStrings.xml")!=null){
                Document str=xml(new ByteArrayInputStream(zipRead(zip,"xl/sharedStrings.xml",8_000_000)));
                NodeList items=str.getElementsByTagNameNS("*","si");if(items.getLength()>300_000)throw new IOException("Quá nhiều chuỗi trong file Excel.");
                for(int i=0;i<items.getLength();i++)shared.add(rich((Element)items.item(i)));
            }
            Document wb=xml(new ByteArrayInputStream(zipRead(zip,"xl/workbook.xml",2_000_000)));
            Document rel=xml(new ByteArrayInputStream(zipRead(zip,"xl/_rels/workbook.xml.rels",2_000_000)));
            Map<String,String> refs=new HashMap<>();
            NodeList rs=rel.getElementsByTagNameNS("*","Relationship");
            for(int i=0;i<rs.getLength();i++){Element e=(Element)rs.item(i);refs.put(e.getAttribute("Id"),e.getAttribute("Target"));}
            String path=null;NodeList sheets=wb.getElementsByTagNameNS("*","sheet");
            for(int i=0;i<sheets.getLength();i++){
                Element s=(Element)sheets.item(i);
                if(i==0 || s.getAttribute("name").equalsIgnoreCase("SAN_PHAM")){
                    String id=s.getAttributeNS("http://schemas.openxmlformats.org/officeDocument/2006/relationships","id");
                    String target=refs.get(id);if(target==null)throw new IOException("Excel không tìm thấy quan hệ worksheet.");
                    path=target.startsWith("/")?target.substring(1):"xl/"+target;
                    path=Paths.get(path).normalize().toString().replace('\\','/');
                    if(!path.startsWith("xl/"))throw new IOException("Đường dẫn sheet không hợp lệ.");
                    if(s.getAttribute("name").equalsIgnoreCase("SAN_PHAM"))break;
                }
            }
            if(path==null)throw new IOException("Excel không có sheet dữ liệu.");
            Document doc=xml(new ByteArrayInputStream(zipRead(zip,path,MAX_WORKBOOK_BYTES)));
            NodeList nodes=doc.getElementsByTagNameNS("*","row");
            List<List<String>> result=new ArrayList<>();
            for(int i=0;i<nodes.getLength();i++){
                Element row=(Element)nodes.item(i);int rowNo;
                try{rowNo=Integer.parseInt(row.getAttribute("r"));}catch(NumberFormatException ex){rowNo=i+1;}
                if(rowNo>MAX_PRODUCTS+10)break;
                while(result.size()<rowNo)result.add(new ArrayList<>());
                List<String> values=result.get(rowNo-1);
                NodeList children=row.getChildNodes();
                for(int j=0;j<children.getLength();j++){
                    Node node=children.item(j);if(!(node instanceof Element c)||!c.getLocalName().equals("c"))continue;
                    int col=colNumber(c.getAttribute("r"));if(col<0||col>60)continue;
                    while(values.size()<=col)values.add("");
                    String type=c.getAttribute("t"),value;
                    if(type.equals("inlineStr"))value=rich(c);
                    else if(type.equals("s")){
                        String idx=firstText(c,"v");int ix=Integer.parseInt(idx);if(ix<0||ix>=shared.size())throw new IOException("Shared String index sai.");value=shared.get(ix);
                    }else if(type.equals("b"))value=firstText(c,"v").equals("1")?"1":"0";
                    else value=firstText(c,"v");
                    values.set(col,value);
                }
            }
            return result;
        }
    }
}

package vn.techstore;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
/** Transactions lock product rows in SKU order before checking stock. */
public final class SalesService {
 private SalesService(){}
 public static Map<String,Integer> normalize(Map<String,Integer> lines){
  if(lines.isEmpty())throw new IllegalArgumentException("Đơn hàng chưa có sản phẩm.");
  Map<String,Integer> result=new TreeMap<>();
  lines.forEach((k,v)->{if(v==null||v<=0)throw new IllegalArgumentException("Số lượng phải > 0");String sku=DomainRules.sku(k);if(result.putIfAbsent(sku,v)!=null)throw new IllegalArgumentException("Trùng mã sản phẩm trong giỏ: "+sku);});
  return result;
 }
 public static String sell(String customer,Map<String,Integer> cart)throws Exception{
  var lines=normalize(cart);String id="NEW"+UUID.randomUUID().toString().replace("-","").substring(0,16);
  try(Connection c=Db.open()){
   c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);c.setAutoCommit(false);
   try{
    // No synthetic/legacy customer can be used for an official invoice.
    try(PreparedStatement verify=c.prepareStatement("SELECT 1 FROM dbo.DemoCustomers WITH(UPDLOCK,HOLDLOCK) WHERE MaKH=? AND IsSynthetic=0")){
     verify.setString(1,customer);try(ResultSet result=verify.executeQuery()){if(!result.next())throw new IllegalArgumentException("Khách hàng chưa thuộc dữ liệu vận hành: "+customer);}
    }
    Map<String,long[]> prices=new TreeMap<>();
    for(var line:lines.entrySet()){
     try(PreparedStatement ps=c.prepareStatement("SELECT GiaBan,GiaNhap,TonDau-(SELECT COALESCE(SUM(CAST(d.SoLuong AS bigint)),0) FROM DemoOrderDetails d JOIN DemoOrders o ON o.MaDon=d.MaDon WHERE d.MaSP=p.MaSP AND o.TrangThai=N'HOAN_THANH' AND o.IsSynthetic=0) FROM DemoProducts p WITH(UPDLOCK,HOLDLOCK) WHERE p.MaSP=? AND p.DangKinhDoanh=1 AND p.IsDemo=0")){
      ps.setString(1,line.getKey());try(ResultSet r=ps.executeQuery()){if(!r.next()||r.getLong(3)<line.getValue())throw new IllegalArgumentException("Không đủ tồn hoặc sản phẩm ngừng bán: "+line.getKey());prices.put(line.getKey(),new long[]{r.getLong(1),r.getLong(2)});}
     }
    }
    try(PreparedStatement ps=c.prepareStatement("INSERT INTO DemoOrders(MaDon,MaKH,Ngay,TrangThai,IsSynthetic) VALUES(?,?,?,N'HOAN_THANH',0)")){Db.bind(ps,id,customer,java.sql.Date.valueOf(LocalDate.now()));ps.executeUpdate();}
    try(PreparedStatement ps=c.prepareStatement("INSERT INTO DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES(?,?,?,?,?)")){for(var line:lines.entrySet()){long[] price=prices.get(line.getKey());Db.bind(ps,id,line.getKey(),line.getValue(),price[0],price[1]);ps.addBatch();}ps.executeBatch();}
    c.commit();return id;
   }catch(Exception ex){c.rollback();throw ex;}
  }
 }
 public static String receive(String sku,int quantity,long cost,String note)throws Exception{
  DomainRules.sku(sku);if(quantity<=0||cost<0||cost>999999999999999999L)throw new IllegalArgumentException("Số lượng/giá nhập không hợp lệ.");
  String id="IN"+UUID.randomUUID().toString().replace("-","").substring(0,16);
  try(Connection c=Db.open()){
   c.setAutoCommit(false);
   try{
    try(PreparedStatement ps=c.prepareStatement("UPDATE DemoProducts SET TonDau=TonDau+? WHERE MaSP=? AND IsDemo=0 AND TonDau<=2147483647-?")){Db.bind(ps,quantity,sku,quantity);if(ps.executeUpdate()!=1)throw new IllegalArgumentException("Mã sản phẩm không tồn tại hoặc vượt giới hạn tồn kho.");}
    try(PreparedStatement ps=c.prepareStatement("INSERT INTO DemoStockReceipts(MaPhieu,MaSP,SoLuong,GiaNhap,GhiChu) VALUES(?,?,?,?,?)")){Db.bind(ps,id,sku,quantity,cost,note);ps.executeUpdate();}
    c.commit();return id;
   }catch(Exception ex){c.rollback();throw ex;}
  }
 }
}

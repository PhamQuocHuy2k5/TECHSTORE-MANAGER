package vn.techstore;
import java.util.List;
/** Read-only warehouse data review. Photos are intentionally irrelevant for inventory operation. */
public final class ReadinessGate {
 private ReadinessGate(){}
 public static List<Object[]> fetchAuditRows() throws Exception {
    return Db.query("SELECT MaSP,TenSanPham,DangKinhDoanh,IsDemo,TonDau,GiaBan,GiaNhap FROM dbo.DemoProducts ORDER BY MaSP");
 }
 public static String classify(boolean demo,long openingStock,long price) {
    if(demo)return "CẦN XÁC MINH NGUỒN HÀNG";
    if(price<=0)return "CẦN BỔ SUNG GIÁ BÁN";
    if(openingStock<=0)return "CẦN KIỂM KÊ TỒN";
    return "CẦN ĐỐI CHIẾU THỰC TẾ";
 }
}

package vn.techstore;

import java.util.List;

/** Text-first warehouse row projection; never infers physical stock or prices from demo records. */
public final class InventoryView {
    private InventoryView() {}
    public static final String[] COLUMNS={"Mã SP","Tên sản phẩm","Danh mục","Tồn theo sổ",
        "Tình trạng kho","Giá bán","Giá nhập","Thương hiệu","Nhà cung cấp","Bảo hành","Nguồn dữ liệu"};
    public record Summary(long official,long demo,long low,long out,long units) {}
    private static long numeric(Object number){return number instanceof Number n?n.longValue():0;}
    public static String stockStatus(boolean demo,boolean active,long stock){
        if(demo)return "CHƯA KIỂM KÊ";
        if(!active)return "NGỪNG KINH DOANH";
        if(stock<0)return "ÂM / CẦN ĐỐI SOÁT";
        if(stock==0)return "HẾT HÀNG";
        if(stock<=5)return "SẮP HẾT";
        return "CÒN HÀNG";
    }
    /** SQL_PRODUCTS shape: SKU, name, cat, brand, buy, sell, stock, url, supplier, warranty, active, demo. */
    public static Object[] displayRow(Object[] r){
        if(r==null||r.length<12)throw new IllegalArgumentException("Thiếu cột sản phẩm từ SQL.");
        boolean demo=Boolean.TRUE.equals(r[11]), active=Boolean.TRUE.equals(r[10]);
        long stock=numeric(r[6]),sell=numeric(r[5]),buy=numeric(r[4]);
        return new Object[]{r[0],r[1],r[2],demo?"Chưa kiểm kê":stock,
            stockStatus(demo,active,stock),demo?"Chưa xác minh":sell==0?"Chưa cập nhật":sell,
            demo?"Chưa xác minh":buy==0?"Chưa cập nhật":buy,
            r[3],r[8],r[9],demo?"DEMO / THAM KHẢO":"VẬN HÀNH"};
    }
    public static Summary summarize(List<Object[]> rows){
        long official=0,demo=0,low=0,out=0,units=0;
        for(Object[] r:rows){
            if(Boolean.TRUE.equals(r[11])){demo++;continue;}
            official++;long stock=numeric(r[6]);units+=stock;
            String state=stockStatus(false,Boolean.TRUE.equals(r[10]),stock);
            if(state.equals("SẮP HẾT"))low++;
            if(state.equals("HẾT HÀNG")||state.startsWith("ÂM"))out++;
        }
        return new Summary(official,demo,low,out,units);
    }
}

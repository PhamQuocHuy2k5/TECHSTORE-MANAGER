package vn.techstore;

import java.net.URI;
import java.util.Objects;

/** Input validation independent of Swing and SQL Server, suitable for offline tests. */
public final class DomainRules {
    private DomainRules() {}
    public static String required(String value,String label,int maxLength) {
        String text=Objects.requireNonNullElse(value,"").strip();
        if(text.isEmpty()) throw new IllegalArgumentException(label+" không được để trống.");
        if(text.length()>maxLength) throw new IllegalArgumentException(label+" không được quá "+maxLength+" ký tự.");
        return text;
    }
    public static long nonNegativeLong(String value,String label){
        String raw=Objects.requireNonNullElse(value,"").strip();
        if(!raw.matches("(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)"))
            throw new IllegalArgumentException(label+" phải là số nguyên không âm (ví dụ 1000 hoặc 1,000).");
        String text=raw.replace(",","");
        try {return Long.parseLong(text);}catch(NumberFormatException ex){throw new IllegalArgumentException(label+" quá lớn.",ex);}
    }
    public static String sku(String value){
        String s=required(value,"Mã sản phẩm",20);
        if(!s.matches("[A-Z0-9][A-Z0-9_-]{0,19}"))throw new IllegalArgumentException("Mã sản phẩm chỉ dùng A-Z, 0-9, _ hoặc - (viết hoa).");
        return s;
    }
    public static int quantity(String value){
        long n=nonNegativeLong(value,"Số lượng");
        if(n>Integer.MAX_VALUE)throw new IllegalArgumentException("Số lượng vượt giới hạn.");
        return (int)n;
    }
    public static int warranty(String value){
        long n=nonNegativeLong(value,"Bảo hành");
        if(n>120)throw new IllegalArgumentException("Bảo hành cần trong khoảng 0–120 tháng.");
        return (int)n;
    }
    public static String https(String value,String label){
        String v=Objects.requireNonNullElse(value,"").strip();
        if(v.isEmpty())return v;
        try{
            URI u=URI.create(v);
            if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getRawUserInfo()!=null)
                throw new IllegalArgumentException(label+" phải là đường dẫn HTTPS hợp lệ.");
        }catch(IllegalArgumentException ex){throw new IllegalArgumentException(label+" phải là đường dẫn HTTPS hợp lệ.",ex);}
        return v;
    }
}

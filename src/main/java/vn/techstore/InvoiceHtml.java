package vn.techstore;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.util.List;

/** A print-ready SALES RECEIPT (not a tax invoice). Values from SQL, escaped to HTML. */
public final class InvoiceHtml {
    private InvoiceHtml() { }
    private static String clean(Object value) {
        String s=String.valueOf(value==null?"":value);
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
            .replace("\"","&quot;").replace("'","&#39;");
    }
    public static String render(Object[] header, List<Object[]> lines) {
        if(header==null || header.length<4 || lines==null || lines.isEmpty())
            throw new IllegalArgumentException("Thiếu thông tin hóa đơn");
        DecimalFormat fmt=new DecimalFormat("#,##0");
        StringBuilder table=new StringBuilder();BigDecimal total=BigDecimal.ZERO;
        for(Object[] line:lines){
            if(line.length<4)throw new IllegalArgumentException("Thiếu cột hóa đơn");
            int qty=((Number)line[2]).intValue();
            BigDecimal unit=new BigDecimal(String.valueOf(line[3]));
            if(qty<=0 || unit.signum()<0)throw new IllegalArgumentException("Chi tiết hóa đơn không hợp lệ");
            BigDecimal amount=unit.multiply(BigDecimal.valueOf(qty));total=total.add(amount);
            table.append("<tr><td>").append(clean(line[0])).append("</td><td>").append(clean(line[1]))
                .append("</td><td class='num'>").append(qty).append("</td><td class='num'>")
                .append(fmt.format(unit)).append("</td><td class='num'>").append(fmt.format(amount))
                .append("</td></tr>");
        }
        return "<!DOCTYPE html><html lang='vi'><head><meta charset='utf-8'><title>Phiếu bán hàng "+clean(header[0])+"</title>"+
            "<style>@page{size:A4;margin:17mm}body{font-family:Arial,sans-serif;color:#1d2b44;margin:0;background:#f4f7fc}"+
            ".paper{background:white;max-width:840px;margin:24px auto;padding:45px;box-shadow:0 4px 30px #dde4ee}"+
            "header{display:flex;justify-content:space-between;border-bottom:3px solid #245de4;padding-bottom:20px}"+
            "h1{color:#102647;font-size:27px;margin:3px 0}small{color:#60718d}h2{font-size:16px;color:#245de4}"+
            "table{width:100%;border-collapse:collapse;margin-top:24px}td,th{text-align:left;padding:11px;border-bottom:1px solid #e2e9f2;font-size:13px}"+
            "th{background:#eef4ff;color:#102647}.num{text-align:right}.total{text-align:right;font-size:23px;font-weight:bold;margin-top:25px}"+
            ".note{padding:15px;margin-top:30px;background:#f1f6ff;font-size:12px;color:#53637b}"+
            "button{margin:15px 0;background:#245de4;color:white;border:none;padding:12px 24px;border-radius:7px;cursor:pointer}"+
            "@media print{body{background:white}.paper{box-shadow:none;margin:0;padding:0}button{display:none}}</style></head><body><div class='paper'>"+
            "<button onclick='window.print()'>In / Lưu PDF</button><header><div><small>QUẢN LÝ CỬA HÀNG CÔNG NGHỆ</small><h1>TECHSTORE MANAGER</h1>"+
            "<small>Phiếu ghi nhận bán hàng • không phải hóa đơn thuế</small></div><div><h2>PHIẾU BÁN HÀNG</h2><div><b>Mã:</b> "+clean(header[0])+"</div><div><b>Ngày:</b> "+clean(header[1])+"</div></div></header>"+
            "<p><b>Khách hàng:</b> "+clean(header[2])+"</p><p><b>Trạng thái:</b> "+clean(header[3])+"</p>"+
            "<table><thead><tr><th>SKU</th><th>Sản phẩm</th><th class='num'>SL</th><th class='num'>Đơn giá</th><th class='num'>Thành tiền</th></tr></thead><tbody>"+
            table+"</tbody></table><div class='total'>TỔNG CỘNG: "+fmt.format(total)+" ₫</div>"+
            "<div class='note'>Dữ liệu lấy từ SQL Server tại thời điểm xuất. Phiếu chưa xác nhận thanh toán qua ngân hàng, VAT hay mã số thuế."+
            " Hãy lưu cùng giao dịch để phục vụ đối chiếu.</div></div></body></html>";
    }
    public static Path write(Object[] header,List<Object[]> lines,Path root)throws IOException {
        String id=String.valueOf(header[0]);
        if(!id.matches("[A-Za-z0-9_-]{1,60}"))throw new IOException("Mã đơn không hợp lệ");
        Files.createDirectories(root);Path output=root.resolve("PHIEU_BAN_"+id+".html").toAbsolutePath();
        Files.writeString(output,render(header,lines),StandardCharsets.UTF_8);
        return output;
    }
}

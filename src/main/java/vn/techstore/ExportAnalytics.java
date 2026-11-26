package vn.techstore;
import java.util.*;
import java.math.BigDecimal;
/** Chart data derived from the exported SQL snapshot, not fabricated. */
final class ExportAnalytics {
 record Plot(String title,String metric,List<Object[]> rows,boolean line,boolean horizontal){}
 static List<Plot> plots(List<XlsxExport.Sheet> sheets){
  List<Plot> out=new ArrayList<>();
  for(var s:sheets){
   if(s.rows().isEmpty()||s.name().equals("Tổng quan")||s.name().equals("Nguồn dữ liệu"))continue;
   String[] h=s.headers();int time=find(h,"Tháng","Kỳ","Quý","STT tuần","Ngày"), group=find(h,"Danh mục","Thương hiệu","SKU","Mã SP","Tên","Tên sản phẩm","Sản phẩm","Mã NCC","Trạng thái","Tình trạng kho","Nhóm","Loại dữ liệu","Nguồn dữ liệu","Nhóm tuổi","ABC","XYZ");
   if(time>=0&&s.rows().size()<=16){for(int c=0;c<h.length;c++)if(c!=time&&metric(h[c]))add(out,s,time,c,true,false);}
   else if(time>=0){Map<String,BigDecimal> counts=new TreeMap<>();Map<Integer,Map<String,BigDecimal>> totals=new LinkedHashMap<>();for(int c=0;c<h.length;c++)if(c!=time&&metric(h[c])&&!h[c].contains("%")&&!h[c].startsWith("TB"))totals.put(c,new TreeMap<>());for(Object[] r:s.rows())if(time<r.length&&r[time]!=null){String v=r[time].toString();if(v.matches("\\d{4}-\\d{2}.*")){String m=v.substring(0,7);counts.merge(m,BigDecimal.ONE,BigDecimal::add);for(var e:totals.entrySet())if(e.getKey()<r.length&&r[e.getKey()] instanceof Number n){try{e.getValue().merge(m,new BigDecimal(n.toString()),BigDecimal::add);}catch(NumberFormatException ignored){}}}}append(out,s.name()+" • Giao dịch theo tháng","Số bản ghi",counts,true,false);for(var e:totals.entrySet())append(out,s.name()+" • "+h[e.getKey()]+" theo tháng",h[e.getKey()],e.getValue(),true,false);}
   else if(group>=0){for(int c=0;c<h.length;c++)if(c!=group&&metric(h[c])&&!h[c].contains("%")&&!h[c].startsWith("TB"))add(out,s,group,c,false,true);}
   for(String key:List.of("Danh mục","Thương hiệu","Trạng thái","Tình trạng kho","Nhóm","Loại dữ liệu","Nguồn dữ liệu","Nhóm tuổi","ABC","XYZ")){int g=find(h,key);if(g<0||((s.name().equals("Tình trạng tồn")||s.name().equals("Cơ cấu danh mục")||s.name().equals("Theo danh mục")||s.name().equals("Theo thương hiệu"))))continue;Map<String,BigDecimal> counts=new LinkedHashMap<>();for(Object[] r:s.rows())if(g<r.length&&r[g]!=null)counts.merge(r[g].toString(),BigDecimal.ONE,BigDecimal::add);append(out,s.name()+" • Số bản ghi theo "+key,"Số bản ghi",counts,false,true);}
  }
  return List.copyOf(out.subList(0,Math.min(24,out.size())));
 }
 private static int find(String[] headers,String... keys){for(String k:keys)for(int i=0;i<headers.length;i++)if(headers[i].equalsIgnoreCase(k))return i;return -1;}
 private static boolean metric(String h){String k=h.toLowerCase(Locale.ROOT);return k.matches(".*(doanh thu|giá vốn|lãi gộp|lợi nhuận|số đơn|^đơn$|^sl$|số lượng|sl bán|sl nhập|đã bán|tồn|giá trị|phiếu nhập|tổng sku|biên gộp|tb trên đơn|nhập kho|xuất kho|còn lại|^sku$|chênh lệch|thành tiền|bán [0-9]|bán trong kỳ|đề xuất nhập|dự báo/ngày|số ngày đủ hàng|số khách).* ".trim());}
 private static void add(List<Plot> out,XlsxExport.Sheet s,int label,int metric,boolean line,boolean top){Map<String,BigDecimal> values=new LinkedHashMap<>();for(Object[] r:s.rows())if(label<r.length&&metric<r.length&&r[label]!=null&&r[metric] instanceof Number n){try{values.merge(r[label].toString(),new BigDecimal(n.toString()),BigDecimal::add);}catch(NumberFormatException ignored){}}append(out,s.name()+" • "+s.headers()[metric],s.headers()[metric],values,line,top);}
 private static void append(List<Plot> out,String title,String metric,Map<String,BigDecimal> values,boolean line,boolean top){if(values.isEmpty())return;var entries=new ArrayList<>(values.entrySet());boolean truncated=entries.size()>16;if(truncated&&top)entries.sort(Map.Entry.<String,BigDecimal>comparingByValue().reversed());if(truncated&&!top)return;List<Object[]> rows=new ArrayList<>();for(var e:entries.subList(0,Math.min(16,entries.size())))rows.add(new Object[]{e.getKey(),e.getValue()});out.add(new Plot(title+(truncated?" (Top 16)":""),metric,List.copyOf(rows),line,top));}
 static XlsxExport.Sheet sheet(List<Plot> plots){List<Object[]> rows=new ArrayList<>();for(Plot p:plots){rows.add(new Object[]{p.title(),p.metric()});rows.addAll(p.rows());while(rows.size()%20!=0)rows.add(new Object[]{"",""});}return new XlsxExport.Sheet("Phân tích biểu đồ",new String[]{"Nhóm / kỳ","Giá trị tại lúc xuất"},rows);}
}

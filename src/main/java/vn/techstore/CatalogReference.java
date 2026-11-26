package vn.techstore;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Research catalog from offline CSV. No prices, synthetic stock, fake sales or auto promotion. */
public final class CatalogReference {
 private CatalogReference(){}
 public record Entry(String sku,String model,String category,String brand,String source){}
 public static List<Entry> load() throws Exception {
  Map<String,Entry> items=new LinkedHashMap<>();
  for(String name:new String[]{"DANH_MUC_28_SP_NGUON_HANG.csv","100_SAN_PHAM_CAN_KIEM_DUYET.csv"}) {
   Path file=Path.of("catalog",name);
   if(!Files.isRegularFile(file))continue;
   List<String> lines=Files.readAllLines(file,StandardCharsets.UTF_8);
   if(lines.isEmpty())continue;
   List<String> headings=parseLine(lines.get(0).replace("\uFEFF", ""));
   Map<String,Integer> idx=new HashMap<>();
   for(int i=0;i<headings.size();i++)idx.put(headings.get(i).trim(),i);
   for(String line:lines.subList(1,lines.size())){
    if(line.isBlank())continue;
    List<String> fields=parseLine(line);
    String sku=get(fields,idx,"MaSP"),nameField=get(fields,idx,"TenSanPham");
    String source=get(fields,idx,"TrangNguon");
    if(!sku.matches("[A-Za-z0-9_-]{1,30}") || nameField.isBlank()||!source.startsWith("https://"))continue;
    items.putIfAbsent(sku,new Entry(sku,nameField,get(fields,idx,"DanhMuc"),get(fields,idx,"ThuongHieu"),source));
   }
  }
  return List.copyOf(items.values());
 }
 private static List<String> parseLine(String line) {
  List<String> columns=new ArrayList<>();StringBuilder field=new StringBuilder();boolean quoted=false;
  for(int i=0;i<line.length();i++){
   char c=line.charAt(i);
   if(c=='"') {
    if(quoted && i+1<line.length()&&line.charAt(i+1)=='"'){field.append('"');i++;}
    else quoted=!quoted;
   }else if(c==',' && !quoted){columns.add(field.toString());field.setLength(0);}
   else field.append(c);
  }
  columns.add(field.toString());return columns;
 }
 private static String get(List<String> fields,Map<String,Integer> index,String key){
  Integer i=index.get(key);return i==null||i>=fields.size()?"":fields.get(i).trim();
 }
}

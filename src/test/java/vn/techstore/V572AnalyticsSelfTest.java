package vn.techstore;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.*;
/** Exercise production XLSX writer and importer, without touching SQL. */
public class V572AnalyticsSelfTest {
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);int checked=0;
  for(String set:List.of("A","B","C","D")){
   Path folder=root.resolve("BO_"+set);
   try(var p=ProductBatchImport.prepare(folder.resolve("SAN_PHAM_"+set+".xlsx"))){if(p.items.size()!=5)throw new AssertionError("Product rows");checked++;}
   String[] files={"DANH_MUC","THUONG_HIEU","NHA_CUNG_CAP","KHACH_HANG","PHIEU_NHAP","DON_HANG"};
   for(int i=0;i<files.length;i++){var p=EntityBatchImport.prepare(EntityBatchImport.Kind.values()[i],folder.resolve(files[i]+"_"+set+".xlsx"));if(p.rows().size()!=5)throw new AssertionError(files[i]);checked++;}
  }
  List<Object[]> months=new ArrayList<>();for(int i=1;i<=12;i++)months.add(new Object[]{i,1000*i,700*i,300*i,10*i,25*i});
  List<XlsxExport.Sheet> sheets=List.of(new XlsxExport.Sheet("Theo tháng",new String[]{"Tháng","Doanh thu","Giá vốn","Lãi gộp","Đơn","SL"},months),new XlsxExport.Sheet("Top sản phẩm",new String[]{"SKU","SL bán","Doanh thu"},List.of(new Object[]{"A",50,500},new Object[]{"B",40,400})),new XlsxExport.Sheet("Tổng quan",new String[]{"Chỉ số","Giá trị"},List.<Object[]>of(new Object[]{"Nguồn","Mô phỏng - kiểm thử xuất Excel"})));
  Path x=Path.of(args[1]);XlsxExport.write(x,sheets,true);int charts=0;
  try(ZipFile z=new ZipFile(x.toFile())){var entries=z.entries();while(entries.hasMoreElements()){var e=entries.nextElement();if(e.getName().endsWith(".xml")||e.getName().endsWith(".rels")){var factory=DocumentBuilderFactory.newInstance();factory.setNamespaceAware(true);try(var in=z.getInputStream(e)){var doc=factory.newDocumentBuilder().parse(in);if(e.getName().matches("xl/charts/chart[0-9]+\\.xml")){charts++;if(doc.getElementsByTagNameNS("*","f").getLength()!=2)throw new AssertionError("Chart ranges");}}}}}
  if(charts!=7)throw new AssertionError("Expected seven charts, got "+charts);
  System.out.println("PASS: "+checked+" XLSX files parsed by production importer; "+charts+" native Excel charts, XML and references parsed.");
 }
}

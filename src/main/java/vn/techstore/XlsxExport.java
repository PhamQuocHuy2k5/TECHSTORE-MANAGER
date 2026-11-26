package vn.techstore;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import java.io.*;
/** Minimal OOXML writer, no external dependency; user strings always inline text. */
public final class XlsxExport {
 public record Sheet(String name,String[] headers,List<Object[]> rows){}
 private static final String NS="http://schemas.openxmlformats.org/spreadsheetml/2006/main", REL="http://schemas.openxmlformats.org/officeDocument/2006/relationships", PKG="http://schemas.openxmlformats.org/package/2006/relationships";
 private static final String XML="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";
 private static String esc(String s){return s.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]","").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
 private static String col(int i){StringBuilder b=new StringBuilder();for(i++;i>0;i=(i-1)/26)b.insert(0,(char)('A'+(i-1)%26));return b.toString();}
 private static void put(ZipOutputStream z,String name,String content)throws IOException{z.putNextEntry(new ZipEntry(name));z.write((XML+content).getBytes(StandardCharsets.UTF_8));z.closeEntry();}
 private static String rel(String id,String type,String target){return "<Relationship Id=\""+id+"\" Type=\""+REL+"/"+type+"\" Target=\""+target+"\"/>";}
 private static String relationships(String s){return "<Relationships xmlns=\""+PKG+"\">"+s+"</Relationships>";}
 private static String override(String file,String type){return "<Override PartName=\"/"+file+"\" ContentType=\"application/vnd.openxmlformats-officedocument."+type+"+xml\"/>";}
 private static String cell(String ref,Object val,boolean header){if(val instanceof Number n && !(n instanceof Double d&&!Double.isFinite(d)) && !(n instanceof Float f&&!Float.isFinite(f)))return "<c r=\""+ref+"\" s=\"2\"><v>"+n+"</v></c>";return "<c r=\""+ref+"\" t=\"inlineStr\" s=\""+(header?1:0)+"\"><is><t xml:space=\"preserve\">"+esc(Objects.toString(val,""))+"</t></is></c>";}
 public static void write(Path target,List<Sheet> sheets,boolean chart)throws IOException{
  if(sheets.isEmpty())throw new IllegalArgumentException("Chưa có dữ liệu xuất");List<ExportAnalytics.Plot> plots=chart?ExportAnalytics.plots(sheets):List.of();
  if(!plots.isEmpty()){sheets=new ArrayList<>(sheets);sheets.add(ExportAnalytics.sheet(plots));}
  int plotSheet=plots.isEmpty()?0:sheets.size();Path tmp=Files.createTempFile(target.toAbsolutePath().getParent(),"techstore-",".xlsx");
  try{try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(tmp))){
   StringBuilder types=new StringBuilder("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/>");types.append(override("xl/workbook.xml","spreadsheetml.sheet.main")).append(override("xl/styles.xml","spreadsheetml.styles"));
   StringBuilder wb=new StringBuilder("<workbook xmlns=\""+NS+"\" xmlns:r=\""+REL+"\"><sheets>"),rels=new StringBuilder();int i=0;
   for(Sheet sheet:sheets){i++;String file="worksheets/sheet"+i+".xml";types.append(override("xl/"+file,"spreadsheetml.worksheet"));wb.append("<sheet name=\"").append(esc(sheet.name)).append("\" sheetId=\"").append(i).append("\" r:id=\"rId").append(i).append("\"/>");rels.append(rel("rId"+i,"worksheet",file));
    StringBuilder s=new StringBuilder("<worksheet xmlns=\""+NS+"\" xmlns:r=\""+REL+"\"><sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><cols>");for(int c=0;c<sheet.headers.length;c++){int width=sheet.headers[c].contains("Sản phẩm")?48:Math.max(16,Math.min(38,sheet.headers[c].length()+6));s.append("<col min=\"").append(c+1).append("\" max=\"").append(c+1).append("\" width=\"").append(width).append("\" customWidth=\"1\"/>");}s.append("</cols><sheetData><row r=\"1\" ht=\"24\" customHeight=\"1\">");for(int c=0;c<sheet.headers.length;c++)s.append(cell(col(c)+"1",sheet.headers[c],true));s.append("</row>");int r=1;for(Object[] row:sheet.rows){r++;s.append("<row r=\"").append(r).append("\">");for(int c=0;c<sheet.headers.length;c++)s.append(cell(col(c)+r,c<row.length?row[c]:null,false));s.append("</row>");}s.append("</sheetData><autoFilter ref=\"A1:").append(col(sheet.headers.length-1)).append(r).append("\"/>");if(i==plotSheet)s.append("<drawing r:id=\"rId1\"/>");s.append("</worksheet>");put(z,"xl/"+file,s.toString());
   }
   rels.append(rel("rIdStyles","styles","styles.xml"));put(z,"xl/workbook.xml",wb+"</sheets></workbook>");put(z,"xl/_rels/workbook.xml.rels",relationships(rels.toString()));put(z,"_rels/.rels",relationships(rel("rId1","officeDocument","xl/workbook.xml")));
   put(z,"xl/styles.xml","<styleSheet xmlns=\""+NS+"\"><fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><color rgb=\"FFFFFFFF\"/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts><fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF173252\"/><bgColor indexed=\"64\"/></patternFill></fill></fills><borders count=\"1\"><border/></borders><cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFill=\"1\" applyFont=\"1\"/><xf numFmtId=\"3\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/></cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
   if(plotSheet>0){
    types.append(override("xl/drawings/drawing1.xml","drawingml.drawing"));
    put(z,"xl/worksheets/_rels/sheet"+plotSheet+".xml.rels",relationships(rel("rId1","drawing","../drawings/drawing1.xml")));
    StringBuilder drawing=new StringBuilder("<xdr:wsDr xmlns:xdr=\"http://schemas.openxmlformats.org/drawingml/2006/spreadsheetDrawing\" xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\">");
    StringBuilder chartRels=new StringBuilder();int n=0;
    for(ExportAnalytics.Plot plot:plots){n++;types.append(override("xl/charts/chart"+n+".xml","drawingml.chart"));chartRels.append(rel("rId"+n,"chart","../charts/chart"+n+".xml"));
     int first=1+(n-1)*20;drawing.append(anchor(n,first,first+19));
     put(z,"xl/charts/chart"+n+".xml",plotXml(plot,first+2,n));
    }
    put(z,"xl/drawings/drawing1.xml",drawing+"</xdr:wsDr>");put(z,"xl/drawings/_rels/drawing1.xml.rels",relationships(chartRels.toString()));
   }
   put(z,"[Content_Types].xml",types+"</Types>");
  }Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
 }
 private static String anchor(int n,int from,int to){
  return "<xdr:twoCellAnchor><xdr:from><xdr:col>4</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>"+from+"</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:from><xdr:to><xdr:col>12</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>"+to+"</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:to><xdr:graphicFrame><xdr:nvGraphicFramePr><xdr:cNvPr id=\""+(n+1)+"\" name=\"Chart "+n+"\"/><xdr:cNvGraphicFramePr/></xdr:nvGraphicFramePr><xdr:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"0\" cy=\"0\"/></xdr:xfrm><a:graphic><a:graphicData uri=\"http://schemas.openxmlformats.org/drawingml/2006/chart\"><c:chart xmlns:c=\"http://schemas.openxmlformats.org/drawingml/2006/chart\" xmlns:r=\""+REL+"\" r:id=\"rId"+n+"\"/></a:graphicData></a:graphic></xdr:graphicFrame><xdr:clientData/></xdr:twoCellAnchor>";
 }
 private static String plotXml(ExportAnalytics.Plot p,int first,int n){
  int last=first+p.rows().size()-1;String sheet="'Phân tích biểu đồ'!";StringBuilder cat=new StringBuilder(),val=new StringBuilder();int i=0;
  for(Object[] row:p.rows()){cat.append("<c:pt idx=\"").append(i).append("\"><c:v>").append(esc(row[0].toString())).append("</c:v></c:pt>");val.append("<c:pt idx=\"").append(i++).append("\"><c:v>").append(row[1]).append("</c:v></c:pt>");}
  String title="<c:title><c:tx><c:rich><a:bodyPr/><a:lstStyle/><a:p><a:r><a:t>"+esc(p.title())+"</a:t></a:r></a:p></c:rich></c:tx><c:overlay val=\"0\"/></c:title>";
  String ser="<c:ser><c:idx val=\"0\"/><c:order val=\"0\"/><c:tx><c:v>"+esc(p.metric())+"</c:v></c:tx><c:spPr><a:solidFill><a:srgbClr val=\"2563EB\"/></a:solidFill><a:ln><a:solidFill><a:srgbClr val=\"2563EB\"/></a:solidFill></a:ln></c:spPr><c:cat><c:strRef><c:f>"+sheet+"$A$"+first+":$A$"+last+"</c:f><c:strCache><c:ptCount val=\""+i+"\"/>"+cat+"</c:strCache></c:strRef></c:cat><c:val><c:numRef><c:f>"+sheet+"$B$"+first+":$B$"+last+"</c:f><c:numCache><c:formatCode>General</c:formatCode><c:ptCount val=\""+i+"\"/>"+val+"</c:numCache></c:numRef></c:val></c:ser>";
  String plot=p.line()?"<c:lineChart><c:grouping val=\"standard\"/>"+ser+"<c:axId val=\"100\"/><c:axId val=\"200\"/></c:lineChart>":"<c:barChart><c:barDir val=\""+(p.horizontal()?"bar":"col")+"\"/><c:grouping val=\"clustered\"/>"+ser+"<c:axId val=\"100\"/><c:axId val=\"200\"/></c:barChart>";
  String axes="<c:catAx><c:axId val=\"100\"/><c:scaling><c:orientation val=\"minMax\"/></c:scaling><c:delete val=\"0\"/><c:axPos val=\""+(p.horizontal()?"l":"b")+"\"/><c:tickLblPos val=\"nextTo\"/><c:crossAx val=\"200\"/><c:crosses val=\"autoZero\"/><c:auto val=\"1\"/><c:lblAlgn val=\"ctr\"/><c:lblOffset val=\"100\"/></c:catAx><c:valAx><c:axId val=\"200\"/><c:scaling><c:orientation val=\"minMax\"/></c:scaling><c:delete val=\"0\"/><c:axPos val=\""+(p.horizontal()?"b":"l")+"\"/><c:majorGridlines/><c:numFmt formatCode=\"#,##0\" sourceLinked=\"0\"/><c:tickLblPos val=\"nextTo\"/><c:crossAx val=\"100\"/><c:crosses val=\"autoZero\"/><c:crossBetween val=\"between\"/></c:valAx>";
  return "<c:chartSpace xmlns:c=\"http://schemas.openxmlformats.org/drawingml/2006/chart\" xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\"><c:chart>"+title+"<c:plotArea><c:layout/>"+plot+axes+"</c:plotArea><c:plotVisOnly val=\"1\"/></c:chart></c:chartSpace>";
 }

}

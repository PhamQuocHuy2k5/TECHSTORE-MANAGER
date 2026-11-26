package vn.techstore;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.List;
/** Generates an explicitly synthetic visual verification contact sheet, never a SQL screenshot. */
public final class V33ChartPreview {
 public static void main(String[] args)throws Exception{
   var products=List.of(
      new MarketIntelligence.Product("MOU001","Chuột Demo","Chuột","Demo",25,25,new BigDecimal("2500000"),new BigDecimal("1500000"),BigDecimal.ONE,BigDecimal.ONE,2L,28.0,0L,"THEO DÕI","THEO DÕI","","",null),
      new MarketIntelligence.Product("RAM001","RAM Demo","RAM","Demo",15,18,new BigDecimal("1800000"),new BigDecimal("900000"),BigDecimal.ONE,BigDecimal.ONE,2L,28.0,0L,"THEO DÕI","THEO DÕI","","",null),
      new MarketIntelligence.Product("SSD001","SSD Demo","SSD","Demo",15,12,new BigDecimal("1200000"),new BigDecimal("800000"),BigDecimal.ONE,BigDecimal.ONE,2L,28.0,0L,"THEO DÕI","THEO DÕI","","",null));
   var cats=List.of(new MarketIntelligence.Segment("Chuột",0,25,new BigDecimal("2500000")),new MarketIntelligence.Segment("RAM",0,18,new BigDecimal("1800000")),new MarketIntelligence.Segment("SSD",0,12,new BigDecimal("1200000")));
   var ages=List.of(new MarketIntelligence.Segment("18-24",7,21,new BigDecimal("1200000")),new MarketIntelligence.Segment("25-34",10,25,new BigDecimal("2200000")),new MarketIntelligence.Segment("35-44",5,9,new BigDecimal("850000")));
   var ageCat=List.of(new MarketIntelligence.AgeCategory("18-24","Chuột",5,8,new BigDecimal("750000")),new MarketIntelligence.AgeCategory("25-34","Chuột",7,15,new BigDecimal("1400000")),new MarketIntelligence.AgeCategory("25-34","RAM",6,12,new BigDecimal("1000000")),new MarketIntelligence.AgeCategory("35-44","SSD",5,8,new BigDecimal("800000")));
   var surveys=List.of(new MarketIntelligence.Survey("Chuột",9,4.4),new MarketIntelligence.Survey("RAM",7,3.8),new MarketIntelligence.Survey("SSD",8,4.0));
   List<MarketIntelligence.Week> weeks=new ArrayList<>();int[] quantities={8,10,9,14,16,12,18,22};for(int i=0;i<quantities.length;i++)weeks.add(new MarketIntelligence.Week(LocalDate.of(2026,9,7).plusWeeks(i),quantities[i],BigDecimal.valueOf(quantities[i]*105000L)));
   var r=new MarketIntelligence.Result(90,true,LocalDate.of(2026,11,21),products,cats,ages,ageCat,surveys,weeks,22,22,24);
   MarketCharts[] charts={MarketCharts.salesTrend(r),MarketCharts.categoryDonut(r),MarketCharts.topProducts(r),MarketCharts.ageGroups(r),MarketCharts.survey(r),MarketCharts.salesVolumeArea(r),MarketCharts.ageCategoryHeatmap(r)};
   int w=1150,h=1300;BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();g.setColor(new Color(245,248,252));g.fillRect(0,0,w,h);
   g.setColor(new Color(23,42,67));g.setFont(new Font("SansSerif",Font.BOLD,25));g.drawString("TECHSTORE V3.3  •  KIỂM THỬ BIỂU ĐỒ JAVA2D",35,41);
   g.setFont(new Font("SansSerif",Font.PLAIN,14));g.drawString("SỐ LIỆU MINH HỌA TẠO CHO KIỂM THỬ — KHÔNG PHẢI KHẢO SÁT THỊ TRƯỜNG / SQL SERVER",35,69);
   for(int i=0;i<charts.length;i++){
      int x=35+(i%2)*555,y=96+(i/2)*298;charts[i].setSize(530,279);Graphics2D cg=(Graphics2D)g.create(x,y,530,279);charts[i].paint(cg);cg.dispose();
   }
   g.dispose();ImageIO.write(img,"png",new File(args.length>0?args[0]:"docs/evidence/v33/chart-styles-TEST-DATA.png"));
   System.out.println("Created synthetic chart-render preview");
 }
}

package vn.techstore;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.zip.ZipFile;

/** Pure offline regression: no false claims about SQL Server or Windows runtime. */
public final class V33SelfTest {
    private static int passed=0;
    private static void check(boolean ok,String label){if(!ok)throw new AssertionError("FAIL: "+label);passed++;}
    private static MarketIntelligence.Product item(String sku,String cat,long stock,long sold,long sold30, InventoryAdvisor.Advice forecast){
        return MarketIntelligence.evaluate(sku,"Sample "+sku,cat,"DemoBrand",stock,sold,sold30,
          new BigDecimal("1200000"),new BigDecimal("850000"),new BigDecimal("120000"),new BigDecimal("85000"),
          3L,90,forecast);
    }
    public static void main(String[] args)throws Exception{
        check(MarketIntelligence.validAgeGroup("18-24"),"age band young adult");
        check(MarketIntelligence.validAgeGroup("45+"),"age band 45+");
        check(!MarketIntelligence.validAgeGroup("unknown"),"unknown age rejected");
        check(!MarketIntelligence.validAgeGroup("12-17"),"minor age rejected");
        check(MarketIntelligence.classification(0,9,14,90,2.0,7).contains("ƯU TIÊN"),"sold out -> replenishment");
        check(MarketIntelligence.classification(14,0,0,90,null,7).contains("ĐẨY TỒN"),"slow movement zero sales");
        check(MarketIntelligence.classification(14,1,1,90,null,7).contains("BÁN CHẬM"),"slow movement low sales");
        check(MarketIntelligence.classification(4,9,14,90,2.0,7).equals("ƯU TIÊN NHẬP"),"restock lead time");
        check(MarketIntelligence.classification(18,12,50,90,50.0,7).equals("CÓ NHU CẦU - THEO DÕI"),"normal movement");
        check(MarketIntelligence.classification(8,0,0,90,null,7).equals("CHƯA ĐỦ BẰNG CHỨNG"),"do not invent opportunity");
        check(MarketIntelligence.MIN_GROUP==5,"privacy group threshold");
        check(MarketIntelligence.safeDiscount(new BigDecimal("100"),new BigDecimal("80"))==10.0,"discount capped at ten");
        check(MarketIntelligence.safeDiscount(new BigDecimal("101"),new BigDecimal("100"))==0.0,"cannot discount below margin");
        check(MarketIntelligence.safeDiscount(new BigDecimal("120"),new BigDecimal("0"))==null,"missing cost blocks price advice");
        check(MarketIntelligence.safeDiscount(BigDecimal.ZERO,new BigDecimal("80"))==null,"zero price blocks price advice");
        int[] low=new int[84]; var unknown=InventoryAdvisor.evaluate("RAM1","RAM1",15,low,7,7);
        var slow=item("SKU01","RAM",15,0,0,unknown);
        check(slow.reorderSuggestion()==null,"no forecast without evidence");
        check(slow.marketing().contains("combo"),"inventory markdown suggestion not automatic");
        check(slow.explanation().contains("Không phải khảo sát thị trường"),"provenance disclaimer");
        int[] stable=new int[84];Arrays.fill(stable,1);
        var forecast=InventoryAdvisor.evaluate("SKU02","Mouse",2,stable,7,7);
        var priority=item("SKU02","Chuột",2,28,10,forecast);
        check(priority.classification().equals("ƯU TIÊN NHẬP"),"forecast classifies short cover");
        check(priority.reorderSuggestion()!=null&&priority.reorderSuggestion()>0,"restock advised when qualified");
        var dates=List.of(new MarketIntelligence.Week(LocalDate.of(2026,11,2),8,new BigDecimal("80000")),
                          new MarketIntelligence.Week(LocalDate.of(2026,11,9),10,new BigDecimal("110000")));
        var res=new MarketIntelligence.Result(90,true,LocalDate.of(2026,11,21),List.of(slow,priority),
            List.of(new MarketIntelligence.Segment("Chuột",0,28,new BigDecimal("1200000")),
                 new MarketIntelligence.Segment("RAM",0,0,BigDecimal.ZERO)),List.of(),List.of(),List.of(),dates,0,0,0);
        check(MarketIntelligence.workbook(res).size()==8,"eight Excel report tabs");
        var campaigns=MarketingPlanner.propose(res);
        check(campaigns.size()>=1,"draft campaign plan created");
        check(campaigns.stream().allMatch(c->c.approval().contains("DỰ THẢO")),"never auto approve marketing");
        check(campaigns.stream().allMatch(c->c.audience().contains("Chưa đủ dữ liệu")),"no invented age targeting");
        check(MarketingPlanner.worksheet(campaigns).rows().size()==campaigns.size(),"campaigns exported to excel");
        check(MarketIntelligence.workbook(res).get(0).rows().size()==2,"chart source trend loaded");
        check(MarketIntelligence.workbook(res).get(0).rows().get(0)[0] instanceof Number,"chart numeric categories");
        check(MarketIntelligence.workbook(res).get(0).rows().get(0)[1] instanceof BigDecimal,"chart numeric values");
        MarketCharts[] charts={MarketCharts.salesTrend(res),MarketCharts.categoryDonut(res),MarketCharts.topProducts(res),MarketCharts.ageGroups(res),MarketCharts.survey(res),MarketCharts.salesVolumeArea(res),MarketCharts.ageCategoryHeatmap(res)};
        for(MarketCharts chart:charts){
            chart.setSize(520,290);BufferedImage img=new BufferedImage(520,290,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=img.createGraphics();chart.paint(g);g.dispose();
            check(img.getRGB(20,21)!=0,"Swing chart renders without exception: "+chart.getName());
        }
        var p=Files.createTempFile("techstore-v33-", ".xlsx");
        try{
            XlsxExport.write(p,MarketIntelligence.workbook(res),true);
            try(ZipFile z=new ZipFile(p.toFile())){
                check(z.getEntry("xl/charts/chart1.xml")!=null,"xlsx chart present");
                check(z.getEntry("xl/worksheets/sheet8.xml")!=null,"xlsx 8th notes sheet present");
            }
        }finally{Files.deleteIfExists(p);}
        System.out.println("V3.3 Market intelligence pure/offline: "+passed+" PASS");
    }
}

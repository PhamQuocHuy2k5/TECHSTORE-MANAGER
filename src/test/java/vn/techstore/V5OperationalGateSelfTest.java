package vn.techstore;
import java.util.*;
/** No network or SQL required; pure business rules and configuration regression gates. */
public final class V5OperationalGateSelfTest {
    private static int count=0;
    private static void ok(boolean yes,String reason){if(!yes)throw new AssertionError(reason);System.out.println("[PASS] "+reason);count++;}
    public static void main(String[] args){
        ok(!ScheduledReports.defaults().synthetic(),"Scheduled reports default to operational records");
        ok(!ScheduledReports.defaults().enabled(),"No reports run automatically without opt-in");
        Properties p=new Properties();p.setProperty("db.server","127.0.0.1");p.setProperty("db.port","51433");p.setProperty("db.name","TechStoreManagerDemo");
        String url=Db.url(p);
        ok(url.contains(":51433;"),"JDBC uses the verified SQL port");
        ok(!url.contains("instanceName="),"Fixed-port JDBC does not depend on SQL Browser");
        Map<String,Integer> cart=SalesService.normalize(Map.of("MOU001",2,"RAM001",1));
        ok(cart.size()==2&&cart.get("MOU001")==2,"POS accepts validated multi-line cart");
        try{SalesService.normalize(Map.of("MOU001",-1));throw new AssertionError("Quantity rejected");}
        catch(IllegalArgumentException expected){ok(true,"POS rejects negative quantities");}
        InventoryAdvisor.Advice a=InventoryAdvisor.evaluate("MOU001","Mouse",10,new int[84],7,7);
        ok("THIẾU DỮ LIỆU".equals(a.status()),"Forecast refuses to guess with no real history");
        ok(a.suggestedReorder()==null,"Forecast does not recommend purchasing without evidence");
        ok(ProductImages.sources().size()>=4,"Licensed Commons source list is present");
        System.out.println("V5 operational gate: "+count+"/"+count+" PASS");
    }
}

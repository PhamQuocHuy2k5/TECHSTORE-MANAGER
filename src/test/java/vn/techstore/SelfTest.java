package vn.techstore;
/** Standalone offline regression checks: no Maven, SQL Server or JUnit required. */
public class SelfTest {
    private static int passed=0;
    private static void equals(Object expected,Object actual,String desc){
        if(!expected.equals(actual))throw new AssertionError(desc+" expected="+expected+", actual="+actual);
        passed++;
    }
    private static void rejects(Runnable action,String desc){
        try{action.run();throw new AssertionError(desc+" should reject input");}
        catch(IllegalArgumentException expected){passed++;}
    }
    public static void main(String[] args){
        equals("RAM001",DomainRules.required("  RAM001  ","Mã",20),"trim");
        rejects(()->DomainRules.required("   ","Mã",20),"empty");
        rejects(()->DomainRules.required("123456","Mã",5),"too long");
        equals(1090000L,DomainRules.nonNegativeLong("1,090,000","Giá"),"money");
        rejects(()->DomainRules.nonNegativeLong("-1","Giá"),"negative money");
        rejects(()->DomainRules.nonNegativeLong("1.5","Giá"),"fraction money");
        rejects(()->DomainRules.nonNegativeLong("1,2","Giá"),"malformed separator");
        rejects(()->DomainRules.nonNegativeLong("9999999999999999999999","Giá"),"overflow money");
        equals(5,DomainRules.quantity("5"),"quantity");
        rejects(()->DomainRules.quantity("2147483648"),"quantity overflow");
        equals(24,DomainRules.warranty("24"),"warranty");
        rejects(()->DomainRules.warranty("121"),"warranty limit");
        equals("https://example.org/image.png",DomainRules.https("https://example.org/image.png","Image"),"https");
        rejects(()->DomainRules.https("http://bad.example","Ảnh"),"reject http");
        rejects(()->DomainRules.https("https://u:p@example.org/a","Ảnh"),"reject credentials");
        equals("\"abc\"",CsvUtil.cell("abc"),"csv plain");
        equals("\"' =1+1\"",CsvUtil.cell(" =1+1"),"csv formula with spaces");
        equals("\"a\"\"b\"",CsvUtil.cell("a\"b"),"csv quote");
        equals("\"a b\"",CsvUtil.cell("a\nb"),"csv newlines");
        System.out.println("SelfTest PASS: "+passed+" assertions");
    }
}

package vn.techstore;
import java.nio.file.*;
import java.util.*;
/** Tests the actual bundled 128 row CSV/XLSX, without a SQL Server mutation. */
public final class V53CatalogSelfTest {
    static int tests=0;
    static void check(boolean b,String title){if(!b)throw new AssertionError(title);System.out.println("PASS "+title);tests++;}
    public static void main(String[] args)throws Exception{
        try(var data=BundledCatalog.prepare()){
            check(data.items.size()==128,"128 SKU in JAR bundled CSV");
            check(data.items.stream().map(ProductBatchImport.Item::sku).distinct().count()==128,"unique SKU");
            check(data.items.stream().allMatch(x->x.isDemo()&&!x.active()),"DEMO labels / no active sales");
            check(data.items.stream().allMatch(x->x.price()==0&&x.purchase()==0&&x.initialStock()==0),"no fabricated prices or stock");
            check(data.items.stream().allMatch(x->x.sourceUrl().startsWith("https://")),"product source URLs recorded");
            check(data.items.stream().allMatch(x->x.photoNames().isEmpty()),"no unverified images bundled");
        }
        try(var workbook=ProductBatchImport.prepare(Path.of("catalog","TECHSTORE_128_SAN_PHAM_CO_DU_LIEU_THAM_KHAO.xlsx"))){
            check(workbook.items.size()==128,"Excel workbook really contains 128 importable data rows");
            check(workbook.items.get(0).sku().equals("TSMOU001"),"first workbook SKU");
            check(workbook.items.get(127).isDemo(),"last workbook DEMO source type");
        }
        check(BundledCatalog.REFERENCE_ITEMS==128,"correct bundled catalog count");
        System.out.println("V5.3 CATALOG OFFLINE TESTS: "+tests+"/"+tests+" PASS; SQL commit NOT tested here");
    }
}

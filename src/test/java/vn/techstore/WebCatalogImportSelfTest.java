package vn.techstore;
import java.nio.file.Path;
import java.util.HashSet;
/** Offline test of actual exported catalog CSV/XLSX with the application's real importer. */
public final class WebCatalogImportSelfTest {
    public static void main(String[] args) throws Exception {
        Path base=Path.of("tools/web_catalog");
        for (Path input : new Path[]{base.resolve("output/SAN_PHAM.csv"),base.resolve("TECHSTORE_WEB_CATALOG_KIEM_DUYET.xlsx")}) {
            try(ProductBatchImport.Prepared prep=ProductBatchImport.prepare(input)){
                if(prep.items.size()!=28)throw new AssertionError("Expected 28 entries; got "+prep.items.size());
                HashSet<String> cats=new HashSet<>(),brands=new HashSet<>(),skus=new HashSet<>();
                for(ProductBatchImport.Item item:prep.items){
                    if(!skus.add(item.sku()))throw new AssertionError("Duplicate SKU "+item.sku());
                    if(!item.isDemo() || item.active() || item.price()!=0 || item.purchase()!=0 || item.initialStock()!=0)
                        throw new AssertionError("Unsafe live status/price/inventory: "+item.sku());
                    if(item.sourceUrl().isBlank() || !item.sourceUrl().startsWith("https://"))
                        throw new AssertionError("Missing source "+item.sku());
                    cats.add(item.category());brands.add(item.brand());
                }
                if(cats.size()!=10||brands.size()!=13)throw new AssertionError("Category/brand coverage changed");
                System.out.println("PASS catalog import "+input.getFileName()+"; rows=28; categories="+cats.size()+" brands="+brands.size());
            }
        }
    }
}

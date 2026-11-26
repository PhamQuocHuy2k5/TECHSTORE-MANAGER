package vn.techstore;

public final class ProductImagesSelfTest {
    public static void main(String[] args) {
        if(ProductImages.sources().size()!=4)throw new AssertionError("expected four verified sources");
        for(ProductImages.Source s:ProductImages.sources().values()) {
            if(!s.imageUrl().startsWith("https://upload.wikimedia.org/"))throw new AssertionError(s.sku());
            if(!s.pageUrl().startsWith("https://commons.wikimedia.org/"))throw new AssertionError(s.sku());
            if(!s.license().equals("CC BY-SA 4.0"))throw new AssertionError(s.sku());
            if(s.author().isBlank())throw new AssertionError("missing attribution");
        }
        if(ProductImages.source("SSD001")!=null)throw new AssertionError("wrong SSD capacity mapping");
        if(ProductImages.existing("../malicious")!=null)throw new AssertionError("path traversal");
        System.out.println("ProductImagesSelfTest PASS: four sources, URLs, licenses, no false SSD mapping");
    }
}

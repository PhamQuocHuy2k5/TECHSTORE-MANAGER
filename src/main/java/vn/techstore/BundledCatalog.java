package vn.techstore;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.function.Consumer;

/** 128 source-linked product REFERENCES (100 + 28), not verified prices, stock or photos. */
public final class BundledCatalog {
    private BundledCatalog() {}
    public static final int REFERENCE_ITEMS = 128;
    private static final String RESOURCE = "/catalog/SAN_PHAM_128_THAM_KHAO_DEMO.csv";
    public static ProductBatchImport.Prepared prepare() throws Exception {
        Path isolated = Files.createTempDirectory("techstore-128-demo-");
        Path tmp = isolated.resolve("SAN_PHAM.csv");
        try (InputStream in = BundledCatalog.class.getResourceAsStream(RESOURCE)) {
            if(in==null) throw new FileNotFoundException("JAR thiếu catalog 128 dòng: " + RESOURCE);
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
            ProductBatchImport.Prepared prepared = ProductBatchImport.prepare(tmp);
            if(prepared.items.size()!=REFERENCE_ITEMS || prepared.items.stream().anyMatch(x->!x.isDemo() || x.active() || x.price()!=0 || x.initialStock()!=0)) {
                prepared.close();
                throw new IOException("Catalog có dữ liệu không an toàn, dừng trước khi ghi SQL.");
            }
            return prepared;
        } finally {
            Files.deleteIfExists(tmp);
            Files.deleteIfExists(isolated);
        }
    }
    public static ProductBatchImport.Report importAfterConsent(Consumer<String> progress) throws Exception {
        try (ProductBatchImport.Prepared prepared = prepare()) {
            // Existing operational records with the same SKU are never overwritten.
            ProductBatchImport.Report result = ProductBatchImport.apply(prepared, false, progress);
            // Verify that the exact SKU group exists after commit; caller can inspect count.
            Set<String> desired = new HashSet<>();
            for (ProductBatchImport.Item item : prepared.items) desired.add(item.sku());
            int matched = 0;
            for (Object[] r : Db.query("SELECT MaSP FROM dbo.DemoProducts WHERE IsDemo=1"))
                if(desired.contains(String.valueOf(r[0]))) matched++;
            if(progress!=null) progress.accept("Kiểm tra SQL sau nhập: " + matched + "/" + REFERENCE_ITEMS + " SKU DEMO có mặt; không có ảnh, giá hay tồn kho xác minh.");
            return result;
        }
    }
}

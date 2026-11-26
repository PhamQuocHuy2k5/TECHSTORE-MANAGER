package vn.techstore;

import java.nio.file.*;
import java.util.*;

/** Offline tests for reconciliation arithmetic + SQL migration contract.
 * Does NOT claim any SQL Server trigger has actually executed.
 */
public final class V41SelfTest {
 private static int passed=0;
 private static void ok(boolean value,String message) {if(!value)throw new AssertionError(message);passed++;}
 public static void main(String[] args) throws Exception {
  ok(StockLedger.difference(21,21)==0,"stock balances match");
  ok(StockLedger.difference(21,20)==-1,"negative discrepancy");
  ok(StockLedger.difference(21,24)==3,"positive discrepancy");
  ok(StockLedger.difference(0,0)==0,"empty inventory");
  ok(StockLedger.difference(-2,-2)==0,"existing invalid negative inventory still visible");
  boolean overflow=false;try{StockLedger.difference(Long.MIN_VALUE,Long.MAX_VALUE);}catch(ArithmeticException expected){overflow=true;}
  ok(overflow,"overflow detected rather than wrapped");
  List<Object[]> sample=List.of(new Object[]{"AAA","A",10L,10L,0L},new Object[]{"BBB","B",11L,9L,-2L});
  ok(StockLedger.mismatchedCount(sample)==1,"diff counts");
  ok(StockLedger.mismatchedCount(List.of())==0,"empty rows");
  ok(StockLedger.RECONCILIATION_SQL.contains("DemoOrderDetails")&&StockLedger.RECONCILIATION_SQL.contains("HOAN_THANH"),"SQL legacy balance formula");
  ok(StockLedger.RECONCILIATION_SQL.contains("SUM(QuantityDelta)"),"SQL ledger formula");
  Path migration=Path.of("database/09-v41-inventory-ledger.sql");
  String sql=Files.readString(migration).toUpperCase(Locale.ROOT);
  ok(sql.contains("CREATE TABLE DBO.DEMOSTOCKMOVEMENTS"),"movement table");
  ok(sql.contains("CREATE OR ALTER TRIGGER DBO.TRG_TECHSTORE_V41_PRODUCTS_AUDIT"),"products trigger");
  ok(sql.contains("CREATE OR ALTER TRIGGER DBO.TRG_TECHSTORE_V41_ORDERLINES_AUDIT"),"order lines trigger");
  ok(sql.contains("CREATE OR ALTER TRIGGER DBO.TRG_TECHSTORE_V41_ORDERSTATUS_AUDIT"),"order status trigger");
  ok(sql.contains("TRANSACTION ISOLATION LEVEL SERIALIZABLE"),"migration snapshot isolation");
  ok(sql.contains("TRG_TECHSTORE_V41_MOVEMENT_IMMUTABLE")&&sql.contains("INSTEAD OF UPDATE,DELETE"),"reject ledger mutation");
  ok(sql.contains("BEGIN TRANSACTION") && sql.contains("ROLLBACK TRANSACTION"),"transaction handling");
  ok(!sql.matches("(?s).*\\n\\s*(DROP|TRUNCATE|DELETE\\s+FROM)\\s+.*"),"migration does not destroy business data");
  ok(sql.contains("WHERE NOT EXISTS")&&sql.contains("WHERE M.MASP=P.MASP"),"baseline idempotent");
  ok(sql.contains("SUM(DELTA)<>0"),"ignore price-only detail edits");
  ok(sql.contains("TRANGTHAI=N'HOAN_THANH'"),"cancelled orders excluded");
  ok(sql.contains("GROUP BY L.MASP,I.MADON")&&sql.contains("TRANGTHAI"),"status reversals grouped");
  String verify=Files.readString(Path.of("database/10-v41-verify-ledger-READ_ONLY.sql")).toUpperCase(Locale.ROOT);
  ok(verify.contains("CHENHLECH")&&verify.contains("DEMOStockMovements".toUpperCase(Locale.ROOT)),"read-only verification");
  ok(!verify.matches("(?s).*\\n\\s*(UPDATE|DROP|TRUNCATE|DELETE|INSERT)\\s+.*"),"verify never mutates");
  System.out.println("V4.1 offline contract & arithmetic PASS "+passed+"/"+passed+" (SQL Server integration NOT run)");
 }
}

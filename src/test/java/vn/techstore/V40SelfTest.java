package vn.techstore;
import java.nio.file.*;
import java.util.*;

/** No database/LLM required. Tests evaluation provenance and safety checks. */
public final class V40SelfTest {
  private static int passed;
  private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);passed++;}
  public static void main(String[] args)throws Exception{
    Path p=Files.createTempFile("techstore-v40-eval-",".csv");
    try {
      check(ForecastEvaluation.read(p).isEmpty()==false?false:true,"empty file not accepted");
    }catch(java.io.IOException expected){passed++;}
    try{
      Files.writeString(p,"model,split,mae,rmse,wape,bias,observations,source\nseasonal_naive,test,1.2,1.5,30.0,-0.2,220,DEMO\n");
      var report=ForecastEvaluation.read(p);
      check(report.size()==1,"one metric");
      check(report.get(0).source().equals("DEMO"),"demo provenance");
      check(report.get(0).mae()==1.2,"numeric parse");
      check(report.get(0).observations()==220,"observations");
      Files.writeString(p,"model,split,mae,rmse,wape,bias,observations,source\nx,test,NaN,1,2,3,1,DEMO\n");
      boolean failed=false;try{ForecastEvaluation.read(p);}catch(java.io.IOException ok){failed=true;}
      check(failed,"reject NaN");
      Files.writeString(p,"model,split,mae,rmse,wape,bias,observations,source\nx,test,1,1,2,3,1,REAL\n");
      failed=false;try{ForecastEvaluation.read(p);}catch(java.io.IOException ok){failed=true;}
      check(failed,"reject unknown source");
      Files.writeString(p,"model,split,mae,rmse,wape,bias,observations,source\nx,test,1,1,2,3,1,REAL_UNVERIFIED\n");
      check(ForecastEvaluation.read(p).get(0).source().equals("REAL_UNVERIFIED"),"unverified source stays marked");
    }finally{Files.deleteIfExists(p);}
    check(ForecastEvaluation.read(Path.of("missing_file_v40_no_data.csv")).isEmpty(),"missing report is empty state");
    var stub=new ProductBatchImport.Item(2,"SKU001","S","Chuột","Logitech","",1,2,0,0,"","","",true,true,List.of("SKU001.jpg"));
    check(ProductBatchImport.importedPhotoSkus(List.of(stub),Set.of()).isEmpty(),"skipped existing SKU cannot acquire photos");
    check(ProductBatchImport.importedPhotoSkus(List.of(stub),Set.of("SKU001")).equals(List.of("SKU001")),"new SKU can acquire photos");
    Path folder=Files.createTempDirectory("v40-photo-preflight-");
    try{
      Path inbox=Files.createDirectories(folder.resolve("images"));
      Files.writeString(inbox.resolve("SKU001.jpg"),"not a photo");
      Path csv=folder.resolve("SAN_PHAM.csv");
      Files.writeString(csv,String.join(",",ProductBatchImport.HEADERS)+"\n"+
       "SKU001,Test mouse,Chuột,Logitech,,100,200,1,0,Test,,,1,DEMO,SKU001.jpg,\n");
      try(var prep=ProductBatchImport.prepare(csv)){
        boolean denied=false;
        try{ProductBatchImport.preflightDeclaredPhotos(prep);}catch(java.io.IOException ok){denied=true;}
        check(denied,"reject damaged image before SQL commit");
      }
    }finally{try(var paths=Files.walk(folder)){for(Path f:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
    System.out.println("V4.0 ForecastEvaluation tests PASS "+passed+"/"+passed);
  }
}

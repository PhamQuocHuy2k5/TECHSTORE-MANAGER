package vn.techstore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Read-only view of Python time-series evaluation. Never claims that DEMO is a real forecast. */
public final class ForecastEvaluation {
    private ForecastEvaluation(){}
    public record Metric(String model,String split,double mae,double rmse,double wape,double bias,int observations,String source){}
    public static final Path DEFAULT_REPORT=Path.of("ml","results","metrics.csv");
    public static List<Metric> read(Path path)throws IOException{
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))return List.of();
        if(Files.size(path)>100_000)throw new IOException("Báo cáo ML vượt giới hạn 100 KB");
        List<String> lines=Files.readAllLines(path,StandardCharsets.UTF_8);
        if(lines.isEmpty()||!lines.get(0).equals("model,split,mae,rmse,wape,bias,observations,source"))
            throw new IOException("Định dạng báo cáo ML không hợp lệ");
        List<Metric> rows=new ArrayList<>();
        for(int i=1;i<lines.size();i++){
            if(lines.get(i).isBlank())continue;
            String[] c=lines.get(i).split(",",-1);
            if(c.length!=8||!c[0].matches("[a-zA-Z0-9_-]{1,40}")||!Set.of("validation","test").contains(c[1])
                ||!Set.of("DEMO","REAL_UNVERIFIED").contains(c[7]))throw new IOException("Báo cáo ML có dữ liệu sai ở dòng "+(i+1));
            try{
                double mae=nonnegative(c[2]),rmse=nonnegative(c[3]),wape=c[4].isBlank()?Double.NaN:nonnegative(c[4]),bias=Double.parseDouble(c[5]);
                int n=Integer.parseInt(c[6]);
                if(!Double.isFinite(bias)||n<1||n>100_000_000)throw new NumberFormatException("values out of range");
                rows.add(new Metric(c[0],c[1],mae,rmse,wape,bias,n,c[7]));
            }catch(NumberFormatException ex){throw new IOException("Sai chỉ số ML ở dòng "+(i+1),ex);}
        }
        return List.copyOf(rows);
    }
    private static double nonnegative(String raw){
        double d=Double.parseDouble(raw);
        if(!Double.isFinite(d)||d<0||d>1e12)throw new NumberFormatException("negative/non-finite metric");
        return d;
    }
}

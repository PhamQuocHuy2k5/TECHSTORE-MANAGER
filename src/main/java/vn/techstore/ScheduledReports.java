package vn.techstore;

import java.io.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Explicitly opt-in, restart-safe export of last COMPLETED periods. Can run from Windows Task Scheduler. */
public final class ScheduledReports {
    private ScheduledReports() {}
    public static final String FILE="schedule.properties";
    public static final Path HOME=Path.of(System.getProperty("user.home"),"TechStoreReports");
    private static final Path CONFIG=HOME.resolve(FILE), MARKERS=HOME.resolve("completed.properties");
    private static ScheduledExecutorService executor;
    public record Settings(boolean enabled,LocalTime time,boolean synthetic,Set<PeriodReports.Grain> grains) {
        public Settings { if(grains==null||grains.isEmpty())throw new IllegalArgumentException("Chọn ít nhất một kỳ báo cáo");
            grains=Collections.unmodifiableSet(EnumSet.copyOf(grains)); }
    }
    public record Outcome(List<Path> created,List<String> notices){}
    public static Settings defaults(){return new Settings(false,LocalTime.of(7,0),false,EnumSet.allOf(PeriodReports.Grain.class));}
    public static synchronized Settings load()throws IOException {
        if(!Files.exists(CONFIG))return defaults();
        Properties p=new Properties();try(InputStream in=Files.newInputStream(CONFIG)){p.load(in);}
        EnumSet<PeriodReports.Grain> grains=EnumSet.noneOf(PeriodReports.Grain.class);
        for(String g:p.getProperty("grains","DAY,WEEK,MONTH,QUARTER,YEAR").split(","))try{grains.add(PeriodReports.Grain.valueOf(g.trim()));}catch(IllegalArgumentException ignored){}
        if(grains.isEmpty())grains=EnumSet.allOf(PeriodReports.Grain.class);
        LocalTime time;try{time=LocalTime.parse(p.getProperty("time","07:00"));}catch(Exception e){time=LocalTime.of(7,0);}
        return new Settings(Boolean.parseBoolean(p.getProperty("enabled","false")) && !Boolean.parseBoolean(p.getProperty("synthetic","false")),time,
                false,grains);
    }
    public static synchronized void save(Settings s)throws IOException{
        Files.createDirectories(HOME);
        Properties p=new Properties();p.setProperty("enabled",Boolean.toString(s.enabled));
        p.setProperty("time",s.time.toString());p.setProperty("synthetic",Boolean.toString(s.synthetic));
        p.setProperty("grains",String.join(",",s.grains.stream().map(Enum::name).sorted().toList()));
        atomicProperties(CONFIG,p,"TechStore Manager scheduled report settings");
    }
    private static void atomicProperties(Path dest,Properties p,String title)throws IOException{
        Files.createDirectories(dest.getParent());
        Path temp=Files.createTempFile(dest.getParent(),"techstore-report-",".tmp");
        try{
            try(OutputStream out=Files.newOutputStream(temp)){p.store(out,title);}
            try{Files.move(temp,dest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ignored){Files.move(temp,dest,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
    public static LocalDate lastCompletedPeriod(LocalDate today,PeriodReports.Grain grain){
        return PeriodReports.previous(PeriodReports.start(today,grain),grain);
    }
    public static synchronized void start(){
        if(executor!=null)return;
        executor=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"techstore-scheduled-reports");t.setDaemon(true);return t;});
        executor.scheduleWithFixedDelay(()->{
            try{runDue(LocalDateTime.now());}
            catch(Exception e){System.err.println("[TECHSTORE REPORTS] "+e.getMessage());}
        },30,300,TimeUnit.SECONDS);
    }
    public static synchronized void stop(){if(executor!=null){executor.shutdownNow();executor=null;}}
    public static Outcome runDue(LocalDateTime now)throws Exception {
        Settings s=load();if(!s.enabled||now.toLocalTime().isBefore(s.time()))return new Outcome(List.of(),List.of("Chưa đến lịch hoặc chưa bật."));
        Files.createDirectories(HOME);
        try(FileChannel ch=FileChannel.open(HOME.resolve("report-job.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);
            FileLock ignored=ch.lock()){
            Properties markers=new Properties();if(Files.exists(MARKERS))try(InputStream in=Files.newInputStream(MARKERS)){markers.load(in);}
            List<Path> created=new ArrayList<>();List<String> notes=new ArrayList<>();
            for(PeriodReports.Grain grain:s.grains()){
                LocalDate period=lastCompletedPeriod(now.toLocalDate(),grain);
                String key=grain.name()+"."+(s.synthetic()?"DEMO":"OTHER");
                if(period.toString().equals(markers.getProperty(key)))continue;
                Path file=HOME.resolve("TECHSTORE_"+(s.synthetic()?"DEMO":"OTHER")+"_"+grain.name()+"_"+period+".xlsx");
                try {
                    PeriodReports.Result data=PeriodReports.load(grain,period,s.synthetic());
                    XlsxExport.write(file,PeriodReports.workbook(data),true);
                    markers.setProperty(key,period.toString());
                    atomicProperties(MARKERS,markers,"Last completed report per grain and source");
                    created.add(file);notes.add("Đã tạo "+grain.label+": "+file.getFileName());
                }catch(Exception ex){notes.add("Lỗi kỳ "+grain.label+": "+ex.getMessage());}
            }
            if(created.isEmpty()&&notes.isEmpty())notes.add("Các kỳ đã được xuất trước đó; không tạo file trùng.");
            return new Outcome(List.copyOf(created),List.copyOf(notes));
        }
    }
    public static Path generateNow(PeriodReports.Grain grain,boolean demo)throws Exception{
        Files.createDirectories(HOME);
        LocalDate completed=lastCompletedPeriod(LocalDate.now(),grain);
        PeriodReports.Result r=PeriodReports.load(grain,completed,demo);
        Path output=Files.createTempFile(HOME,"TECHSTORE_MANUAL_"+grain.name()+"_"+completed+"_",".xlsx");
        try{XlsxExport.write(output,PeriodReports.workbook(r),true);return output;}
        catch(Exception e){Files.deleteIfExists(output);throw e;}
    }
    public static int commandLine(){
        try{Outcome result=runDue(LocalDateTime.now());for(String s:result.notices)System.out.println(s);
            return result.notices.stream().anyMatch(s->s.startsWith("Lỗi kỳ"))?2:0;
        }catch(Exception ex){System.err.println("Không thể xuất báo cáo: "+ex.getMessage());return 1;}
    }
}

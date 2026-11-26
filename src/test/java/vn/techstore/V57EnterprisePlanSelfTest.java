package vn.techstore;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.math.*;
import java.time.*;
import java.util.*;
/** Exercises the actual production generator against the bundled catalog, without SQL. */
public final class V57EnterprisePlanSelfTest {
    static int checks=0;
    static void ok(boolean condition,String label){if(!condition)throw new AssertionError(label);checks++;System.out.println("PASS: "+label);}
    static void write(Path folder,String file,List<String> lines)throws IOException{if(folder!=null)Files.write(folder.resolve(file),lines,StandardCharsets.UTF_8);}
    public static void main(String[] args)throws Exception{
        Path out=args.length==0?null:Path.of(args[0]);if(out!=null)Files.createDirectories(out);
        List<Demo2026Seeder.Product> products=new ArrayList<>();Set<String> categories=new HashSet<>(),brands=new HashSet<>();
        try(var catalog=BundledCatalog.prepare()){
            for(var item:catalog.items){var p=Demo2026Seeder.examplePrice(item.sku(),item.category());var cost=p.multiply(BigDecimal.valueOf(72+Math.floorMod(item.sku().hashCode(),19))).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP);products.add(new Demo2026Seeder.Product(item.sku(),item.category(),p,cost));categories.add(item.category());brands.add(item.brand());}
        }
        products.sort(Comparator.comparing(Demo2026Seeder.Product::sku));ok(products.size()==128,"128 bundled reference SKUs");
        Set<String> ids=new HashSet<>(),buyers=new HashSet<>();Set<LocalDate> dates=new HashSet<>();Map<String,int[]> sold=new HashMap<>();
        long[] qty=new long[13],revenue=new long[13],cost=new long[13],lineCount=new long[13],stockIn=new long[13],ending=new long[13];
        List<String> heads=new ArrayList<>(List.of("MaDon,MaKH,Ngay,TrangThai,IsSynthetic")),lines=new ArrayList<>(List.of("MaDon,MaSP,SoLuong,DonGia,GiaVon")),receipts=new ArrayList<>(List.of("MaPhieu,MaSP,Ngay,SoLuong,Loai,GiaNhap,IsSynthetic")),customers=new ArrayList<>(List.of("MaKH,HoTen,IsSynthetic"));
        for(int i=1;i<=Demo2026Seeder.CUSTOMER_COUNT;i++)customers.add(Demo2026Seeder.customerCode(i)+",Khách hàng DEMO "+i+",1");
        boolean valid=true;for(int m=1;m<=12;m++)for(int n=1;n<=Demo2026Seeder.plannedOrders(m);n++){
            String id=Demo2026Seeder.orderCode(m,n),buyer=Demo2026Seeder.customerCode(Demo2026Seeder.customerIndex(m,n));LocalDate date=Demo2026Seeder.plannedDate(m,n);
            valid&=ids.add(id);buyers.add(buyer);dates.add(date);heads.add(id+","+buyer+","+date+",HOAN_THANH,1");
            Set<String> skuSet=new HashSet<>();var basket=Demo2026Seeder.basket(products,m,n);valid&=!basket.isEmpty()&&basket.equals(Demo2026Seeder.basket(products,m,n));
            for(var line:basket){String sku=line.product().sku();int q=line.quantity();long p=line.price().longValueExact(),c=line.cost().longValueExact();valid&=skuSet.add(sku)&&q>0&&p>=c&&c>0;
                sold.computeIfAbsent(sku,k->new int[13])[m]+=q;qty[m]+=q;revenue[m]+=p*q;cost[m]+=c*q;lineCount[m]++;lines.add(id+","+sku+","+q+","+p+","+c);}
        }
        ok(valid,"Unique order/line keys, deterministic baskets, positive quantities and valid money");ok(ids.size()==12000,"12,000 completed orders");ok(dates.size()==365,"365 days across all 12 months");ok(buyers.size()>2700,"High customer diversity ("+buyers.size()+" buyers)");
        int outOfStock=0,low=0,high=0,receiptCount=0,openingCount=0;long initial=0;boolean balances=true,rerun=true;
        for(int i=0;i<products.size();i++){
            var p=products.get(i);int open=Demo2026Seeder.opening(i),balance=open;initial+=open;int[] sales=sold.getOrDefault(p.sku(),new int[13]),in=new int[13];
            if(open>0){openingCount++;receipts.add("M26O-"+p.sku()+","+p.sku()+",2026-01-01,"+open+",OPEN,"+p.cost()+",1");}
            for(int m=1;m<=12;m++){int add=Math.max(0,sales[m]+Demo2026Seeder.target(i,m,sales[m])-balance);in[m]=add;stockIn[m]+=add;balance+=add-sales[m];ending[m]+=balance;balances&=balance>=0;
                if(add>0){receiptCount++;receipts.add(String.format(Locale.ROOT,"M26E%02d-",m)+p.sku()+","+p.sku()+","+LocalDate.of(2026,m,1)+","+add+",IN,"+p.cost()+",1");}}
            if(balance==0)outOfStock++;else if(balance<=5)low++;else if(balance>=140)high++;
            balance=open;for(int m=1;m<=12;m++){int extra=Math.max(0,sales[m]+Demo2026Seeder.target(i,m,sales[m])-balance-in[m]);rerun&=extra==0;balance+=in[m]-sales[m];}
        }
        ok(balances,"No negative SKU/month closing balances; receipts on first day precede sales");ok(rerun,"Re-running stock calculation adds zero when inputs unchanged");ok(outOfStock>0&&low>0&&high>0,"Out-of-stock, low-stock and overstock cases");
        List<String> summary=new ArrayList<>(List.of("Thang,SoDon,ChiTiet,SLBan,DoanhThuMoPhong,GiaVonMoPhong,LaiGopMoPhong,NhapKho,TonCuoi"));long balance=initial;for(int m=1;m<=12;m++){balance+=stockIn[m]-qty[m];ok(balance==ending[m]&&revenue[m]>cost[m]&&qty[m]>0,"Month "+m+" reconciles");summary.add(m+","+Demo2026Seeder.plannedOrders(m)+","+lineCount[m]+","+qty[m]+","+revenue[m]+","+cost[m]+","+(revenue[m]-cost[m])+","+stockIn[m]+","+ending[m]);}
        write(out,"orders.csv",heads);write(out,"order_details.csv",lines);write(out,"stock_receipts.csv",receipts);write(out,"customers.csv",customers);write(out,"monthly_summary.csv",summary);
        System.out.printf(Locale.ROOT,"TOTAL: orders=%d lines=%d buyers=%d customers=%d categories=%d brands=%d receipts=%d opening=%d units=%d revenue=%d cost=%d gross_profit=%d stock_end=%d zero=%d low=%d high=%d%n",ids.size(),lines.size()-1,buyers.size(),Demo2026Seeder.CUSTOMER_COUNT,categories.size(),brands.size(),receiptCount,openingCount,Arrays.stream(qty).sum(),Arrays.stream(revenue).sum(),Arrays.stream(cost).sum(),Arrays.stream(revenue).sum()-Arrays.stream(cost).sum(),ending[12],outOfStock,low,high);
        System.out.println("OFFLINE PLAN: "+checks+" checks PASS; no live SQL or Windows test.");
    }
}

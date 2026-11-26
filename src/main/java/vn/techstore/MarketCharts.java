package vn.techstore;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

/** Four actual-data chart styles rendered by Java2D; no chart library or external data needed. */
public final class MarketCharts extends JPanel {
    public enum Style {LINE,AREA,DONUT,HORIZONTAL,VERTICAL,SURVEY,HEATMAP}
    private static final Color INK=new Color(23,36,58),BLUE=new Color(37,99,235),CYAN=new Color(6,182,212);
    private static final Color[] COLORS={BLUE,CYAN,new Color(16,185,129),new Color(245,158,11),new Color(139,92,246),new Color(244,114,182),new Color(100,116,139)};
    private final Style style;private final String title;private final List<String> labels;private final List<Double> values;
    public MarketCharts(Style style,String title,List<String> labels,List<Double> values){
        this.style=Objects.requireNonNull(style);this.title=title;this.labels=List.copyOf(labels);this.values=List.copyOf(values);
        if(labels.size()!=values.size())throw new IllegalArgumentException("Trục và số liệu không khớp");
        if(values.stream().anyMatch(v->v==null||!Double.isFinite(v)||v<0))throw new IllegalArgumentException("Biểu đồ cần số không âm");
        setOpaque(true);setBackground(Color.WHITE);setPreferredSize(new Dimension(440,280));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,232,241)),BorderFactory.createEmptyBorder(12,14,12,14)));
    }
    private static String shortText(String s,int max){return s.length()<=max?s:s.substring(0,Math.max(1,max-1))+"…";}
    @Override public void paintComponent(Graphics graphics){super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
        try {g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(new Font("SansSerif",Font.BOLD,15));g.setColor(INK);g.drawString(title,15,26);
            if(values.isEmpty()||values.stream().allMatch(v->v==0.0)){
                g.setFont(new Font("SansSerif",Font.PLAIN,12));g.setColor(new Color(102,116,138));
                g.drawString("Chưa có dữ liệu đủ điều kiện để vẽ biểu đồ.",15,65);return;
            }
            switch(style){case LINE->line(g,false);case AREA->line(g,true);case DONUT->donut(g);case VERTICAL->vertical(g);case HEATMAP->heatmap(g);default->horizontal(g);}
        }finally{g.dispose();}
    }
    private void line(Graphics2D g,boolean area){
        int w=getWidth(),h=getHeight(),left=47,right=w-27,top=50,bottom=h-38;
        double max=values.stream().mapToDouble(Double::doubleValue).max().orElse(1);max=Math.max(1,max);
        g.setStroke(new BasicStroke(1f));g.setColor(new Color(226,232,240));
        for(int i=0;i<=4;i++){int y=top+(bottom-top)*i/4;g.drawLine(left,y,right,y);}
        Path2D path=new Path2D.Double();
        for(int i=0;i<values.size();i++){
            double x=left+(right-left)*(values.size()==1?0.5:i/(double)(values.size()-1));
            double y=bottom-values.get(i)/max*(bottom-top);
            if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
            g.setColor(CYAN);g.fill(new Ellipse2D.Double(x-3,y-3,6,6));
            if(i==0||i==values.size()-1||i%Math.max(1,values.size()/5)==0){
                g.setColor(new Color(100,116,139));g.setFont(new Font("SansSerif",Font.PLAIN,10));
                g.drawString(shortText(labels.get(i),9),(int)x-17,bottom+18);
            }
        }
        if(area){
            Path2D shaded=(Path2D)path.clone();shaded.lineTo(right,bottom);shaded.lineTo(left,bottom);shaded.closePath();
            g.setColor(new Color(37,99,235,52));g.fill(shaded);
        }
        g.setColor(BLUE);g.setStroke(new BasicStroke(2.6f));g.draw(path);
    }
    private void donut(Graphics2D g){
        int w=getWidth(),h=getHeight();int d=Math.min(h-75,(w/2)-20),x=20,y=50;d=Math.max(30,d);
        double sum=values.stream().mapToDouble(Double::doubleValue).sum();int start=90,used=0;
        for(int i=0;i<values.size();i++){
            int deg=(i==values.size()-1)?Math.max(0,360-used):Math.max(0,(int)Math.round(360*values.get(i)/sum));
            used+=deg;
            g.setColor(COLORS[i%COLORS.length]);g.fillArc(x,y,d,d,start,-deg);start-=deg;
        }
        g.setColor(Color.WHITE);g.fillOval(x+d/4,y+d/4,d/2,d/2);
        g.setColor(INK);g.setFont(new Font("SansSerif",Font.BOLD,14));g.drawString("100%",x+d/2-18,y+d/2+4);
        int legendX=x+d+15;
        for(int i=0;i<Math.min(labels.size(),8);i++){
            int yy=58+i*24;if(yy>h-12)break;
            g.setColor(COLORS[i%COLORS.length]);g.fillRoundRect(legendX,yy,10,10,3,3);
            g.setColor(INK);g.setFont(new Font("SansSerif",Font.PLAIN,11));
            g.drawString(shortText(labels.get(i),19)+" ("+Math.round(values.get(i)/sum*100)+"%)",legendX+16,yy+10);
        }
    }
    private void vertical(Graphics2D g){
        int w=getWidth(),h=getHeight(),left=32,right=w-25,top=52,bottom=h-43;
        int n=values.size();double max=Math.max(1,values.stream().mapToDouble(Double::doubleValue).max().orElse(1));
        int step=Math.max(1,(right-left)/Math.max(1,n));
        for(int i=0;i<n;i++){
            int width=Math.max(8,step-16);int x=left+i*step+6;
            int height=(int)(values.get(i)/max*(bottom-top));
            g.setColor(COLORS[i%COLORS.length]);g.fillRoundRect(x,bottom-height,width,height,5,5);
            g.setColor(INK);g.setFont(new Font("SansSerif",Font.PLAIN,11));
            g.drawString(shortText(labels.get(i),8),x,bottom+17);
            g.drawString(""+Math.round(values.get(i)),x,bottom-height-8);
        }
    }
    private void heatmap(Graphics2D g){
        List<String> ages=Arrays.asList(MarketIntelligence.AGE_GROUPS);
        Map<String,Double> totals=new HashMap<>();Map<String,Double> lookup=new HashMap<>();
        for(int i=0;i<labels.size();i++){
            String[] parts=labels.get(i).split("\u0001",2);
            if(parts.length<2)continue;
            lookup.put(parts[0]+"|"+parts[1],values.get(i));
            totals.merge(parts[1],values.get(i),Double::sum);
        }
        List<String> cats=totals.keySet().stream().sorted((a,b)->Double.compare(totals.get(b),totals.get(a))).limit(5).toList();
        if(cats.isEmpty())return;
        double max=Math.max(1,values.stream().mapToDouble(Double::doubleValue).max().orElse(1));
        int w=getWidth(),h=getHeight();int left=116,top=61;
        int cellW=Math.max(28,(w-left-20)/4),cellH=Math.max(28,(h-top-21)/Math.max(1,cats.size()));
        g.setFont(new Font("SansSerif",Font.PLAIN,11));
        for(int c=0;c<ages.size();c++){g.setColor(INK);g.drawString(ages.get(c),left+c*cellW+6,top-10);}
        for(int row=0;row<cats.size();row++){
            String cat=cats.get(row);g.setColor(INK);g.drawString(shortText(cat,15),6,top+row*cellH+cellH/2+3);
            for(int col=0;col<ages.size();col++){
                double n=lookup.getOrDefault(ages.get(col)+"|"+cat,0.0);
                int intensity=(int)Math.round(n/max*175);
                g.setColor(new Color(226-intensity/2,237-intensity/2,253-intensity));
                g.fillRoundRect(left+col*cellW,top+row*cellH,Math.max(1,cellW-5),Math.max(1,cellH-5),5,5);
                g.setColor(new Color(30,64,110));g.drawString(n==0?"—":""+Math.round(n),left+col*cellW+10,top+row*cellH+cellH/2+4);
            }
        }
    }
    private void horizontal(Graphics2D g){
        int w=getWidth(),h=getHeight(),n=Math.min(values.size(),7);
        double max=values.stream().mapToDouble(Double::doubleValue).max().orElse(1);max=Math.max(1,max);
        int left=Math.min(152,Math.max(98,w/3)),right=w-50,top=48,step=Math.max(20,(h-top-14)/Math.max(1,n));
        for(int i=0;i<n;i++){
            int y=top+i*step;g.setColor(INK);g.setFont(new Font("SansSerif",Font.PLAIN,11));
            g.drawString(shortText(labels.get(i),20),8,y+13);
            int width=(int)(values.get(i)/max*Math.max(1,right-left));
            g.setColor(COLORS[i%COLORS.length]);g.fillRoundRect(left,y,Math.max(0,width),17,5,5);
            g.setColor(new Color(71,85,105));g.drawString(style==Style.SURVEY?String.format(Locale.ROOT,"%.1f",values.get(i)):String.format(Locale.ROOT,"%,.0f",values.get(i)),left+width+5,y+13);
        }
    }
    public static MarketCharts salesTrend(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();for(var row:r.weeks()){l.add(row.start().toString().substring(5));v.add(row.revenue().doubleValue());}
        return new MarketCharts(Style.LINE,"Xu hướng doanh thu / tuần",l,v);
    }
    public static MarketCharts categoryDonut(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();for(var s:r.categories()){if(s.revenue().signum()>0){l.add(s.label());v.add(s.revenue().doubleValue());}}
        return new MarketCharts(Style.DONUT,"Cơ cấu doanh thu theo danh mục",l,v);
    }
    public static MarketCharts topProducts(MarketIntelligence.Result r){
        List<MarketIntelligence.Product> top=r.products().stream().filter(p->p.sold()>0).sorted(Comparator.comparingLong(MarketIntelligence.Product::sold).reversed()).limit(7).toList();
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();for(var p:top){l.add(p.sku());v.add((double)p.sold());}
        return new MarketCharts(Style.HORIZONTAL,"Top SKU bán chạy (số lượng)",l,v);
    }
    public static MarketCharts ageGroups(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();for(var s:r.ageGroups()){l.add(s.label());v.add((double)s.buyers());}
        return new MarketCharts(Style.VERTICAL,"Khách mua theo tuổi (đã đồng ý, n≥5)",l,v);
    }
    public static MarketCharts salesVolumeArea(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();
        for(var row:r.weeks()){l.add(row.start().toString().substring(5));v.add((double)row.units());}
        return new MarketCharts(Style.AREA,"Sản lượng bán / tuần (area)",l,v);
    }
    public static MarketCharts ageCategoryHeatmap(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();
        for(var s:r.ageCategories()){l.add(s.group()+"\u0001"+s.category());v.add((double)s.buyers());}
        return new MarketCharts(Style.HEATMAP,"Nhu cầu tuổi × danh mục (mẫu ≥5)",l,v);
    }
    public static MarketCharts survey(MarketIntelligence.Result r){
        List<String> l=new ArrayList<>();List<Double> v=new ArrayList<>();for(var s:r.surveys()){l.add(s.category());v.add(s.meanInterest());}
        return new MarketCharts(Style.SURVEY,"Khảo sát tự nguyện: điểm quan tâm (1–5)",l,v);
    }
}

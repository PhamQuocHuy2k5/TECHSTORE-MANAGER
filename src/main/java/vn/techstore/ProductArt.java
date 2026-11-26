package vn.techstore;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Locale;

/**
 * Original, self-contained category artwork for SKUs without licensed model photos.
 * These DRAWINGS are not product photographs and never constitute SKU photo approval.
 * Using Java2D avoids external APIs, broken links and paid icon dependencies.
 */
public final class ProductArt extends JComponent {
    private final String category, brand, kind;
    private final Color tone, bright;

    public ProductArt(String category, String brand) {
        this.category = category == null ? "Phụ kiện" : category.strip();
        this.brand = brand == null ? "TECHSTORE" : brand.strip();
        this.kind = type(this.category);
        tone = switch (kind) {
            case "mouse" -> new Color(87, 90, 218);
            case "keyboard" -> new Color(109, 75, 185);
            case "cpu" -> new Color(54, 113, 221);
            case "headset" -> new Color(187, 74, 138);
            case "ssd", "ram" -> new Color(16, 140, 133);
            case "webcam" -> new Color(195, 110, 38);
            case "gpu" -> new Color(93, 96, 192);
            case "motherboard" -> new Color(24, 123, 119);
            case "monitor" -> new Color(39, 121, 180);
            default -> new Color(45, 111, 218);
        };
        bright = new Color(Math.min(255,tone.getRed()+72), Math.min(255,tone.getGreen()+65), Math.min(255,tone.getBlue()+43));
        setOpaque(false);
        setPreferredSize(new Dimension(320,164));
        setToolTipText("Minh họa đồ họa danh mục " + this.category + " — không phải ảnh sản phẩm " + this.brand);
    }

    static String type(String name) {
        String n = (name == null ? "" : name.strip().toLowerCase(Locale.ROOT));
        if(n.contains("laptop") || n.contains("macbook"))return "laptop";
        if(n.contains("chuột") || n.contains("mouse"))return "mouse";
        if(n.contains("bàn phím") || n.contains("keyboard"))return "keyboard";
        if(n.contains("tai nghe") || n.contains("headset") || n.contains("headphone"))return "headset";
        if(n.contains("webcam") || n.contains("camera"))return "webcam";
        if(n.contains("cpu") || n.contains("vi xử lý") || n.contains("processor"))return "cpu";
        if(n.contains("gpu") || n.contains("đồ họa") || n.contains("vga"))return "gpu";
        if(n.contains("main") || n.contains("bo mạch"))return "motherboard";
        if(n.contains("ram"))return "ram";
        if(n.contains("ssd") || n.contains("ổ cứng"))return "ssd";
        if(n.contains("màn hình") || n.contains("monitor"))return "monitor";
        if(n.equals("pc") || n.contains("máy tính để bàn") || n.contains("case"))return "pc";
        return "accessory";
    }

    @Override protected void paintComponent(Graphics base) {
        if(getWidth()<1 || getHeight()<1) return;
        Graphics2D g=(Graphics2D)base.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(getWidth()/320.0, getHeight()/164.0);
        // Original illustration, different from licensed model photos.
        g.setPaint(new GradientPaint(0,0,new Color(242,247,255),320,164,new Color(226,238,251)));
        g.fill(new RoundRectangle2D.Double(0,0,320,164,16,16));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(180,75), 160f,
                new float[]{0f,1f},new Color[]{new Color(bright.getRed(),bright.getGreen(),bright.getBlue(),70),new Color(255,255,255,0)}));
        g.fillOval(35,-70,290,260);
        g.setColor(new Color(tone.getRed(),tone.getGreen(),tone.getBlue(),17));
        for(int x=12;x<320;x+=20)g.drawLine(x,0,x,164);
        for(int y=12;y<164;y+=20)g.drawLine(0,y,320,y);
        g.setColor(new Color(255,255,255,195));g.fillOval(238,-60,154,155);
        g.setColor(new Color(tone.getRed(),tone.getGreen(),tone.getBlue(),24));g.drawOval(215,-42,170,170);
        g.setColor(tone);g.fillRoundRect(12,12,4,15,4,4);
        g.setFont(new Font("SansSerif",Font.BOLD,11));g.drawString("TECHSTORE  /  " + getShortCategory().toUpperCase(Locale.ROOT),23,23);
        g.setColor(new Color(30,41,59,27));
        g.fill(new Ellipse2D.Double(88,126,175,14));
        Graphics2D dg=(Graphics2D)g.create();
        dg.translate(160,80);
        dg.setStroke(new BasicStroke(2.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        switch(kind) {
            case "laptop" -> laptop(dg);
            case "mouse" -> mouse(dg);
            case "keyboard" -> keyboard(dg);
            case "cpu" -> cpu(dg);
            case "headset" -> headset(dg);
            case "webcam" -> webcam(dg);
            case "ssd" -> ssd(dg);
            case "ram" -> ram(dg);
            case "gpu" -> gpu(dg);
            case "motherboard" -> board(dg);
            case "monitor" -> monitor(dg);
            case "pc" -> pc(dg);
            default -> accessory(dg);
        }
        dg.dispose();
        g.setPaint(new GradientPaint(0,138,new Color(242,247,255,200),0,164,new Color(234,242,252,253)));
        g.fillRect(0,138,320,26);
        g.setFont(new Font("SansSerif",Font.BOLD,9));g.setColor(new Color(84,104,134));
        g.drawString("MINH HỌA DANH MỤC  ·  KHÔNG PHẢI ẢNH MODEL",12,154);
        g.dispose();
    }

    private String getShortCategory(){return category.length()>23?category.substring(0,22)+"…":category;}
    private static void rect(Graphics2D g, int x,int y,int w,int h,int r,Color c){g.setColor(c);g.fillRoundRect(x,y,w,h,r,r);}
    private static void outline(Graphics2D g,int x,int y,int w,int h,int r,Color c){g.setColor(c);g.drawRoundRect(x,y,w,h,r,r);}
    private static void dot(Graphics2D g,int x,int y,int r,Color c){g.setColor(c);g.fillOval(x-r,y-r,r*2,r*2);}
    private void laptop(Graphics2D g){
        rect(g,-79,-57,158,105,14,new Color(22,37,64));
        rect(g,-73,-51,146,93,9,new Color(51,82,151));
        g.setPaint(new GradientPaint(-70,-48,bright,73,42,new Color(19,36,80)));g.fillRoundRect(-70,-48,140,88,8,8);
        g.setColor(new Color(231,247,255,160));g.drawLine(-42,18,36,-34);g.drawLine(-12,30,56,-12);
        dot(g,0,-53,2,new Color(181,204,233));
        g.setColor(new Color(58,71,95));g.fill(new Path2D.Double(){ {moveTo(-80,49);lineTo(80,49);lineTo(96,66);lineTo(-97,66);closePath();} });
        g.setColor(new Color(160,184,212));g.drawLine(-78,51,77,51);
        rect(g,-18,57,36,4,4,new Color(124,149,176));
    }
    private void monitor(Graphics2D g){
        rect(g,-87,-55,174,106,12,new Color(25,39,65));
        rect(g,-81,-49,162,92,6,new Color(36,71,139));
        g.setPaint(new GradientPaint(-80,40,new Color(28,185,221),80,-47,new Color(85,67,193)));g.fillRoundRect(-79,-47,158,87,4,4);
        g.setColor(new Color(236,248,255,160));g.draw(new Arc2D.Double(-105,-103,220,180,200,105,Arc2D.OPEN));
        rect(g,-7,51,14,19,3,new Color(81,95,116));rect(g,-39,70,78,5,5,new Color(71,86,107));
    }
    private void mouse(Graphics2D g){
        Graphics2D q=(Graphics2D)g.create();q.rotate(-0.18);
        q.setPaint(new GradientPaint(-35,-65,new Color(43,55,85),43,63,new Color(17,26,50)));q.fillRoundRect(-38,-62,76,122,69,69);
        q.setColor(new Color(145,174,242));q.setStroke(new BasicStroke(1.5f));q.drawRoundRect(-36,-60,73,118,68,68);
        q.setColor(new Color(80,114,187));q.drawLine(0,-55,0,-9);q.drawLine(-32,-9,32,-9);
        rect(q,-5,-43,10,22,7,new Color(104,225,224));
        q.setColor(new Color(72,151,242,65));q.drawArc(-29,6,57,33,200,130);
        q.dispose();
    }
    private void keyboard(Graphics2D g){
        Graphics2D q=(Graphics2D)g.create();q.rotate(-0.10);
        rect(q,-103,-38,206,83,14,new Color(26,37,62));
        rect(q,-98,-34,196,74,10,new Color(51,63,91));
        for(int row=0;row<4;row++)for(int col=0;col<13;col++){
            int xx=-90+col*14, yy=-26+row*16;
            Color key=(row+col)%7==0?bright:new Color(140,162,195);
            rect(q,xx,yy,11,12,3,key);
        }
        rect(q,-40,29,84,10,3,new Color(135,186,239));
        q.dispose();
    }
    private void cpu(Graphics2D g){
        g.rotate(-0.08);
        for(int x=-60;x<=60;x+=12){g.setColor(new Color(206,161,73));g.fillRoundRect(x,-65,6,16,2,2);g.fillRoundRect(x,49,6,16,2,2);}
        for(int y=-48;y<=48;y+=12){g.setColor(new Color(206,161,73));g.fillRoundRect(-67,y,17,5,2,2);g.fillRoundRect(50,y,17,5,2,2);}
        rect(g,-54,-54,108,108,16,new Color(34,65,100));
        rect(g,-43,-43,86,86,10,new Color(139,175,201));
        rect(g,-37,-37,74,74,7,new Color(219,235,247));
        g.setColor(new Color(50,94,138));g.setFont(new Font("SansSerif",Font.BOLD,17));g.drawString("CPU",-20,4);
        g.setFont(new Font("SansSerif",Font.PLAIN,8));g.drawString("CORE  •  TECH",-28,17);
    }
    private void ram(Graphics2D g){
        g.rotate(-0.23);
        rect(g,-103,-34,206,68,8,new Color(29,88,79));
        g.setColor(new Color(54,169,139));g.drawRoundRect(-103,-34,206,68,8,8);
        for(int i=0;i<8;i++){rect(g,-89+i*22,-20,17,34,4,new Color(31,47,64));g.setColor(new Color(115,143,158));g.drawLine(-85+i*22,-12,-77+i*22,-12);}
        for(int i=0;i<28;i++)rect(g,-92+i*7,34,4,9,1,new Color(222,181,80));
        rect(g,5,33,14,9,1,new Color(245,247,251));
    }
    private void ssd(Graphics2D g){
        g.rotate(-0.13);
        rect(g,-99,-29,198,58,8,new Color(29,61,65));
        rect(g,-96,-26,183,52,5,new Color(22,92,94));
        for(int x=-73;x<61;x+=32)rect(g,x,-17,28,34,4,new Color(23,40,54));
        g.setColor(new Color(79,195,176));g.setStroke(new BasicStroke(1));
        for(int y=-13;y<=14;y+=7)g.drawLine(-90,y,78,y);
        rect(g,86,-21,18,43,3,new Color(209,176,87));
    }
    private void headset(Graphics2D g){
        g.setColor(new Color(32,46,73));g.setStroke(new BasicStroke(17f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(-60,-71,120,138,5,172,Arc2D.OPEN));
        g.setColor(new Color(171,101,182));g.setStroke(new BasicStroke(4f));g.draw(new Arc2D.Double(-60,-71,120,138,5,172,Arc2D.OPEN));
        rect(g,-68,-8,30,65,15,new Color(36,54,78));rect(g,38,-8,30,65,15,new Color(36,54,78));
        rect(g,-61,0,20,46,13,new Color(128,158,211));rect(g,41,0,20,46,13,new Color(128,158,211));
        g.setColor(new Color(46,73,112));g.setStroke(new BasicStroke(5));
        g.draw(new QuadCurve2D.Double(55,39,67,70,29,67));dot(g,27,67,5,bright);
    }
    private void webcam(Graphics2D g){
        rect(g,-73,-39,146,76,38,new Color(27,39,68));
        rect(g,-68,-32,136,63,33,new Color(51,67,102));
        dot(g,0,-2,31,new Color(112,133,182));dot(g,0,-2,25,new Color(24,36,73));
        dot(g,0,-2,19,new Color(41,109,174));dot(g,-8,-11,6,new Color(156,214,248));
        dot(g,54,-7,3,new Color(117,231,181));
        rect(g,-8,38,16,19,4,new Color(45,61,86));rect(g,-41,56,83,7,7,new Color(42,60,85));
    }
    private void gpu(Graphics2D g){
        g.rotate(-0.05);rect(g,-112,-46,224,88,11,new Color(35,42,60));rect(g,-107,-41,214,78,9,new Color(62,75,105));
        for(int x:new int[]{-52,53}){
            dot(g,x,-4,31,new Color(26,35,60));dot(g,x,-4,21,new Color(116,139,198));dot(g,x,-4,7,new Color(29,43,70));
            for(int a=0;a<360;a+=60){double r=Math.toRadians(a);g.setColor(new Color(35,53,89));g.drawLine(x+(int)(r*0+Math.cos(r)*10),-4+(int)(Math.sin(r)*10),x+(int)(Math.cos(r)*26),-4+(int)(Math.sin(r)*26));}
        }
        for(int x=-70;x<=60;x+=7)rect(g,x,42,4,11,2,new Color(221,178,91));
    }
    private void board(Graphics2D g){
        rect(g,-70,-68,140,132,9,new Color(25,89,93));
        rect(g,-51,-45,59,58,7,new Color(123,171,172));rect(g,-43,-37,43,42,5,new Color(206,224,224));
        for(int i=0;i<4;i++)rect(g,23,-51+i*21,13,17,3,new Color(37,55,75));
        for(int i=0;i<3;i++)rect(g,-47+i*30,27,23,15,3,new Color(30,52,65));
        g.setColor(new Color(93,192,178));g.setStroke(new BasicStroke(1.4f));
        for(int x=-65;x<68;x+=17){g.drawLine(x,-58,x,57);}
        for(int y=-57;y<63;y+=22)g.drawLine(-64,y,63,y);
    }
    private void pc(Graphics2D g){
        rect(g,-49,-70,100,144,10,new Color(37,49,73));
        rect(g,-43,-64,88,130,7,new Color(49,69,99));
        dot(g,0,-4,36,new Color(44,91,154));dot(g,0,-4,30,new Color(19,41,79));
        g.setColor(new Color(115,199,240));g.setStroke(new BasicStroke(5));g.drawArc(-23,-26,47,47,20,330);
        dot(g,31,-53,3,new Color(99,226,172));
        rect(g,-39,53,78,7,5,new Color(27,35,58));
    }
    private void accessory(Graphics2D g){
        rect(g,-72,-58,145,116,17,new Color(65,82,119));
        g.setColor(new Color(207,224,249));g.setStroke(new BasicStroke(4));g.drawRoundRect(-64,-51,128,103,12,12);
        dot(g,0,0,37,new Color(30,58,111));
        g.setColor(bright);g.setFont(new Font("SansSerif",Font.BOLD,26));g.drawString("T",-8,10);
    }
}

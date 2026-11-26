package vn.techstore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;

/** Modern Swing design system: painted components work even without FlatLaf installed. */
public final class PremiumUI {
    public static final Color NAV = new Color(15,23,42), NAV_ALT = new Color(30,41,59);
    public static final Color PAGE = new Color(248,250,252), WHITE = Color.WHITE;
    public static final Color INK = new Color(15,23,42), SOFT = new Color(100,116,139);
    public static final Color BLUE = new Color(37,99,235), BLUE2 = new Color(29,78,216);
    public static final Color LINE = new Color(226,232,240), GREEN=new Color(16,185,129);
    private PremiumUI() {}

    public static void configure() {
        Font font = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("defaultFont",font);
        UIManager.put("Button.arc",22);
        UIManager.put("Component.arc",15);
        UIManager.put("TextComponent.arc",15);
        UIManager.put("ScrollBar.width",9);
        UIManager.put("Component.focusWidth",1);
        UIManager.put("TabbedPane.tabHeight",43);
        UIManager.put("TabbedPane.selectedBackground",WHITE);
        UIManager.put("TabbedPane.underlineColor",BLUE);
        UIManager.put("TabbedPane.underlineHeight",3);
        UIManager.put("Table.showHorizontalLines",false);
        UIManager.put("Table.showVerticalLines",false);
        UIManager.put("TableHeader.height",44);
        UIManager.put("TextField.background", WHITE);
        UIManager.put("ComboBox.background", WHITE);
    }

    public static class Surface extends JPanel {
        private Color fill=WHITE;
        private int radius=22;
        public Surface(LayoutManager layout){super(layout);setOpaque(false);}
        public Surface fill(Color c){fill=c;return this;}
        public Surface radius(int r){radius=r;return this;}
        @Override protected void paintComponent(Graphics g){
            Graphics2D q=(Graphics2D)g.create();
            q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            q.setColor(new Color(26,48,88,13));q.fillRoundRect(2,4,w-4,h-5,radius,radius);
            q.setColor(fill);q.fillRoundRect(1,0,w-3,h-5,radius,radius);
            q.setColor(LINE);q.drawRoundRect(1,0,w-3,h-5,radius,radius);
            q.dispose();super.paintComponent(g);
        }
    }

    public static class Action extends JButton {
        private final Color tone;
        private final boolean outline;
        private boolean hovered;
        public Action(String name,Color tone,boolean outline){
            super(name);this.tone=tone;this.outline=outline;
            setContentAreaFilled(false);setOpaque(false);setFocusPainted(false);
            setBorder(new EmptyBorder(11,16,11,16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(new Font("Segoe UI",Font.BOLD,12));
            String icon=actionIcon(name);
            if(icon!=null){setIcon(new Symbol(icon,outline?tone:WHITE,17));setIconTextGap(9);}
            setForeground(outline?tone:WHITE);
            addMouseListener(new java.awt.event.MouseAdapter(){
                @Override public void mouseEntered(java.awt.event.MouseEvent e){hovered=true;repaint();}
                @Override public void mouseExited(java.awt.event.MouseEvent e){hovered=false;repaint();}
            });
        }
        @Override protected void paintComponent(Graphics g){
            Graphics2D q=(Graphics2D)g.create();
            q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth()-1,h=getHeight()-1;
            if(outline){q.setColor(hovered?new Color(233,241,255):WHITE);q.fillRoundRect(0,0,w,h,14,14);
                q.setColor(new Color(208,219,237));q.drawRoundRect(0,0,w,h,14,14);}
            else{Color c=hovered?tone.brighter():tone;
                q.setPaint(new GradientPaint(0,0,c,w,Math.max(h,1),new Color(Math.max(0,c.getRed()-23), Math.max(0,c.getGreen()-24),Math.max(0,c.getBlue()-14))));
                q.fillRoundRect(0,0,w,h,14,14);
            }
            q.dispose();super.paintComponent(g);
        }
    }

    /** Vector icons are drawn locally (no emoji, font or network dependency). */
    static String actionIcon(String label){
        String v=label.toLowerCase(java.util.Locale.ROOT);
        if(v.contains("nhập excel")||v.contains("nạp 128")||v.contains("import"))return "import";
        if(v.contains("excel")||v.contains("csv")||v.contains("xuất"))return "export";
        if(v.contains("ảnh")||v.contains("album")||v.contains("studio"))return "image";
        if(v.contains("thêm")||v.contains("tạo"))return "add";
        if(v.contains("sửa")||v.contains("chỉnh"))return "edit";
        if(v.contains("xóa"))return "delete";
        if(v.contains("mới")||v.contains("lại"))return "refresh";
        if(v.contains("đóng")||v.contains("hủy"))return "close";
        if(v.contains("kiểm tra")||v.contains("nghiệm thu"))return "check";
        if(v.contains("kho"))return "stock";
        if(v.contains("sản phẩm")||v.contains("catalog"))return "products";
        if(v.contains("trợ lý")||v.contains("ai"))return "copilot";
        if(v.contains("báo cáo"))return "reports";
        return "go";
    }

    public static class Nav extends JButton {
        private boolean active,hover;
        public Nav(String name,String key){
            super(name,new Symbol(key,new Color(172,190,219),19));
            setIconTextGap(13);setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI",Font.PLAIN,13));setForeground(new Color(201,217,240));
            setOpaque(false);setContentAreaFilled(false);setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11,16,11,10));
            addMouseListener(new java.awt.event.MouseAdapter(){
                @Override public void mouseEntered(java.awt.event.MouseEvent e){hover=true;repaint();}
                @Override public void mouseExited(java.awt.event.MouseEvent e){hover=false;repaint();}
            });
        }
        public void setActive(boolean value){
            active=value;setForeground(value?WHITE:new Color(201,217,240));
            setFont(new Font("Segoe UI",value?Font.BOLD:Font.PLAIN,13));
            setIcon(new Symbol(getActionCommand(),value?WHITE:new Color(156,184,223),19));
            repaint();
        }
        @Override protected void paintComponent(Graphics g){
            Graphics2D q=(Graphics2D)g.create();
            q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            if(active){q.setPaint(new GradientPaint(0,0,new Color(37,99,235),w,h,new Color(29,78,216)));
                q.fillRoundRect(2,1,w-4,h-2,15,15);
                q.setColor(new Color(170,213,255));q.fillRoundRect(2,10,3,h-20,3,3);
            } else if(hover){q.setColor(new Color(255,255,255,22));q.fillRoundRect(2,1,w-4,h-2,15,15);}
            q.dispose();super.paintComponent(g);
        }
    }

    public static final class Symbol implements Icon {
        private final String kind;private final Color color;private final int size;
        public Symbol(String kind,Color color,int size){this.kind=kind;this.color=color;this.size=size;}
        @Override public int getIconWidth(){return size;}
        @Override public int getIconHeight(){return size;}
        @Override public void paintIcon(Component c,Graphics g,int x,int y){
            Graphics2D p=(Graphics2D)g.create();p.translate(x,y);p.scale(size/24.0,size/24.0);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(color);p.setStroke(new BasicStroke(1.9f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(kind){
                case "dashboard" -> {p.drawRoundRect(3,3,7,7,2,2);p.drawRoundRect(14,3,7,7,2,2);p.drawRoundRect(3,14,7,7,2,2);p.drawRoundRect(14,14,7,7,2,2);}
                case "products" -> {p.drawRoundRect(3,4,18,16,3,3);p.drawLine(3,10,21,10);p.drawLine(10,10,10,20);}
                case "laptop" -> {p.drawRoundRect(4,4,16,12,2,2);p.drawLine(2,20,22,20);p.drawLine(2,20,4,17);p.drawLine(22,20,20,17);}
                case "mouse" -> {p.drawRoundRect(7,2,10,20,10,10);p.drawLine(12,3,12,9);p.drawLine(9,10,15,10);}
                case "ram" -> {p.drawRoundRect(2,6,20,12,2,2);for(int z=5;z<20;z+=5)p.drawRect(z,9,3,5);p.drawLine(7,18,7,21);p.drawLine(17,18,17,21);}
                case "ssd" -> {p.drawRoundRect(2,9,20,7,3,3);p.drawRect(6,11,5,3);p.drawRect(13,11,4,3);p.drawLine(18,9,18,16);}
                case "orders" -> {p.drawRoundRect(5,3,14,18,3,3);p.drawLine(9,9,16,9);p.drawLine(9,13,16,13);p.drawLine(9,17,14,17);}
                case "stock", "stockpro", "receipts" -> {p.drawRect(4,8,16,12);p.drawLine(4,8,8,4);p.drawLine(20,8,16,4);p.drawLine(8,4,16,4);p.drawLine(12,8,12,20);}
                case "ai", "copilot", "ml", "market" -> {p.drawOval(6,6,12,12);p.drawLine(12,2,12,6);p.drawLine(12,18,12,22);p.drawLine(2,12,6,12);p.drawLine(18,12,22,12);p.drawLine(9,12,15,12);p.drawLine(12,9,12,15);}
                case "customers", "suppliers" -> {p.drawOval(8,3,8,8);p.drawArc(4,12,16,10,0,180);}
                case "reports", "schedule" -> {p.drawLine(4,20,20,20);p.drawRect(5,13,3,7);p.drawRect(11,8,3,12);p.drawRect(17,4,3,16);}
                case "categories", "brands" -> {p.drawRoundRect(3,3,8,8,3,3);p.drawRoundRect(13,3,8,8,3,3);p.drawRoundRect(3,13,8,8,3,3);p.drawRoundRect(13,13,8,8,3,3);}
                case "ledger", "readiness" -> {p.drawRoundRect(5,3,14,18,2,2);p.drawLine(9,8,15,8);p.drawLine(9,13,11,15);p.drawLine(11,15,16,10);}
                case "add" -> {p.drawLine(12,4,12,20);p.drawLine(4,12,20,12);}
                case "edit" -> {p.drawLine(5,20,9,19);p.drawLine(9,19,20,8);p.drawLine(20,8,16,4);p.drawLine(16,4,5,15);p.drawLine(5,15,5,20);}
                case "delete" -> {p.drawLine(5,7,19,7);p.drawLine(9,3,15,3);p.drawLine(7,9,8,21);p.drawLine(8,21,16,21);p.drawLine(16,21,17,9);p.drawLine(10,11,10,18);p.drawLine(14,11,14,18);}
                case "refresh" -> {p.drawArc(4,4,16,16,15,290);p.drawLine(19,5,20,11);p.drawLine(20,11,14,10);}
                case "export" -> {p.drawRect(4,4,16,17);p.drawLine(4,9,20,9);p.drawLine(7,13,17,13);p.drawLine(7,17,17,17);}
                case "import" -> {p.drawLine(12,3,12,16);p.drawLine(7,11,12,16);p.drawLine(17,11,12,16);p.drawLine(4,18,4,22);p.drawLine(4,22,20,22);p.drawLine(20,22,20,18);}
                case "image" -> {p.drawRoundRect(2,4,20,16,3,3);p.drawOval(6,7,4,4);p.drawLine(4,18,10,12);p.drawLine(10,12,14,16);p.drawLine(14,16,18,11);p.drawLine(18,11,21,15);}
                case "check" -> {p.drawOval(3,3,18,18);p.drawLine(7,12,11,16);p.drawLine(11,16,18,8);}
                case "close" -> {p.drawLine(6,6,18,18);p.drawLine(6,18,18,6);}
                case "go" -> {p.drawLine(4,12,20,12);p.drawLine(14,6,20,12);p.drawLine(20,12,14,18);}
                default -> {p.drawOval(4,4,16,16);p.drawLine(8,12,16,12);}
            }
            p.dispose();
        }
    }

    public static class Tabs extends JTabbedPane {
        public Tabs(){
            setOpaque(false);setBackground(PAGE);setForeground(INK);
            setFont(new Font("Segoe UI",Font.BOLD,12));
            setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI(){
                @Override protected void installDefaults(){super.installDefaults();
                    tabInsets=new Insets(8,18,8,18);selectedTabPadInsets=new Insets(0,0,0,0);
                    tabAreaInsets=new Insets(2,0,11,0);contentBorderInsets=new Insets(0,0,0,0);
                }
                @Override protected int calculateTabHeight(int tabPlacement,int tabIndex,int fontHeight){return 43;}
                @Override protected void paintTabBackground(Graphics g,int placement,int index,int x,int y,int w,int h,boolean selected){
                    Graphics2D q=(Graphics2D)g.create();
                    q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    q.setColor(selected?WHITE:PAGE);q.fillRoundRect(x+2,y+2,w-5,h-5,12,12);
                    if(selected){q.setColor(BLUE);q.fillRoundRect(x+15,y+h-5,w-30,3,3,3);}
                    q.dispose();
                }
                @Override protected void paintTabBorder(Graphics g,int p,int i,int x,int y,int w,int h,boolean selected){}
                @Override protected void paintContentBorder(Graphics g,int p,int s){}
                @Override protected void paintFocusIndicator(Graphics g,int p,java.awt.Rectangle[] r,int i,java.awt.Rectangle ir,java.awt.Rectangle tr,boolean selected){}
                @Override protected void paintText(Graphics g,int p,Font f,java.awt.FontMetrics metrics,int i,String title,java.awt.Rectangle textRect,boolean selected){
                    g.setFont(new Font("Segoe UI",selected?Font.BOLD:Font.PLAIN,12));
                    g.setColor(selected?BLUE:SOFT);
                    super.paintText(g,p,f,metrics,i,title,textRect,selected);
                }
            });
        }
    }

    public static class Hero extends JPanel {
        private final String headline,description;
        public Hero(String title,String subtitle){headline=title;description=subtitle;
            setOpaque(false);setPreferredSize(new Dimension(700,124));setLayout(new BorderLayout());
        }
        @Override protected void paintComponent(Graphics g){
            Graphics2D q=(Graphics2D)g.create();q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            q.setPaint(new GradientPaint(0,0,new Color(15,23,42),w,h,new Color(30,64,175)));
            q.fillRoundRect(0,0,w-1,h-1,22,22);
            q.setColor(new Color(255,255,255,16));
            for(int i=0;i<7;i++){int xx=w-205+i*25; q.drawOval(xx,15+i*6,85,85);}
            q.setColor(new Color(255,255,255,22));q.fillOval(w-150,-45,245,210);
            q.setColor(new Color(179,220,255));q.setFont(new Font("Segoe UI",Font.BOLD,11));
            q.drawString("TECHSTORE  /  RETAIL OPERATIONS",25,27);
            q.setColor(WHITE);q.setFont(new Font("Segoe UI",Font.BOLD,25));
            q.drawString(headline,25,64);
            q.setColor(new Color(218,232,255));q.setFont(new Font("Segoe UI",Font.PLAIN,12));
            q.drawString(description,26,89);
            q.setColor(new Color(37,204,152));q.fillOval(26,101,7,7);
            q.setColor(new Color(218,241,235));q.setFont(new Font("Segoe UI",Font.BOLD,10));
            q.drawString("SQL SERVER",40,109);
            q.dispose();
        }
    }
}

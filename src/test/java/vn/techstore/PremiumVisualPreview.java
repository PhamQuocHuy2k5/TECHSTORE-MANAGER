package vn.techstore;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;

/** OFFLINE visual QA only: zero-value dashboard, no SQL mutations and no fabricated transactions. */
public final class PremiumVisualPreview {
    public static void main(String[] args) throws Exception {
        PremiumUI.configure();
        final Main[] app=new Main[1];
        SwingUtilities.invokeAndWait(()->{
            try {
                Main frame=new Main();
                Field seq=Main.class.getDeclaredField("navigationSequence");seq.setAccessible(true);
                seq.setInt(frame,seq.getInt(frame)+1);
                Field field=Main.class.getDeclaredField("body");field.setAccessible(true);
                JPanel canvas=(JPanel)field.get(frame);canvas.removeAll();
                Class<?> type=Class.forName("vn.techstore.Main$PageData");
                Constructor<?> ctor=type.getDeclaredConstructor();ctor.setAccessible(true);
                Object data=ctor.newInstance();
                Field year=type.getDeclaredField("year");year.setAccessible(true);year.setInt(data,2026);
                Method dashboard=Main.class.getDeclaredMethod("dashboard",type);dashboard.setAccessible(true);
                dashboard.invoke(frame,data);
                Field status=Main.class.getDeclaredField("connection");status.setAccessible(true);
                JLabel connection=(JLabel)status.get(frame);
                connection.setText("OFFLINE / giao dien danh gia • khong co SQL Server");
                connection.setForeground(new Color(190,100,20));
                frame.setSize(1440,870);frame.setLocation(10,10);frame.setVisible(true);
                canvas.revalidate();canvas.repaint();app[0]=frame;
            } catch(Exception ex){throw new RuntimeException(ex);}
        });
        Thread.sleep(1100);
        Robot robot=new Robot();
        Rectangle bounds=new Rectangle(10,10,1440,870);
        BufferedImage image=robot.createScreenCapture(bounds);
        Path path=Path.of(args.length>0?args[0]:"premium-preview.png");
        ImageIO.write(image,"png",path.toFile());
        System.out.println("PREVIEW_ONLY " + path.toAbsolutePath());
        SwingUtilities.invokeAndWait(()->app[0].dispose());
        System.exit(0);
    }
}

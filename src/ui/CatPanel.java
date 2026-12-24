package ui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// Tezgâhın sol altındaki etkileşimli kedi paneli (hatalı pizzaları kediye vermek için)
public class CatPanel extends JPanel{
    // Kediye tıklandığında GameFrame'e haber veren arayüz
    public interface CatClickListener {
        void onCatClicked();
    }

    private CatClickListener catClickListener;
    private boolean happy = false;
    private Timer happyTimer; // Beslendikten sonra mutlu ifadeyi 1.8 sn tutar
    private int tailOffset = 0; // Kuyruk sallama açısı farkı
    private boolean tailRight = true;
    private Timer idleTimer; // Kuyruğu sürekli sallayan zamanlayıcı

    public CatPanel() {
        setPreferredSize(new Dimension(180, 150));
        setOpaque(false); // Arka planı şeffaf (ahşap tezgâh görünsün diye)
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 450 ms'de bir kuyruğu sağa sola hareket ettirip yeniden çizer
        idleTimer = new Timer(450, e -> {
            tailOffset = tailRight ? 8 : -8;
            tailRight = !tailRight;
            repaint();
        });
        idleTimer.start();

        // Kediye tıklandığında bağlı listener'ı tetikler
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (catClickListener != null) {
                    catClickListener.onCatClicked();
                }
            }
        });
    }

    // Kedi beslendiğinde 1.8 saniyeliğine mutlu moda geçirir
    public void feed() {
        happy = true;
        if (happyTimer != null) {
            happyTimer.stop();
        }
        happyTimer = new Timer(1800, e -> {
            happy = false;
            repaint();
        });
        happyTimer.setRepeats(false);
        happyTimer.start();
        repaint();
    }

    public void setCatClickListener(CatClickListener listener) {
        this.catClickListener = listener;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth() / 2;
        int cy = getHeight() - 55;

        // Kuyruk (tailOffset değerine göre sallanır)
        g2.setColor(new Color(235, 165, 85));
        g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx + 22, cy - 10, 32, 36, -60, 160 + tailOffset);

        // Gövde ve kafa
        g2.setColor(new Color(240, 175, 95));
        g2.fillOval(cx - 32, cy - 22, 64, 54);

        g2.fillOval(cx - 26, cy - 58, 52, 46);

        // Dış kulaklar
        Polygon leftEar = new Polygon(
                new int[]{cx - 24, cx - 18, cx - 6},
                new int[]{cy - 44, cy - 72, cy - 52},
                3
        );
        Polygon rightEar = new Polygon(
                new int[]{cx + 24, cx + 18, cx + 6},
                new int[]{cy - 44, cy - 72, cy - 52},
                3
        );
        g2.fill(leftEar);
        g2.fill(rightEar);

        // İç kulak pembe kısımları
        g2.setColor(new Color(255, 185, 195));
        Polygon innerLeft = new Polygon(
                new int[]{cx - 20, cx - 17, cx - 10},
                new int[]{cy - 48, cy - 64, cy - 53},
                3
        );
        Polygon innerRight = new Polygon(
                new int[]{cx + 20, cx + 17, cx + 10},
                new int[]{cy - 48, cy - 64, cy - 53},
                3
        );
        g2.fill(innerLeft);
        g2.fill(innerRight);

        // Gözler (mutluyken gülümseyen yay, normalde yuvarlak nokta)
        g2.setColor(new Color(45, 35, 30));
        if (happy) {
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawArc(cx - 16, cy - 42, 10, 8, 0, 180);
            g2.drawArc(cx + 6, cy - 42, 10, 8, 0, 180);
        } else {
            g2.fillOval(cx - 14, cy - 42, 7, 7);
            g2.fillOval(cx + 7, cy - 42, 7, 7);
        }

        // Burun
        g2.setColor(new Color(230, 120, 130));
        g2.fillOval(cx - 4, cy - 33, 8, 6);

        // Üstteki konuşma/bilgi balonu
        if (happy) {
            g2.setColor(new Color(255, 255, 255, 230));
            g2.fillRoundRect(cx - 55, cy - 105, 110, 26, 12, 12);
            g2.setColor(new Color(180, 40, 50));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Meow! Yummy!", cx - 44, cy - 88);
        } else {
            g2.setColor(new Color(255, 250, 235, 210));
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("Feed Me!", cx - 24, cy - 80);
        }

        g2.dispose();
    }
}
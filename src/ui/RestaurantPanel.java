package ui;

import java.awt.BasicStroke;
import javax.swing.*;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;//test için
import java.util.Map;//test için
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import model.Customer;
import model.Ingredient;
import model.Order;
import model.Pizza;//test için

public class RestaurantPanel extends JPanel {

    private static final Color WALL_COLOR = new Color(248, 242, 232);
    private static final Color COUNTER_COLOR = new Color(122, 74, 42);
    private static final Color COUNTER_LINE = new Color(88, 50, 26);
    private static final Color CARD_COLOR = new Color(255, 253, 249);
    private static final Color CARD_BORDER = new Color(185, 52, 42);
    private static final Color SCORE_BG = new Color(28, 58, 42);
    private static final Color SCORE_BORDER = new Color(235, 190, 75);
    private static final Color SCORE_GOLD = new Color(255, 224, 120);
    private static final Color TEXT_DARK = new Color(38, 28, 24);
    private static final Color ACCENT_GREEN = new Color(42, 157, 78);
    private static final Color ACCENT_ORANGE = new Color(224, 125, 25);
    private static final Color ACCENT_RED = new Color(205, 38, 52);

    private JLabel customerLabel;
    private JLabel scoreLabel;
    private JProgressBar patienceBar;
    private JTextArea orderTextArea;
    private boolean hasActiveCustomer = false;
    private int patiencePct = 0;

    //zil
    private int bellCenterX = 655;
    private int bellCenterY = 258;
    private int bellRadius = 24;
    private boolean bellRinging = false;
    private Timer bellResetTimer;

    public RestaurantPanel() {
        setLayout(null);//dezavantajı, farklı ekran boyutlarında yeniden düzenleme gerektiriyor(DÜZELTİLECEK)
        setPreferredSize(new Dimension(780, 310));
        setOpaque(false);

        initComponents();
        layoutComponents();
        initBellTimer();
        initBellClickInteraction();
    }

    private void initComponents() {
        customerLabel = new JLabel("Waiting for a customer...");
        customerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        customerLabel.setForeground(new Color(155, 32, 32));

        scoreLabel = new JLabel("Score:0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        scoreLabel.setForeground(SCORE_GOLD);
        setOpaque(true);
        scoreLabel.setBackground(SCORE_BG);
       
        scoreLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(SCORE_BORDER, 2, true), new EmptyBorder(6, 14, 6, 14)
        ));

        patienceBar = new JProgressBar(0, 100);
        patienceBar.setValue(100);
        patienceBar.setStringPainted(true);
        patienceBar.setFont(new Font("SansSerif", Font.BOLD, 12));
        patienceBar.setForeground(ACCENT_GREEN);
        patienceBar.setBackground(new Color(45, 36, 32));
        patienceBar.setBorder(BorderFactory.createLineBorder(new Color(95, 75, 65), 1));

        orderTextArea = new JTextArea();
        orderTextArea.setEditable(false);
        orderTextArea.setFocusable(false);
        orderTextArea.setOpaque(false);
        orderTextArea.setForeground(TEXT_DARK);
        orderTextArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        orderTextArea.setBorder(new EmptyBorder(4, 6, 4, 6));
    }

    private void layoutComponents() {
        customerLabel.setBounds(24, 14, 240, 24);
        patienceBar.setBounds(24, 206, 160, 24);

        orderTextArea.setBounds(218, 82, 255, 175);

        //scoreLabel.setBounds(555, 18, 195, 44);

        add(customerLabel);
        add(patienceBar);
        add(orderTextArea);
        //add(scoreLabel);
    }

    private void initBellTimer() {
        bellResetTimer = new Timer(550, e -> {
            bellRinging = false;
            bellResetTimer.stop();
            repaint();
        });
        bellResetTimer.setRepeats(false);
    }

    private void initBellClickInteraction() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                double dist = Math.hypot(e.getX() - bellCenterX, e.getY() - bellCenterY);
                if (dist <= bellRadius + 10) {
                    ringBell();
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                double dist = Math.hypot(e.getX() - bellCenterX, e.getY() - bellCenterY);
                if (dist <= bellRadius + 10) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        });
    }

    public void ringBell() {
        Toolkit.getDefaultToolkit().beep();
        bellRinging = true;
        if (bellResetTimer.isRunning()) {
            bellResetTimer.restart();
        } else {
            bellResetTimer.start();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        int counterY = (int) (h * 0.78);
        
        //zil konumu:
        bellCenterX = Math.max(620, w - 120);
        bellCenterY = counterY + 14;
        
        //drawRestaurantBackdrop(g2, w, h, counterY);
        //drawFestiveDecor(g2, w);
        //drawWallPainting(g2, 555, 76, 195, 116);
        drawCustomerCharacter(g2, 104, 126);
        drawSpeechBubble(g2, 204, 48, 275, 220);
        drawCounterBell(g2, bellCenterX, bellCenterY);
        
        g2.dispose();
    }

    private void drawRestaurantBackdrop(Graphics2D g2, int w, int h, int counterY) {//duvar ve tezgah
        // Üst duvar
        g2.setColor(WALL_COLOR);
        g2.fillRect(0, 0, w, counterY);

        // Alt tezgâh
        g2.setColor(COUNTER_COLOR);
        g2.fillRect(0, counterY, w, h - counterY);

        g2.setColor(new Color(152, 96, 56));
        g2.fillRect(0, counterY, w, 7);

        g2.setColor(COUNTER_LINE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(0, counterY, w, counterY);
    }

    private void drawFestiveDecor(Graphics2D g2, int w) {
        // Üst kenarda ince yılbaşı ipi ve küçük süsler
        g2.setColor(new Color(42, 110, 72));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(0, 6, w, 6);

        int[] bulbX = {45, 135, 225, 315, 405, 495, 640, 730};
        Color[] bulbColors = {
            new Color(214, 40, 57),
            new Color(247, 181, 0),
            new Color(42, 157, 78),
            new Color(214, 40, 57),
            new Color(247, 181, 0),
            new Color(42, 157, 78),
            new Color(214, 40, 57),
            new Color(247, 181, 0)
        };

        for (int i = 0; i < bulbX.length; i++) {
            int bx = bulbX[i];
            g2.setColor(bulbColors[i % bulbColors.length]);
            g2.fillOval(bx - 5, 6, 10, 12);
            g2.setColor(new Color(255, 255, 255, 140));
            g2.fillOval(bx - 3, 8, 3, 4);
        }

        // kar taneleri:
        g2.setColor(new Color(190, 212, 230, 150));
        int[][] flakes = {
            {36, 68, 5}, {178, 56, 4}, {365, 28, 5},
            {520, 95, 4}, {585, 115, 6}, {725, 125, 5}, {675, 175, 4}
        };
        for (int[] f : flakes) {
            g2.fillOval(f[0], f[1], f[2], f[2]);
        }
    }
    
     // Duvara asılı yılbaşı ve pizza temalı küçük tablo:
     
    private void drawWallPainting(Graphics2D g2, int x, int y, int w, int h) {
        // Askı ipi ve çivi
        g2.setColor(new Color(95, 70, 50));
        g2.setStroke(new BasicStroke(1.6f));
        int midX = x + w / 2;
        g2.drawLine(midX, y - 10, x + 22, y);
        g2.drawLine(midX, y - 10, x + w - 22, y);
        g2.setColor(new Color(70, 55, 45));
        g2.fillOval(midX - 3, y - 12, 6, 6);

        // Dış ahşap/altın çerçeve
        g2.setColor(new Color(108, 66, 36));
        g2.fillRoundRect(x, y, w, h, 8, 8);
        g2.setColor(SCORE_BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, w, h, 8, 8);

        // İç paspartu ve kış gecesi tablo alanı
        int innerX = x + 8;
        int innerY = y + 8;
        int innerW = w - 16;
        int innerH = h - 16;

        g2.setColor(new Color(28, 46, 74));
        g2.fillRect(innerX, innerY, innerW, innerH);

        // Alt kar zemini
        int snowY = innerY + innerH - 22;
        g2.setColor(new Color(238, 245, 250));
        g2.fillRect(innerX, snowY, innerW, 22);

        // Tablo içindeki minik çam ağacı
        int treeX = innerX + 46;
        int treeBaseY = snowY;
        g2.setColor(new Color(92, 58, 33));
        g2.fillRect(treeX - 4, treeBaseY - 9, 8, 9);

        g2.setColor(new Color(38, 138, 76));
        g2.fill(new Polygon(
                new int[]{treeX - 20, treeX + 20, treeX},
                new int[]{treeBaseY - 9, treeBaseY - 9, treeBaseY - 28},
                3
        ));
        g2.fill(new Polygon(
                new int[]{treeX - 15, treeX + 15, treeX},
                new int[]{treeBaseY - 22, treeBaseY - 22, treeBaseY - 40},
                3
        ));

        // Ağaç tepesinde yıldız
        g2.setColor(SCORE_GOLD);
        g2.fillOval(treeX - 4, treeBaseY - 46, 8, 8);

        // Tablo alt yazısı
        g2.setColor(new Color(255, 232, 165));
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("2027 PIZZA NIGHT", innerX + 10, innerY + 14);
    }

    private void drawCustomerCharacter(Graphics2D g2, int cx, int cy) {

        if (!hasActiveCustomer) {
            g2.setColor(new Color(205, 195, 180));
            g2.fillOval(cx - 32, cy - 32, 64, 64);
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2.drawString("?", cx - 5, cy + 7);
            return;
        }

        // Gövde
        g2.setColor(new Color(38, 122, 74));
        g2.fillRoundRect(cx - 34, cy + 16, 68, 56, 22, 22);

        // Kazak yakasında kırmızı yılbaşı detayı
        g2.setColor(new Color(205, 38, 52));
        g2.fillRoundRect(cx - 14, cy + 20, 28, 7, 4, 4);

        // yüz
        g2.setColor(new Color(246, 208, 172));
        g2.fillOval(cx - 25, cy - 32, 50, 50);

        // Yılbaşı şapkası
        Polygon hat = new Polygon(
                new int[]{cx - 25, cx + 25, cx + 8},
                new int[]{cy - 28, cy - 28, cy - 58},
                3
        );

        g2.setColor(new Color(205, 38, 52));
        g2.fill(hat);

        //şapkada ponpon kenar bandı
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(cx - 27, cy - 32, 54, 8, 6, 6);
        g2.fillOval(cx + 3, cy - 64, 12, 12);

        // Gözler
        g2.setColor(TEXT_DARK);
        g2.fillOval(cx - 10, cy - 13, 5, 5);
        g2.fillOval(cx + 6, cy - 13, 5, 5);

        // Sabır durumuna göre ifade değişimi
        g2.setStroke(new BasicStroke(2.2f));
        if (patiencePct >= 60) {
            g2.drawArc(cx - 9, cy - 6, 18, 12, 200, 140);
        } else if (patiencePct >= 30) {
            g2.drawLine(cx - 8, cy + 3, cx + 8, cy + 3);
        } else {
            g2.drawArc(cx - 9, cy + 2, 18, 12, 20, 140);
        }
    }

    private void drawSpeechBubble(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(CARD_COLOR);
        g2.fillRoundRect(x, y, w, h, 16, 16);

        // Sol tarafa bakan konuşma oku
        Polygon pointer = new Polygon(
                new int[]{x, x - 14, x},
                new int[]{y + 52, y + 62, y + 72},
                3
        );
        g2.fill(pointer);

        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, w, h, 16, 16);
        g2.drawPolygon(pointer);

        g2.setColor(new Color(185, 38, 42));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString(hasActiveCustomer ? "CUSTOMER ORDER" : "NO ACTIVE ORDER", x + 14, y + 24);
    }
    private void drawCounterBell(Graphics2D g2, int cx, int cy) {
        int shakeOffset = bellRinging ? 2 : 0;
        int x = cx + shakeOffset;

        // Çınlıyorsa dış parlama halkası
        if (bellRinging) {
            g2.setColor(new Color(255, 224, 102, 130));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x - 32, cy - 22, 64, 34);

            g2.setColor(SCORE_GOLD);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("DING!", x - 14, cy - 26);
        }

        // Alt metal taban
        g2.setColor(new Color(45, 35, 30));
        g2.fillRoundRect(x - 24, cy + 4, 48, 8, 5, 5);

        // Pirinç/altın kubbe
        RadialGradientPaint brassGrad = new RadialGradientPaint(
                x - 6, cy - 10, 22,
                new float[]{0.0f, 0.7f, 1.0f},
                new Color[]{new Color(255, 236, 153), new Color(218, 165, 32), new Color(153, 101, 21)}
        );
        g2.setPaint(brassGrad);
        g2.fillArc(x - 20, cy - 14, 40, 36, 0, 180);

        // Tepe düğmesi
        g2.setColor(new Color(245, 210, 95));
        g2.fillOval(x - 4, cy - 18, 8, 6);

        // Etiket
        g2.setColor(new Color(255, 243, 214));
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("BELL", x - 11, cy + 23);
    }

    public void updateOrderView(Order order) {
        if (order == null) {
            hasActiveCustomer = false;
            patiencePct = 0;
            customerLabel.setText("Waiting for a customer...");
            patienceBar.setMaximum(100);
            patienceBar.setValue(0);
            patienceBar.setString("0%");
            patienceBar.setForeground(ACCENT_RED);
            orderTextArea.setText("");
            repaint();
            return;
        }
        Customer customer = order.getCustomer();
        hasActiveCustomer = true;
        patiencePct = customer.getPatiencePercentage();

        customerLabel.setText(customer.getName());

        patienceBar.setMaximum(customer.getMaxPatience());
        patienceBar.setValue(customer.getCurrentPatience());
        patienceBar.setString("Patience: " + patiencePct + "%");

        if (patiencePct >= 60) {
            patienceBar.setForeground(ACCENT_GREEN);
        } else if (patiencePct >= 30) {
            patienceBar.setForeground(ACCENT_ORANGE);
        } else {
            patienceBar.setForeground(ACCENT_RED);
        }

//        StringBuilder sb = new StringBuilder();
//        sb.append("target cooking level: ").append(order.getTargetBakeStatus().getLabel()).append("\n");
//        sb.append("Required Ingredients:\n");
//
//        for (Map.Entry<Ingredient, Integer> entry : order.getRequiredIngredients().entrySet()) {
//            sb.append("- ").append(entry.getKey().getDisplayName())
//                    .append(" x").append(entry.getValue()).append("\n");
//        }
//        orderTextArea.setText(sb.toString());
        orderTextArea.setText(order.getOrderSummary());
        repaint();
    }

    public void updateScore(int score) {
        scoreLabel.setText("Score:" + score);
    }

    public static void main(String[] args) {
     SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - RestaurantPanel (New Year + Bell)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            RestaurantPanel panel = new RestaurantPanel();
            Customer sampleCustomer = new Customer("Müşteri #1", 40);
            sampleCustomer.decreasePatience(10);

            Map<Ingredient, Integer> req = new EnumMap<>(Ingredient.class);
            req.put(Ingredient.TOMATO_SAUCE, 1);
            req.put(Ingredient.CHEESE, 1);
            req.put(Ingredient.PEPPERONI, 2);

            Order sampleOrder = new Order(sampleCustomer, req, Pizza.BakeStatus.IDEAL);
            panel.updateOrderView(sampleOrder);
            panel.updateScore(120);

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
/*
1.hafta:
Aktif müşteriyi, sabır çubuğunu (JProgressBar), istenen pişme ve malzeme listesini (JTextArea) ve teslim butonunu (JButton) barındıran JPanel bileşenini kurdum
BorderLayout ile üstte müşteri/sabır (topPanel), ortada sipariş metni, altta Deliver the order butonu yerleştirildi
updateOrderView(order)->sipariş null ise ekranı temizler;doluysa sabır çubuğu sınır/değerini günceller ve StringBuilder ile malzeme satırlarını ekrana basar.
getServeButton()->butonu dışarı açarak GameManager'a bağlanmayı sağlar
2.hafta:
Renk değerlerini sınıf başında private static final Color olarak yazdım renkleri tek yerden yönetmek için. Sabır yüzdesine göre ilerleme çubuğunun rengi yeşil, turuncu ve kırmızıya dönüyo oyuncuya görsel uyarı veriyo.
Sonradan siparişin pişme seviyesini ve malzeme listesini metne çevirme işini Order sınıfının kendi sorumluluğu yaptım burda saedece görüntüleme olacak
Anlık puan göstegesi ekledim -> Oyuncu sipariş üzerinde çalışırken sağ üstte o anki puanını görebilir ->scoreLabel ve updateScore metodu eklendi
serveButton görevi OvanPanel sorumluluğuna bırakıldı ve silindş(çift aksiyon riski doğurmamak için)
DEĞİŞİKLİKLER:
BG_COLOR ile tek bir panel yapmıştım krem renginde.Onun yerine WALL_COLOR ve COUNTER_COLOR ekledim(üstte duvar altta tezgah yapabilmek için)
COUNTER_LINE: Duvar ile tezgâhın birleştiği yatay çizgi için.
CARD_COLOR: Siparişin yazıldığı konuşma balonunun içi için.
Yeni eklenen çizimlerin yerleşimleri için setLayout(null) ve setBounds kullandım 
Paintcomponent eklendi
hasActiveCustomer ve patiencePct eklendi
YILBAŞI teması için görseller güncellendi(kar taneleri,yılbaşı şapkası,ışıklar,zil,tablo)
*/
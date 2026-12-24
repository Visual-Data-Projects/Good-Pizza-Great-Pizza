package ui;

import javax.swing.*;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import manager.ScoreManager;

// Tur, gün ve 5 günlük vardiya sonu istatistiklerini/raporunu gösteren sonuç ekranı
public class ResultPanel extends JPanel {
    
    private static final Color BG_COLOR = new Color(248, 242, 232);
    private static final Color STATS_BG = new Color(255, 253, 249);
    private static final Color BORDER_FESTIVE = new Color(185, 52, 42);
    private static final Color TEXT_DARK = new Color(38, 28, 24);
    private static final Color TEXT_CRIMSON = new Color(165, 32, 38);
    private static final Color TEXT_GREEN = new Color(34, 139, 68);
    private static final Color TEXT_RED = new Color(185, 38, 42);
    private static final Color BUTTON_BG = new Color(38, 122, 74);
    private static final Color BUTTON_BORDER = new Color(235, 190, 75);
    
    private JLabel titleLabel;
    private JLabel rankLabel;
    private int earnedStars = 1; // Puana göre madalya üzerindeki yıldız sayısı (1-3)
    private JLabel scoreLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JTextArea reportArea; // 5 günlük detaylı özet metni
    private JScrollPane reportScrollPane;
    private JButton restartButton;

    public ResultPanel() {
        setLayout(new BorderLayout(16,16));
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(560 ,435)); //////////////////////////
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_FESTIVE,3,true),new EmptyBorder(24, 34, 24, 34)));
        
         initComponents();
         layoutComponents();
    }

    // Etiketleri, istatistik alanını, rapor kutusunu ve devam/yeniden başlat butonunu oluşturur
    private void initComponents() {
        titleLabel = new JLabel("New Year Shift Complete!", SwingConstants.CENTER);
        titleLabel.setForeground(TEXT_CRIMSON);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        
        rankLabel = new JLabel("Rank: Kitchen Trainee", SwingConstants.CENTER);
        rankLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        rankLabel.setForeground(new Color(145, 92, 14));
        rankLabel.setOpaque(true);
        rankLabel.setBackground(new Color(255, 240, 180));
        rankLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_BORDER, 1, true),
                new EmptyBorder(4, 14, 4, 14)
        ));

        Font statFont = new Font("SansSerif", Font.BOLD, 16);

        scoreLabel = new JLabel("Total Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        scoreLabel.setForeground(TEXT_DARK);

        correctLabel = new JLabel("Correct Orders: 0", SwingConstants.CENTER);
        correctLabel.setFont(statFont);
        correctLabel.setForeground(TEXT_GREEN);

        wrongLabel = new JLabel("Incorrect / Missed Orders: 0", SwingConstants.CENTER);
        wrongLabel.setFont(statFont);
        wrongLabel.setForeground(TEXT_RED);

        reportArea = new JTextArea(8, 36);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setBackground(STATS_BG);
        reportArea.setForeground(TEXT_DARK);
        reportArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        // 5 günlük rapor uzayabileceği için kaydırma çubuğu (JScrollPane) içinde tutulur
        reportScrollPane = new JScrollPane(reportArea);
        reportScrollPane.setBorder(BorderFactory.createLineBorder(new Color(215, 175, 125), 2, true));
        reportScrollPane.setPreferredSize(new Dimension(460, 170));
        reportScrollPane.setVisible(false);

        restartButton = new JButton("Play Again");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        restartButton.setBackground(BUTTON_BG);
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        restartButton.setPreferredSize(new Dimension(220, 44)); //////////////
        restartButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_BORDER, 2, true),
                new EmptyBorder(10, 18, 10, 18)
        ));
    }

    // Oluşturulan bileşenleri üst, orta ve alt bölgelere yerleştirir
    private void layoutComponents() {
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        statsPanel.setBackground(STATS_BG);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 175, 125), 2, true),
                new EmptyBorder(16, 16, 16, 16)
        ));

        statsPanel.add(scoreLabel);
        statsPanel.add(correctLabel);
        statsPanel.add(wrongLabel);

        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setOpaque(false);
        centerContainer.add(statsPanel);
        centerContainer.add(Box.createVerticalStrut(10));
        centerContainer.add(reportScrollPane);

        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setOpaque(false);

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rankLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        northPanel.add(Box.createVerticalStrut(54)); // Üstteki yıldızlı altın madalya çizimi için boşluk
        northPanel.add(titleLabel);
        northPanel.add(Box.createVerticalStrut(8));
        northPanel.add(rankLabel);

        add(northPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
        JPanel southPanel = new JPanel(); ///////////////
        southPanel.setOpaque(false);
        southPanel.add(restartButton);
        add(southPanel, BorderLayout.SOUTH);
    }
    
    // Yılbaşı süs ışıklarını, kar tanelerini, madalyayı, kardan adamı ve hediye kutularını çizer
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        
        MenuPanel.drawStringLights(g2, w, true);

        drawSnowflakes(g2, w, h);
        // Sol üst köşede küçük kardanadam
        
        drawGoldMedal(g2, w / 2, 52, earnedStars);
        
        drawSnowman(g2, 46, 52, 0.72f);
        // Sağ üstte ve alt köşelerde hediye kutuları
        drawGiftBox(g2, w - 68, 22, 34, 30, new Color(205, 38, 52), new Color(255, 215, 90));
        drawGiftBox(g2, 24, h - 78, 30, 26, new Color(38, 122, 74), new Color(255, 225, 120));
        drawGiftBox(g2, w - 64, h - 82, 36, 30, new Color(46, 94, 158), new Color(245, 195, 75));

        g2.dispose();
    }

    private void drawSnowflakes(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(180, 206, 228, 145));
        int[][] dots = {
            {95, 24, 5}, {165, 42, 4}, {375, 22, 5}, {445, 46, 4},
            {78, 175, 5}, {w - 92, 165, 5}, {120, h - 22, 4}, {w - 135, h - 20, 5}
        };
        for (int[] d : dots) {
            g2.fillOval(d[0], d[1], d[2], d[2]);
        }
    }

    private void drawSnowman(Graphics2D g2, int cx, int cy, float scale) {
        g2.translate(cx, cy);
        g2.scale(scale, scale);

        // Alt ve üst gövde
        g2.setColor(Color.WHITE);
        g2.fillOval(-22, 4, 44, 40);
        g2.fillOval(-15, -24, 30, 28);

        g2.setColor(new Color(175, 190, 205));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(-22, 4, 44, 40);
        g2.drawOval(-15, -24, 30, 28);

        // Şapka
        g2.setColor(new Color(45, 40, 38));
        g2.fillRect(-16, -27, 32, 4);
        g2.fillRect(-10, -41, 20, 14);
        g2.setColor(new Color(205, 38, 52));
        g2.fillRect(-10, -30, 20, 4);

        // Gözler ve burun
        g2.setColor(TEXT_DARK);
        g2.fillOval(-6, -15, 3, 3);
        g2.fillOval(3, -15, 3, 3);

        Polygon nose = new Polygon(
                new int[]{0, 11, 0},
                new int[]{-11, -9, -7},
                3
        );
        g2.setColor(new Color(235, 115, 35));
        g2.fill(nose);

        // Düğmeler
        g2.setColor(TEXT_DARK);
        g2.fillOval(-2, 12, 4, 4);
        g2.fillOval(-2, 22, 4, 4);

        g2.scale(1.0 / scale, 1.0 / scale);
        g2.translate(-cx, -cy);
    }
    
    private void drawGiftBox(Graphics2D g2, int x, int y, int w, int h, Color boxColor, Color ribbonColor) {
        // Kutu gövdesi
        g2.setColor(boxColor);
        g2.fillRoundRect(x, y + 5, w, h - 5, 5, 5);

        // Kapak
        g2.fillRoundRect(x - 2, y, w + 4, 7, 4, 4);

        // Kurdele
        g2.setColor(ribbonColor);
        int ribbonW = Math.max(4, w / 6);
        g2.fillRect(x + (w - ribbonW) / 2, y, ribbonW, h);
        g2.fillRect(x, y + h / 2 - 1, w, Math.max(3, ribbonW / 2));

        // Fiyonk
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawOval(x + w / 2 - 7, y - 5, 7, 5);
        g2.drawOval(x + w / 2, y - 5, 7, 5);

        // Çerçeve
        g2.setColor(new Color(60, 40, 30, 120));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y + 5, w, h - 5, 5, 5);
    }
    
    private void drawGoldMedal(Graphics2D g2, int cx, int cy, int stars) {
        // Kırmızı-yeşil V şeklinde madalya kurdelesi
        Polygon leftRibbon = new Polygon(
                new int[]{cx - 18, cx - 6, cx - 2, cx - 12},
                new int[]{cy - 28, cy - 28, cy - 6, cy - 6},
                4
        );
        Polygon rightRibbon = new Polygon(
                new int[]{cx + 18, cx + 6, cx + 2, cx + 12},
                new int[]{cy - 28, cy - 28, cy - 6, cy - 6},
                4
        );
        g2.setColor(new Color(195, 38, 48));
        g2.fill(leftRibbon);
        g2.setColor(new Color(34, 130, 68));
        g2.fill(rightRibbon);

        // Altın madalya gövdesi
        g2.setColor(new Color(218, 165, 32));
        g2.fillOval(cx - 22, cy - 12, 44, 44);
        g2.setColor(new Color(255, 220, 90));
        g2.fillOval(cx - 18, cy - 8, 36, 36);

        g2.setColor(new Color(165, 112, 18));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - 22, cy - 12, 44, 44);

        // Madalya içindeki yıldız(lar)
        g2.setColor(new Color(175, 42, 38));
        if (stars >= 3) {
            drawMiniStar(g2, cx - 9, cy + 11, 5);
            drawMiniStar(g2, cx, cy + 7, 6);
            drawMiniStar(g2, cx + 9, cy + 11, 5);
        } else if (stars == 2) {
            drawMiniStar(g2, cx - 6, cy + 10, 6);
            drawMiniStar(g2, cx + 6, cy + 10, 6);
        } else {
            drawMiniStar(g2, cx, cy + 10, 7);
        }
    }

    private void drawMiniStar(Graphics2D g2, int cx, int cy, int r) {
        int[] xPts = new int[10];
        int[] yPts = new int[10];
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * (Math.PI / 5);
            double radius = (i % 2 == 0) ? r : r * 0.45;
            xPts[i] = cx + (int) Math.round(Math.cos(angle) * radius);//yıldızın köşe koordinatlarını dairesel düzlemde hesaplayabilmek için
            yPts[i] = cy + (int) Math.round(Math.sin(angle) * radius);
        }
        g2.fillPolygon(xPts, yPts, 10);
    }
    
    // Skor, doğru/yanlış sayıları ve rütbeyi (yıldız sayısını) günceller
    public void updateResultView(ScoreManager scoreManager) {
        if (scoreManager == null) {
            scoreLabel.setText("Total Score: 0");
            correctLabel.setText("Correct Orders: 0");
            wrongLabel.setText("Incorrect / Missed Orders: 0");
            return;
        }
        scoreLabel.setText("Total Score: " + scoreManager.getScore());
        correctLabel.setText("Correct Orders: " + scoreManager.getCorrectCount());
        wrongLabel.setText("Incorrect/Missed Orders: " + scoreManager.getWrongCount());
        
        int score = scoreManager.getScore();
        scoreLabel.setText("Total Score: " + score);
        correctLabel.setText("Correct Orders: " + scoreManager.getCorrectCount());
        wrongLabel.setText("Incorrect / Missed Orders: " + scoreManager.getWrongCount());

        if (score >= 400) {
            earnedStars = 3;
            rankLabel.setText("★★★ Master Holiday Chef ★★★");
        } else if (score >= 200) {
            earnedStars = 2;
            rankLabel.setText("★★ Rising Pizza Maker ★★");
        } else {
            earnedStars = 1;
            rankLabel.setText("★ Kitchen Trainee ★");
        }
        repaint();
    }

    // 5 günlük raporu doldurup paneli büyüterek görünür yapar
    public void showFiveDayReport(ScoreManager scoreManager) {
        if (scoreManager != null) {
            reportArea.setText(scoreManager.getFiveDayReportText());
            reportArea.setCaretPosition(0);
        }
        reportScrollPane.setVisible(true);
        setPreferredSize(new Dimension(600, 610));
        revalidate();
        repaint();
    }

    // Rapor alanını gizleyip paneli normal tur sonu boyutuna döndürür
    public void hideFiveDayReport() {
        reportScrollPane.setVisible(false);
        setPreferredSize(new Dimension(560, 435));
        revalidate();//bileşenlerin yerlerinin yeniden hesaplanmasını sağlar
        repaint();
    }
    
    public void setRoundMode(String titleText, String buttonText){//?Aynı sonuç panelini farklı oyun turlarında farklı başlık ve buton metinleriyle kullanabilmek için.
        titleLabel.setText(titleText);
        restartButton.setText(buttonText);  ///////////////////////////////////////////
    }

    public JButton getRestartButton() { // butonun olay yönetimini GameManager'a bıraktım
        return restartButton;
    }

}

/*
1.hafta:
Oyun bittiğinde toplam puan, doğru sipariş ve yanlış/kaçırılan sipariş sayılarını gösteren istatistik ekranı ile Play Again butonunu oldupu JPanel sınıfını yazdım
BorderLayout içinde ortada GridLayout(3, 1, 8, 8) ile üç istatitsik satırı hizalandı
updateResultView güncel puan ve sayaçları etiketlere yazar; getRestartButton yeniden başlatma olayını dışarıya açar
2.hafta:
YILBAŞI Teması için hediye kutuları,kardan adam,kar taneleri eklendi
*/

package ui;

import javax.swing.*;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import manager.ScoreManager;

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
    private JLabel scoreLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JButton restartButton;

    public ResultPanel() {
        setLayout(new BorderLayout(16,16));
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(540,360));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_FESTIVE,3,true),new EmptyBorder(24, 34, 24, 34)));
        
         initComponents();
         layoutComponents();
    }
    private void initComponents() {
        titleLabel = new JLabel("New Year Shift Complete!", SwingConstants.CENTER);
        titleLabel.setForeground(TEXT_CRIMSON);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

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

        restartButton = new JButton("Play Again");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        restartButton.setBackground(BUTTON_BG);
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        restartButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_BORDER, 2, true),
                new EmptyBorder(10, 18, 10, 18)
        ));
    }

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

        add(titleLabel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(restartButton, BorderLayout.SOUTH);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        drawSnowflakes(g2, w, h);
        // Sol üst köşede küçük kardanadam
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
    
    public void updateResultView(ScoreManager scoreManager) {
        if (scoreManager == null) {
            scoreLabel.setText("Total Score: 0");
            correctLabel.setText("Correct Orders: 0");
            wrongLabel.setText("Incorrect / Missed Orders: 0");
            return;
        }
        scoreLabel.setText("Total Score: " + scoreManager.getScore());
        correctLabel.setText("Correct Orders: " + scoreManager.getCorrectCount());
        wrongLabel.setText("Incorrect/Missed Orders:" + scoreManager.getWrongCount());
    }

    public JButton getRestartButton() {//butonun olay yönetimini GameManager'a bıraktım
        return restartButton;
    }
    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - ResultPanel (New Year)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            ResultPanel panel = new ResultPanel();
            panel.scoreLabel.setText("Total Score: 240");
            panel.correctLabel.setText("Correct Orders: 3");
            panel.wrongLabel.setText("Incorrect / Missed Orders: 1");

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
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

package ui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import manager.ScoreManager;

public class ResultPanel extends JPanel {
    private static final Color BG_COLOR = new Color(255, 250, 240);
    private static final Color STATS_BG = new Color(255, 255, 255);
    private static final Color TEXT_DARK = new Color(40, 30, 25);
    private static final Color BUTTON_BG = new Color(217, 119, 6);
    
    private JLabel titleLabel;
    private JLabel scoreLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JButton restartButton;

    public ResultPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        titleLabel = new JLabel("End of the Game", SwingConstants.CENTER);
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        statsPanel.setBackground(STATS_BG);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,195,160),1),
        new EmptyBorder(12,12,12,12)));
        
        Font statFont = new Font("SansSerif", Font.PLAIN, 15);

        scoreLabel = new JLabel("Total score: 0", SwingConstants.CENTER);
        correctLabel = new JLabel("Correct Order: 0", SwingConstants.CENTER);
        wrongLabel = new JLabel("Incorrect/Missed Order:: 0", SwingConstants.CENTER);

        scoreLabel.setFont(statFont);
        correctLabel.setFont(statFont);
        wrongLabel.setFont(statFont);
        
        scoreLabel.setForeground(TEXT_DARK);
        correctLabel.setForeground(new Color(34, 139, 34));
        wrongLabel.setForeground(new Color(178, 34, 34));

        statsPanel.add(scoreLabel);
        statsPanel.add(correctLabel);
        statsPanel.add(wrongLabel);

        restartButton = new JButton("Play Again");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        restartButton.setBackground(BUTTON_BG);
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        add(titleLabel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(restartButton, BorderLayout.SOUTH);
    }

    
    public void updateResultView(ScoreManager scoreManager) {
        if (scoreManager == null) {
            return;
        }
        scoreLabel.setText("Total Score: " + scoreManager.getScore());
        correctLabel.setText("Correct Order: " + scoreManager.getCorrectCount());
        wrongLabel.setText("Incorrect/Missed Order:" + scoreManager.getWrongCount());
    }

    public JButton getRestartButton() {
        return restartButton;
    }
    public static void main(String[] args) {
    }

    }

/*
1.hafta:
Oyun bittiğinde toplam puan, doğru sipariş ve yanlış/kaçırılan sipariş sayılarını gösteren istatistik ekranı ile Play Again butonunu içeren JPanel sınıfını yazdım
BorderLayout içinde ortada GridLayout(3, 1, 8, 8) ile üç istatitsik satırı hizalandı
updateResultView güncel puan ve sayaçları etiketlere yazar; getRestartButton yeniden başlatma olayını dışarıya açar
2.hafta:
görsel olarak iyileştirildi
*/

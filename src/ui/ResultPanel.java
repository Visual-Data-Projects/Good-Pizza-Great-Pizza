package ui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import manager.ScoreManager;

public class ResultPanel extends JPanel {
    private JLabel titleLabel;
    private JLabel scoreLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JButton restartButton;

    public ResultPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        titleLabel = new JLabel("End of the Game", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        Font statFont = new Font("SansSerif", Font.PLAIN, 15);

        scoreLabel = new JLabel("Total score: 0", SwingConstants.CENTER);
        correctLabel = new JLabel("Correct Order: 0", SwingConstants.CENTER);
        wrongLabel = new JLabel("Incorrect/Missed Order:: 0", SwingConstants.CENTER);

        scoreLabel.setFont(statFont);
        correctLabel.setFont(statFont);
        wrongLabel.setFont(statFont);

        statsPanel.add(scoreLabel);
        statsPanel.add(correctLabel);
        statsPanel.add(wrongLabel);

        restartButton = new JButton("Play Again");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));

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



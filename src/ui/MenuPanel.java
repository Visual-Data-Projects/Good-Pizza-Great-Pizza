package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MenuPanel extends JPanel {

    public interface StartGameListener {
        void onStartGame();
    }

    private StartGameListener startGameListener;

    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(1240, 700));

        JLabel titleLabel = createTitleLabel("PIZZA RESTAURANT SIMULATION");
        JLabel subtitleLabel = new JLabel("Bake fast, serve fresh, keep customers happy!");
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 16));
        subtitleLabel.setForeground(new Color(110, 45, 80));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = createMenuButton("START GAME", new Color(46, 125, 50));
        JButton howToPlayButton = createMenuButton("HOW TO PLAY", new Color(230, 126, 34));
        JButton exitButton = createMenuButton("EXIT", new Color(198, 40, 40));

        startButton.addActionListener(e -> {
            if (startGameListener != null) {
                startGameListener.onStartGame();
            }
        });

        howToPlayButton.addActionListener(e -> {
            String rules = "1. Select sauce, cheese, and toppings from the bottom tray.\n"
                    + "2. Left-click on the dough to place ingredients (Right-click to undo).\n"
                    + "3. Click 'Send to Oven ->' and bake until the needle hits the green IDEAL zone (5s - 9s).\n"
                    + "4. Click 'SERVE PIZZA TO CUSTOMER' before it burns!";
            JOptionPane.showMessageDialog(
                    this,
                    rules,
                    "How To Play",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        exitButton.addActionListener(e -> System.exit(0));

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createVerticalStrut(10));
        add(subtitleLabel);
        add(Box.createVerticalStrut(50));
        add(startButton);
        add(Box.createVerticalStrut(18));
        add(howToPlayButton);
        add(Box.createVerticalStrut(18));
        add(exitButton);
        add(Box.createVerticalGlue());
    }

    private JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = fm.getAscent();

                g2.setColor(new Color(90, 30, 60, 110));
                g2.drawString(getText(), x + 4, y + 4);

                g2.setColor(new Color(142, 36, 92));
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        label.setFont(new Font("SansSerif", Font.BOLD, 56));
        label.setForeground(new Color(142, 36, 92));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JButton createMenuButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(baseColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(240, 52));
        btn.setPreferredSize(new Dimension(240, 52));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(baseColor.darker(), 2),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(baseColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });

        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bgGrad = new GradientPaint(
                0, 0, new Color(255, 224, 238),
                0, getHeight(), new Color(238, 185, 218)
        );
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(255, 255, 255, 75));
        g2.fillOval(-80, -80, 320, 320);
        g2.fillOval(getWidth() - 240, getHeight() - 240, 340, 340);

        g2.dispose();
    }

    public void setStartGameListener(StartGameListener listener) {
        this.startGameListener = listener;
    }
}
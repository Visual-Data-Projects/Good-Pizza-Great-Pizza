
package ui;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {

    public MenuPanel() {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setBackground(Color.PINK);

        JLabel title = new JLabel("PIZZA PANIC");

        title.setFont(new Font("Arial", Font.BOLD, 50));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("START GAME");
        JButton howToPlayButton = new JButton("HOW TO PLAY");
        JButton exitButton = new JButton("EXIT");

        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        howToPlayButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton.setMaximumSize(new Dimension(200, 50));
        howToPlayButton.setMaximumSize(new Dimension(200, 50));
        exitButton.setMaximumSize(new Dimension(200, 50));

        add(Box.createVerticalStrut(120));
        add(title);

        add(Box.createVerticalStrut(60));
        add(startButton);

        add(Box.createVerticalStrut(20));
        add(howToPlayButton);

        add(Box.createVerticalStrut(20));
        add(exitButton);

      
        exitButton.addActionListener(e -> {
            System.exit(0);
        });

        
        howToPlayButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Prepare pizzas, bake them and serve customers!",
                "How To Play",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

    }
}


package pizzagame;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import ui.PizzaPanel;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Good Pizza, Great Pizza - Prep Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            PizzaPanel pizzaPanel = new PizzaPanel();
            pizzaPanel.setSendToOvenListener(pizza -> {
                JOptionPane.showMessageDialog(
                    frame,
                    "Pizza fırına gönderildi!\nSos: " + pizza.hasSauce()
                    + "\nPeynir: " + pizza.hasCheese()
                    + "\nEkstra Malzeme Sayısı: " + pizza.getToppings().size()
                );
            });

            frame.add(pizzaPanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
  }
}

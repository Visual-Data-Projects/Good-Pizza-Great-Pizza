package ui;

import java.util.EnumMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import manager.ScoreManager;
import model.Customer;
import model.Ingredient;
import model.Order;
import model.Pizza;

public class PanelTestEsra {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                showRestaurantPanelWindow();
                showResultPanelWindow();
            }
        });
    }

    private static void showRestaurantPanelWindow() {
        Customer customer = new Customer("Customer #1", 40);
        customer.decreasePatience(12); // Sabır çubuğunun azalmış ve renk değişmiş halini görmek için

        Map<Ingredient, Integer> wanted = new EnumMap<>(Ingredient.class);
        wanted.put(Ingredient.TOMATO_SAUCE, 1);
        wanted.put(Ingredient.CHEESE, 1);
        wanted.put(Ingredient.PEPPERONI, 2);

        Order sampleOrder = new Order(customer, wanted, Pizza.BakeStatus.IDEAL);

        RestaurantPanel restaurantPanel = new RestaurantPanel();
        restaurantPanel.updateOrderView(sampleOrder);
        restaurantPanel.updateScore(120);
        
        JFrame frame = new JFrame("Preview - RestaurantPanel");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(restaurantPanel);
        frame.setSize(340, 320);
        frame.setLocation(120, 120);
        frame.setVisible(true);
    }

    private static void showResultPanelWindow() {
        ScoreManager scoreManager = new ScoreManager();
        scoreManager.addCorrectOrder(20);
        scoreManager.addCorrectOrder(10);
        scoreManager.addWrongOrder();

        ResultPanel resultPanel = new ResultPanel();
        resultPanel.updateResultView(scoreManager);

        JFrame frame = new JFrame("Preview - ResultPanel");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(resultPanel);
        frame.setSize(340, 280);
        frame.setLocation(490, 120);
        frame.setVisible(true);
    }
}

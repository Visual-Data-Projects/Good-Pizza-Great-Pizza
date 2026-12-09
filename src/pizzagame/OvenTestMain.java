package pizzagame;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.Ingredient;
import model.Pizza;
import ui.OvenPanel;

public class OvenTestMain {

    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("OvenPanel Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            OvenPanel ovenPanel = new OvenPanel();

            Pizza samplePizza = createSamplePizza();
            ovenPanel.loadPizzaIntoOven(samplePizza);

            ovenPanel.setServePizzaListener(bakedPizza -> {
                String message = String.format(
                        "Pizza served!\nBake Time: %.1f seconds\nStatus: %s",
                        bakedPizza.getBakeTimeSeconds(),
                        bakedPizza.getBakeStatus().getLabel()
                );
                JOptionPane.showMessageDialog(frame, message, "Pizza Result", JOptionPane.INFORMATION_MESSAGE);

                Pizza nextPizza = createSamplePizza();
                ovenPanel.loadPizzaIntoOven(nextPizza);
            });

            frame.add(ovenPanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static Pizza createSamplePizza() {
        Pizza pizza = new Pizza();
        pizza.addIngredient(Ingredient.TOMATO_SAUCE, 0, 0);
        pizza.addIngredient(Ingredient.CHEESE, 0, 0);

        pizza.addIngredient(Ingredient.PEPPERONI, 140, 120);
        pizza.addIngredient(Ingredient.PEPPERONI, 220, 140);
        pizza.addIngredient(Ingredient.PEPPERONI, 175, 210);
        pizza.addIngredient(Ingredient.MUSHROOM, 125, 185);
        pizza.addIngredient(Ingredient.MUSHROOM, 235, 195);
        pizza.addIngredient(Ingredient.OLIVE, 185, 155);
        pizza.addIngredient(Ingredient.GREEN_PEPPER, 160, 130);
        pizza.addIngredient(Ingredient.CORN, 200, 175);

        return pizza;
    }
    
}

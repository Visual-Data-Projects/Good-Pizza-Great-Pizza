package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;
import model.Ingredient;
import model.Pizza;
import model.Pizza.PlacedTopping;

public class PizzaPanel extends JPanel{
    public interface SendToOvenListener{
        void onSendToOven(Pizza pizza);
    }
    
    private static final int PIZZA_RADIUS = 165;
    private static final int SAUCE_RADIUS = 142;
    private static final int CHEESE_RADIUS = 138;
    private static final int TOPPING_LIMIT_RADIUS = 130;
    
    private Pizza currentPizza;
    private Ingredient selectedIngredient;
    private Point hoverPoint; //javada hazır bulunan ekrandaki x y koordinatlarını nesnede tutan class
    private int pizzaCenterX;
    private int pizzaCenterY;
    
    private final Map<Ingredient, JButton> ingredientButtons;
    private SendToOvenListener sendToOvenListener;
    
    public PizzaPanel(){
        this.currentPizza = new Pizza();
        this.selectedIngredient = Ingredient.TOMATO_SAUCE;
        this.ingredientButtons = new EnumMap<>(Ingredient.class);
        
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(820, 620));
        
        initControls();
        initMouseInteractions();
        updateSelectedButtonHighlight();
        
    }
    
    private void initControls(){
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setOpaque(true);
        bottomContainer.setBorder(BorderFactory.createEmptyBorder(8, 16, 14, 16));
        
        JPanel trayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        trayPanel.setBackground(new Color(62, 39, 35, 230));
        trayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(141, 110, 99), 2),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        
        for(Ingredient ing : Ingredient.values()){
            JButton btn = createIngredientButton(ing);
            ingredientButtons.put(ing, btn);
            trayPanel.add(btn);
        }
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        actionPanel.setOpaque(false);
        
        JButton undoBtn = createActionButton("Undo / Trash", new Color(245, 124, 0));
        
    }

}

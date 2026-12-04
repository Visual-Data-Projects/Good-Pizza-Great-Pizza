package pizzagame;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Pizza;
import ui.MenuPanel;
import ui.OvenPanel;
import ui.PizzaPanel;

public class GameFrame extends JFrame {
    private static final String MENU_CARD = "MENU";
    private static final String GAME_CARD = "GAME";
    
    private CardLayout cardLayout;
    private JPanel rootContainer;
    
    private MenuPanel menuPanel;
    private PizzaPanel pizzaPanel;
    private OvenPanel ovenPanel;
    
    public GameFrame(){
        setTitle("Pizza Restaurant Simulation");
        setSize(1240, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        rootContainer = new JPanel(cardLayout);
        
        menuPanel = new MenuPanel();
        menuPanel.setStartGameListener(() -> startGame());
        
        JPanel gameScreen = createGameScreen();
        
        rootContainer.add(menuPanel, MENU_CARD);
        rootContainer.add(gameScreen, GAME_CARD);
        
        add(rootContainer);
        cardLayout.show(rootContainer, MENU_CARD);
    }
    
    private JPanel createGameScreen(){
        JPanel mainGamePanel = new JPanel(new BorderLayout());
        
        pizzaPanel = new PizzaPanel();
        ovenPanel = new OvenPanel();
        
        connectKitchenPanels();
        
        mainGamePanel.add(pizzaPanel, BorderLayout.CENTER);
        mainGamePanel.add(ovenPanel, BorderLayout.EAST);
        
        return mainGamePanel;
    }

    private void connectKitchenPanels() {
        pizzaPanel.setSendToOvenListener((preparedPizza) -> {
            boolean loaded = ovenPanel.loadPizzaIntoOven(preparedPizza);
            if(loaded){
                pizzaPanel.setPizza(new Pizza());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Oven is full! Serve the current pizza first.",
                        "Oven Busy",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
        
        ovenPanel.setServePizzaListener((bakedPizza) -> {
            String message = String.format(
                    "Pizza served!\nBake Time: %.1f s\nStatus: %s",
                    bakedPizza.getBakeTimeSeconds(),
                    bakedPizza.getBakeStatus().getLabel()
            );
            JOptionPane.showMessageDialog(this, message,"Order Served", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    public void startGame(){
        cardLayout.show(rootContainer, GAME_CARD);
    }
}


package pizzapanic;

import javax.swing.JFrame;
import ui.MenuPanel;
public class GameFrame extends JFrame {

    public GameFrame() {

        setTitle("Pizza Panic");

        setSize(1000, 700);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setResizable(false);
        
        MenuPanel menu=new MenuPanel();
        add(menu);

    }
}


package pizzapanic;

import javax.swing.SwingUtilities;
import javax.swing.AbstractAction.*;

public class Main {

    public static void main(String[] args) {
        
      SwingUtilities.invokeLater(()->{
        GameFrame game=new GameFrame();
        game.setVisible(true);
    });
  }
}

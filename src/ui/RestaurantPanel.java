package ui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.EmptyBorder;
import model.Customer;
import model.Order;

public class RestaurantPanel extends JPanel {
    
    private static final Color BG_COLOR = new Color(255, 250, 240);
    private static final Color CARD_COLOR = new Color(255, 255, 255);
    private static final Color TEXT_DARK = new Color(40, 30, 25);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_ORANGE = new Color(217, 119, 6);
    private static final Color ACCENT_RED = new Color(207, 34, 46);

    private JLabel customerLabel;
    private JLabel scoreLabel;
    private JProgressBar patienceBar;
    private JTextArea orderTextArea;
    private JButton serveButton;

    public RestaurantPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(210,170,120),1),"Active Order"),
                new EmptyBorder(8,8,8,8)));

        JPanel topPanel = new JPanel(new BorderLayout(6,6));
        topPanel.setBackground(BG_COLOR);
        
        JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
        headerPanel.setBackground(BG_COLOR);
        
        customerLabel = new JLabel("Waiting for a customer...");
        customerLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        customerLabel.setForeground(TEXT_DARK);

        scoreLabel=new JLabel("Score:0");
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        scoreLabel.setForeground(TEXT_DARK);
        
        headerPanel.add(customerLabel, BorderLayout.WEST);
        headerPanel.add(scoreLabel, BorderLayout.EAST);

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(patienceBar, BorderLayout.SOUTH);

        patienceBar = new JProgressBar(0, 100);
        patienceBar.setValue(100);
        patienceBar.setStringPainted(true);
        patienceBar.setFont(new Font("SansSerif",Font.BOLD,12));
        patienceBar.setForeground(ACCENT_GREEN);
        

        topPanel.add(customerLabel, BorderLayout.NORTH);
        topPanel.add(patienceBar, BorderLayout.SOUTH);

        orderTextArea = new JTextArea(6, 20);
        orderTextArea.setEditable(false);
        orderTextArea.setBackground(CARD_COLOR);
        orderTextArea.setForeground(TEXT_DARK);
        orderTextArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        orderTextArea.setBorder(new EmptyBorder(8, 8, 8, 8));
           
        serveButton = new JButton("Deliver the order");
        serveButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        serveButton.setBackground(ACCENT_GREEN);
        serveButton.setForeground(Color.WHITE);
        serveButton.setFocusPainted(false);
        serveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        add(topPanel, BorderLayout.NORTH);
        add(orderTextArea, BorderLayout.CENTER);
        add(serveButton, BorderLayout.SOUTH);

    }

    public void updateOrderView(Order order) {
        if (order == null) {
            customerLabel.setText("There are currently no active customers");
            patienceBar.setMaximum(100);
            patienceBar.setValue(0);
            patienceBar.setString("0%");
            patienceBar.setForeground(ACCENT_RED);
            orderTextArea.setText("");
            return;
        }
        Customer customer = order.getCustomer();
        customerLabel.setText("Customer: " + customer.getName());

        patienceBar.setMaximum(customer.getMaxPatience());
        patienceBar.setValue(customer.getCurrentPatience());
        patienceBar.setString("Patience: " + customer.getCurrentPatience() + " / " + customer.getMaxPatience());
         
        int pct = customer.getPatiencePercentage();
        if (pct >= 60) {
            patienceBar.setForeground(ACCENT_GREEN);
        } else if (pct >= 30) {
            patienceBar.setForeground(ACCENT_ORANGE);
        } else {
            patienceBar.setForeground(ACCENT_RED);
        }
        
//        StringBuilder sb = new StringBuilder();
//        sb.append("target cooking level: ").append(order.getTargetBakeStatus().getLabel()).append("\n");
//        sb.append("Required Ingredients:\n");
//
//        for (Map.Entry<Ingredient, Integer> entry : order.getRequiredIngredients().entrySet()) {
//            sb.append("- ").append(entry.getKey().getDisplayName())
//                    .append(" x").append(entry.getValue()).append("\n");
//        }
//        orderTextArea.setText(sb.toString());

       orderTextArea.setText(order.getOrderSummary());
    }
    
    public void updateScore(int score){
            scoreLabel.setText("Score:" + score);
        }
    
    public JButton getServeButton() {
        return serveButton;
    }

    public static void main(String[] args) {

    }
}
/*
1.hafta:
Aktif müşteriyi, sabır çubuğunu (JProgressBar), istenen pişme ve malzeme listesini (JTextArea) ve teslim butonunu (JButton) barındıran JPanel bileşenini kurdum
BorderLayout ile üstte müşteri/sabır (topPanel), ortada sipariş metni, altta Deliver the order butonu yerleştirildi
updateOrderView(order)->sipariş null ise ekranı temizler;doluysa sabır çubuğu sınır/değerini günceller ve StringBuilder ile malzeme satırlarını ekrana basar.
getServeButton()->butonu dışarı açarak GameManager'a bağlanmayı sağlar
2.hafta:
Renk değerlerini sınıf başında private static final Color olarak yazdım renkleri tek yerden yönetmek için. Sabır yüzdesine göre ilerleme çubuğunun rengi yeşil, turuncu ve kırmızıya dönüyo oyuncuya görsel uyarı veriyo.
Sonradan siparişin pişme seviyesini ve malzeme listesini metne çevirme işini Order sınıfının kendi sorumluluğu yaptım burda saedece görüntüleme olacak
Anlık puan göstegesi ekledim -> Oyuncu sipariş üzerinde çalışırken sağ üstte o anki puanını görebilir ->scoreLabel ve updateScore metodu eklendi
*/
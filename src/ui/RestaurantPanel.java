package ui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.Map;
import javax.swing.BorderFactory;
import model.Customer;
import model.Ingredient;
import model.Order;

public class RestaurantPanel extends JPanel {

    private JLabel customerLabel;
    private JProgressBar patienceBar;
    private JTextArea orderTextArea;
    private JButton serveButton;

    public RestaurantPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Active order"));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        customerLabel = new JLabel("Waiting for a customer...");
        customerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        patienceBar = new JProgressBar(0, 100);
        patienceBar.setValue(100);
        patienceBar.setStringPainted(true);

        topPanel.add(customerLabel, BorderLayout.NORTH);
        topPanel.add(patienceBar, BorderLayout.SOUTH);

        orderTextArea = new JTextArea(6, 20);
        orderTextArea.setEditable(false);
        orderTextArea.setFont(new Font("SansSerif", Font.PLAIN, 13));

        serveButton = new JButton("Deliver the order");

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
            orderTextArea.setText("");
            return;
        }
        Customer customer = order.getCustomer();
        customerLabel.setText("Customer: " + customer.getName());

        patienceBar.setMaximum(customer.getMaxPatience());
        patienceBar.setValue(customer.getCurrentPatience());
        patienceBar.setString("Patience: " + customer.getCurrentPatience() + " / " + customer.getMaxPatience());

        StringBuilder sb = new StringBuilder();
        sb.append("target cooking level: ").append(order.getTargetBakeStatus().getLabel()).append("\n");
        sb.append("Required Ingredients:\n");

        for (Map.Entry<Ingredient, Integer> entry : order.getRequiredIngredients().entrySet()) {
            sb.append("- ").append(entry.getKey().getDisplayName())
                    .append(" x").append(entry.getValue()).append("\n");
        }
        orderTextArea.setText(sb.toString());
    }

    public JButton getServeButton() {
        return serveButton;
    }

    public static void main(String[] args) {

    }
}

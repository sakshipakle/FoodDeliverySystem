package main;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {

    private final JButton customerButton, ordersButton;

    public MainApp() {
        setTitle("Food Delivery System");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 40));

        // Customer Management Button
        customerButton = new JButton("Manage Customers");
        customerButton.setFont(new Font("Arial", Font.BOLD, 16));
        customerButton.setBackground(Color.CYAN);
        customerButton.addActionListener(e -> {
            new FoodDeliveryCustomerCRUD().setVisible(true);
        });
        add(customerButton);

        // Orders Management Button
        ordersButton = new JButton("Manage Orders");
        ordersButton.setFont(new Font("Arial", Font.BOLD, 16));
        ordersButton.setBackground(Color.MAGENTA);
        ordersButton.addActionListener(e -> {
            new FoodDeliveryOrdersCRUD().setVisible(true);
        });
        add(ordersButton);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}

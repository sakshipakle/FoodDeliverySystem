package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import util.DatabaseConnection;
import java.sql.*;

public class FoodDeliveryOrdersGUI extends JFrame {
    private JTextField customerNameField, totalAmountField;
    private JButton addOrderButton, viewOrdersButton;
    private JTextArea outputArea;

    public FoodDeliveryOrdersGUI() {
        setTitle("Food Delivery Orders");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        add(new JLabel("Customer Name:"));
        customerNameField = new JTextField(20);
        add(customerNameField);

        add(new JLabel("Total Amount:"));
        totalAmountField = new JTextField(10);
        add(totalAmountField);

        addOrderButton = new JButton("Add Order");
        add(addOrderButton);

        viewOrdersButton = new JButton("View Orders");
        add(viewOrdersButton);

        outputArea = new JTextArea(10, 40);
        add(new JScrollPane(outputArea));

        // Button Actions
        addOrderButton.addActionListener(e -> addOrder());
        viewOrdersButton.addActionListener(e -> viewOrders());
    }

    private void addOrder() {
        String customerName = customerNameField.getText();
        double totalAmount;

        try {
            totalAmount = Double.parseDouble(totalAmountField.getText());
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid amount!");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO orders(customer_name, total_amount) VALUES(?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, customerName);
            ps.setDouble(2, totalAmount);
            ps.executeUpdate();
            outputArea.setText("Order added successfully!");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void viewOrders() {
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM orders";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append("Order ID: ").append(rs.getInt("order_id"))
                        .append(", Customer: ").append(rs.getString("customer_name"))
                        .append(", Total: ").append(rs.getDouble("total_amount"))
                        .append("\n");
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodDeliveryOrdersGUI().setVisible(true));
    }
}

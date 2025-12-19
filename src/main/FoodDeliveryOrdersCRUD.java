package main;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import util.DatabaseConnection;

public class FoodDeliveryOrdersCRUD extends JFrame {

    private final JTextField orderIdField, customerNameField, totalAmountField;
    private final JButton addButton, updateButton, deleteButton, viewButton;
    private final JTextArea outputArea;

    public FoodDeliveryOrdersCRUD() {
        setTitle("Orders Management");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // Fields panel
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new GridLayout(3, 2, 10, 10));

        fieldsPanel.add(new JLabel("Order ID (for Update/Delete):"));
        orderIdField = new JTextField();
        orderIdField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(orderIdField);

        fieldsPanel.add(new JLabel("Customer Name:"));
        customerNameField = new JTextField();
        customerNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(customerNameField);

        fieldsPanel.add(new JLabel("Total Amount:"));
        totalAmountField = new JTextField();
        totalAmountField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(totalAmountField);

        add(fieldsPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout());

        addButton = new JButton("Add Order");
        addButton.setBackground(Color.GREEN);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(addButton);

        updateButton = new JButton("Update Order");
        updateButton.setBackground(Color.ORANGE);
        updateButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(updateButton);

        deleteButton = new JButton("Delete Order");
        deleteButton.setBackground(Color.RED);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(deleteButton);

        viewButton = new JButton("View Orders");
        viewButton.setBackground(Color.CYAN);
        viewButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(viewButton);

        add(buttonsPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Output area
        outputArea = new JTextArea(12, 50);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setBackground(Color.LIGHT_GRAY);
        add(new JScrollPane(outputArea));

        // Button actions
        addButton.addActionListener(e -> addOrder());
        updateButton.addActionListener(e -> updateOrder());
        deleteButton.addActionListener(e -> deleteOrder());
        viewButton.addActionListener(e -> viewOrders());
    }

    private void addOrder() {
        if(customerNameField.getText().isEmpty() || totalAmountField.getText().isEmpty()) {
            outputArea.setText("Please fill all fields!");
            return;
        }

        String name = customerNameField.getText();
        double amount;

        try {
            amount = Double.parseDouble(totalAmountField.getText());
        } catch(NumberFormatException e) {
            outputArea.setText("Invalid total amount!");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO orders(customer_name, total_amount) VALUES(?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setDouble(2, amount);
            ps.executeUpdate();
            outputArea.setText("Order added successfully!");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void updateOrder() {
        int orderId;
        try {
            orderId = Integer.parseInt(orderIdField.getText());
        } catch(NumberFormatException e) {
            outputArea.setText("Invalid Order ID!");
            return;
        }

        String name = customerNameField.getText();
        double amount;
        try {
            amount = Double.parseDouble(totalAmountField.getText());
        } catch(NumberFormatException e) {
            outputArea.setText("Invalid total amount!");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "UPDATE orders SET customer_name=?, total_amount=? WHERE order_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setDouble(2, amount);
            ps.setInt(3, orderId);
            int rows = ps.executeUpdate();
            if (rows > 0) outputArea.setText("Order updated successfully!");
            else outputArea.setText("Order ID not found!");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void deleteOrder() {
        int orderId;
        try {
            orderId = Integer.parseInt(orderIdField.getText());
        } catch(NumberFormatException e) {
            outputArea.setText("Invalid Order ID!");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM orders WHERE order_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, orderId);
            int rows = ps.executeUpdate();
            if (rows > 0) outputArea.setText("Order deleted successfully!");
            else outputArea.setText("Order ID not found!");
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
            while(rs.next()) {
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
        SwingUtilities.invokeLater(() -> new FoodDeliveryOrdersCRUD().setVisible(true));
    }
}

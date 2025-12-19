package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import util.DatabaseConnection;
import java.sql.*;

public class FoodDeliveryGUI extends JFrame {
    private JTextField nameField, phoneField, addressField;
    private JButton addButton, viewButton;
    private JTextArea outputArea;

    public FoodDeliveryGUI() {
        setTitle("Food Delivery System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        add(new JLabel("Name:"));
        nameField = new JTextField(20);
        add(nameField);

        add(new JLabel("Phone:"));
        phoneField = new JTextField(15);
        add(phoneField);

        add(new JLabel("Address:"));
        addressField = new JTextField(25);
        add(addressField);

        addButton = new JButton("Add Customer");
        add(addButton);

        viewButton = new JButton("View Customers");
        add(viewButton);

        outputArea = new JTextArea(10, 40);
        add(new JScrollPane(outputArea));

        // Button Actions
        addButton.addActionListener(e -> addCustomer());
        viewButton.addActionListener(e -> viewCustomers());
    }

    private void addCustomer() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO customers(name, phone, address) VALUES(?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.executeUpdate();
            outputArea.setText("Customer added successfully!");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void viewCustomers() {
        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM customers";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append("ID: ").append(rs.getInt("id"))
                        .append(", Name: ").append(rs.getString("name"))
                        .append(", Phone: ").append(rs.getString("phone"))
                        .append(", Address: ").append(rs.getString("address"))
                        .append("\n");
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodDeliveryGUI().setVisible(true));
    }
}

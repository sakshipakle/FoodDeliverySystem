package main;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import util.DatabaseConnection;
import model.Customer;

public class FoodDeliveryCustomerCRUD extends JFrame {

    private final JTextField idField, nameField, phoneField, addressField;
    private final JButton addButton, updateButton, deleteButton, viewButton;
    private final JTextArea outputArea;

    public FoodDeliveryCustomerCRUD() {
        setTitle("Customer Management");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        // Fields panel
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new GridLayout(4, 2, 10, 10));

        fieldsPanel.add(new JLabel("Customer ID (for Update/Delete):"));
        idField = new JTextField();
        idField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(idField);

        fieldsPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(nameField);

        fieldsPanel.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        phoneField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(phoneField);

        fieldsPanel.add(new JLabel("Address:"));
        addressField = new JTextField();
        addressField.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldsPanel.add(addressField);

        add(fieldsPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout());

        addButton = new JButton("Add Customer");
        addButton.setBackground(Color.GREEN);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(addButton);

        updateButton = new JButton("Update Customer");
        updateButton.setBackground(Color.ORANGE);
        updateButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(updateButton);

        deleteButton = new JButton("Delete Customer");
        deleteButton.setBackground(Color.RED);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonsPanel.add(deleteButton);

        viewButton = new JButton("View Customers");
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
        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        viewButton.addActionListener(e -> viewCustomers());
    }

    private void addCustomer() {
        if(nameField.getText().isEmpty() || phoneField.getText().isEmpty() || addressField.getText().isEmpty()) {
            outputArea.setText("Please fill all fields!");
            return;
        }

        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO customers(name, phone, address) VALUES(?, ?, ?)";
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

    private void updateCustomer() {
        int id;
        try {
            id = Integer.parseInt(idField.getText());
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid ID!");
            return;
        }

        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "UPDATE customers SET name=?, phone=?, address=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            if (rows > 0) outputArea.setText("Customer updated successfully!");
            else outputArea.setText("Customer ID not found!");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    private void deleteCustomer() {
        int id;
        try {
            id = Integer.parseInt(idField.getText());
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid ID!");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM customers WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) outputArea.setText("Customer deleted successfully!");
            else outputArea.setText("Customer ID not found!");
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
                Customer c = new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("address")
                );
                sb.append("ID: ").append(c.getId())
                        .append(", Name: ").append(c.getName())
                        .append(", Phone: ").append(c.getPhone())
                        .append(", Address: ").append(c.getAddress())
                        .append("\n");
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FoodDeliveryCustomerCRUD().setVisible(true));
    }
}

package vehicleservicecentre.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import vehicleservicecentre.dao.CustomerDAO;
import vehicleservicecentre.model.Customer;

public class CustomerPanel extends JPanel {

    private CustomerDAO customerDAO;
    private JTextField txtId, txtName, txtPhone, txtEmail, txtAddress, txtSearch;
    private JTable tblCustomers;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;

    public CustomerPanel() {
        customerDAO = new CustomerDAO();
        initComponents();
        loadCustomers();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Form Panel (Left)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder(new EmptyBorder(1, 1, 1, 1), "Customer Details", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("ID (Auto):"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField(15);
        txtId.setEditable(false);
        formPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Name:*"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Phone:*"), gbc);
        gbc.gridx = 1;
        txtPhone = new JTextField(15);
        formPanel.add(txtPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(15);
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        txtAddress = new JTextField(15);
        formPanel.add(txtAddress, gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnAdd = createButton("Add", new Color(46, 204, 113));
        btnUpdate = createButton("Update", new Color(241, 196, 15));
        btnDelete = createButton("Delete", new Color(231, 76, 60));
        btnClear = createButton("Clear", new Color(149, 165, 166));

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearFields());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        // Top Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (Name/Phone): "));
        txtSearch = new JTextField(20);
        btnSearch = createButton("Search", new Color(52, 152, 219));
        btnSearch.addActionListener(e -> searchCustomer());
        JButton btnRefresh = createButton("Refresh", new Color(155, 89, 182));
        btnRefresh.addActionListener(e -> loadCustomers());
        
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        // Table Panel
        String[] columns = {"ID", "Name", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblCustomers = new JTable(tableModel);
        tblCustomers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCustomers.getSelectedRow() != -1) {
                populateFieldsFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblCustomers);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btn.setFocusPainted(false);

        // 🔥 IMPORTANT FIX
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);

        return btn;
    }

    private void loadCustomers() {
        populateTable(customerDAO.getAllCustomers());
    }

    private void searchCustomer() {
        String keyword = txtSearch.getText().trim();
        populateTable(customerDAO.searchCustomers(keyword));
    }

    private void populateTable(List<Customer> customers) {
        tableModel.setRowCount(0);
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                c.getCustomerId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress()
            });
        }
    }

    private void populateFieldsFromTable() {
        int row = tblCustomers.getSelectedRow();
        txtId.setText(tblCustomers.getValueAt(row, 0).toString());
        txtName.setText(tblCustomers.getValueAt(row, 1).toString());
        txtPhone.setText(tblCustomers.getValueAt(row, 2).toString());
        txtEmail.setText(tblCustomers.getValueAt(row, 3) != null ? tblCustomers.getValueAt(row, 3).toString() : "");
        txtAddress.setText(tblCustomers.getValueAt(row, 4) != null ? tblCustomers.getValueAt(row, 4).toString() : "");
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        tblCustomers.clearSelection();
    }

    private boolean validateInput() {
        if (txtName.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Phone are required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!txtPhone.getText().trim().matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Phone number must contain only digits.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Invalid email format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addCustomer() {
        if (validateInput()) {
            Customer c = new Customer(0, txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim(), txtAddress.getText().trim());
            if (customerDAO.addCustomer(c)) {
                JOptionPane.showMessageDialog(this, "Customer added successfully.");
                clearFields();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add customer.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateCustomer() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a customer to update.");
            return;
        }
        if (validateInput()) {
            int id = Integer.parseInt(txtId.getText());
            Customer existing = customerDAO.getCustomerById(id);
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "Selected customer no longer exists.", "Error", JOptionPane.ERROR_MESSAGE);
                loadCustomers();
                return;
            }
            existing.setName(txtName.getText().trim());
            existing.setPhone(txtPhone.getText().trim());
            existing.setEmail(txtEmail.getText().trim());
            existing.setAddress(txtAddress.getText().trim());
            // username, password and userType are preserved in the object
            if (customerDAO.updateCustomer(existing)) {
                JOptionPane.showMessageDialog(this, "Customer updated successfully.");
                clearFields();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update customer.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteCustomer() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer? This will delete all their vehicles and orders.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (customerDAO.deleteCustomer(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Customer deleted successfully.");
                clearFields();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete customer.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

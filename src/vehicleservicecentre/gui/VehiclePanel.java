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
import javax.swing.JComboBox;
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
import vehicleservicecentre.dao.VehicleDAO;
import vehicleservicecentre.model.Customer;
import vehicleservicecentre.model.Vehicle;
import vehicleservicecentre.util.InputValidator;

public class VehiclePanel extends JPanel {

    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private JTextField txtId, txtBrand, txtModel, txtYear, txtSearch;
    private JComboBox<Customer> cmbCustomer;
    private JComboBox<String> cmbType;
    private JTable tblVehicles;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;

    // customer-specific mode
    private boolean customerMode = false;
    private int customerViewId = -1;

    public VehiclePanel() {
        this(false, -1);
    }

    public VehiclePanel(int customerId) {
        this(true, customerId);
    }

    private VehiclePanel(boolean customerMode, int cid) {
        this.customerMode = customerMode;
        this.customerViewId = cid;
        vehicleDAO = new VehicleDAO();
        customerDAO = new CustomerDAO();
        initComponents();
        loadCustomers();
        loadVehicles();
        if (customerMode) {
            cmbCustomer.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder(new EmptyBorder(1, 1, 1, 1), "Vehicle Details", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Vehicle ID:"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField(15);
        txtId.setEditable(false);
        formPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Owner:*"), gbc);
        gbc.gridx = 1;
        cmbCustomer = new JComboBox<>();
        formPanel.add(cmbCustomer, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Type:*"), gbc);
        gbc.gridx = 1;
        cmbType = new JComboBox<>(new String[]{"Car", "Motorcycle", "Truck", "Van", "Other"});
        formPanel.add(cmbType, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Brand:*"), gbc);
        gbc.gridx = 1;
        txtBrand = new JTextField(15);
        formPanel.add(txtBrand, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Model:*"), gbc);
        gbc.gridx = 1;
        txtModel = new JTextField(15);
        formPanel.add(txtModel, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Year:*"), gbc);
        gbc.gridx = 1;
        txtYear = new JTextField(15);
        formPanel.add(txtYear, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnAdd = createButton("Add", new Color(46, 204, 113));
        btnUpdate = createButton("Update", new Color(241, 196, 15));
        btnDelete = createButton("Delete", new Color(231, 76, 60));
        btnClear = createButton("Clear", new Color(149, 165, 166));

        btnAdd.addActionListener(e -> addVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnClear.addActionListener(e -> clearFields());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (Brand/Model): "));
        txtSearch = new JTextField(20);
        btnSearch = createButton("Search", new Color(52, 152, 219));
        btnSearch.addActionListener(e -> searchVehicles());
        JButton btnRefresh = createButton("Refresh", new Color(155, 89, 182));
        btnRefresh.addActionListener(e -> {
            loadCustomers();
            loadVehicles();
        });
        
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        String[] columns = {"ID", "Owner ID", "Type", "Brand", "Model", "Year"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblVehicles = new JTable(tableModel);
        tblVehicles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblVehicles.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblVehicles.getSelectedRow() != -1) {
                populateFieldsFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblVehicles);
        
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

    public void loadCustomers() {
        cmbCustomer.removeAllItems();
        if (customerMode) {
            Customer c = customerDAO.getCustomerById(customerViewId);
            if (c != null) {
                cmbCustomer.addItem(c);
            }
        } else {
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                cmbCustomer.addItem(c);
            }
        }
    }

    private void loadVehicles() {
        if (customerMode) {
            populateTable(vehicleDAO.getVehiclesByCustomer(customerViewId));
        } else {
            populateTable(vehicleDAO.getAllVehicles());
        }
    }

    /**
     * External caller can use refresh() to reload both customers and vehicles.
     */
    public void refresh() {
        loadCustomers();
        loadVehicles();
    }

    private void searchVehicles() {
        String keyword = txtSearch.getText().trim();
        if (customerMode) {
            populateTable(vehicleDAO.searchVehiclesByCustomer(keyword, customerViewId));
        } else {
            populateTable(vehicleDAO.searchVehicles(keyword));
        }
    }

    private void populateTable(List<Vehicle> vehicles) {
        tableModel.setRowCount(0);
        for (Vehicle v : vehicles) {
            tableModel.addRow(new Object[]{
                v.getVehicleId(), v.getCustomerId(), v.getVehicleType(), v.getBrand(), v.getModel(), v.getYear()
            });
        }
    }

    private void populateFieldsFromTable() {
        int row = tblVehicles.getSelectedRow();
        txtId.setText(tblVehicles.getValueAt(row, 0).toString());
        
        // Select Customer
        int customerId = Integer.parseInt(tblVehicles.getValueAt(row, 1).toString());
        for (int i = 0; i < cmbCustomer.getItemCount(); i++) {
            if (cmbCustomer.getItemAt(i).getCustomerId() == customerId) {
                cmbCustomer.setSelectedIndex(i);
                break;
            }
        }
        
        cmbType.setSelectedItem(tblVehicles.getValueAt(row, 2).toString());
        txtBrand.setText(tblVehicles.getValueAt(row, 3).toString());
        txtModel.setText(tblVehicles.getValueAt(row, 4).toString());
        txtYear.setText(tblVehicles.getValueAt(row, 5).toString());
    }

    private void clearFields() {
        txtId.setText("");
        if (cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
        cmbType.setSelectedIndex(0);
        txtBrand.setText("");
        txtModel.setText("");
        txtYear.setText("");
        tblVehicles.clearSelection();
    }

    private boolean validateInput() {
        if (cmbCustomer.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a Customer. If none exist, add one first.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtBrand.getText().trim().isEmpty() || txtModel.getText().trim().isEmpty() || txtYear.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Brand, Model, and Year are required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        try {
            int year = Integer.parseInt(txtYear.getText().trim());
            if (!InputValidator.isVehicleYearValid(year)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid year.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Year must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void addVehicle() {
        if (validateInput()) {
            int custId;
            if (customerMode) {
                custId = customerViewId;
            } else {
                Customer selectedCustomer = (Customer) cmbCustomer.getSelectedItem();
                custId = selectedCustomer.getCustomerId();
            }
            Vehicle v = new Vehicle(
                0, 
                custId, 
                cmbType.getSelectedItem().toString(), 
                txtBrand.getText().trim(), 
                txtModel.getText().trim(), 
                Integer.parseInt(txtYear.getText().trim())
            );
            
            if (vehicleDAO.addVehicle(v)) {
                JOptionPane.showMessageDialog(this, "Vehicle added successfully.");
                clearFields();
                loadVehicles();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateVehicle() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to update.");
            return;
        }
        if (validateInput()) {
            Customer selectedCustomer = (Customer) cmbCustomer.getSelectedItem();
            Vehicle v = new Vehicle(
                Integer.parseInt(txtId.getText()), 
                selectedCustomer.getCustomerId(), 
                cmbType.getSelectedItem().toString(), 
                txtBrand.getText().trim(), 
                txtModel.getText().trim(), 
                Integer.parseInt(txtYear.getText().trim())
            );
            if (vehicleDAO.updateVehicle(v)) {
                JOptionPane.showMessageDialog(this, "Vehicle updated successfully.");
                clearFields();
                loadVehicles();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteVehicle() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this vehicle? Its orders will also be deleted.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (vehicleDAO.deleteVehicle(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Vehicle deleted successfully.");
                clearFields();
                loadVehicles();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

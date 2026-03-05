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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import vehicleservicecentre.dao.ServiceDAO;
import vehicleservicecentre.model.Service;

public class ServicePanel extends JPanel {

    private ServiceDAO serviceDAO;
    private JTextField txtId, txtName, txtPrice;
    private JTextArea txtDesc;
    private JTable tblServices;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    public ServicePanel() {
        serviceDAO = new ServiceDAO();
        initComponents();
        loadServices();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder(new EmptyBorder(1, 1, 1, 1), "Service Details", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Service ID:"), gbc);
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
        formPanel.add(new JLabel("Price:*"), gbc);
        gbc.gridx = 1;
        txtPrice = new JTextField(15);
        formPanel.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        txtDesc = new JTextArea(4, 15);
        txtDesc.setLineWrap(true);
        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        formPanel.add(scrollDesc, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnAdd = createButton("Add", new Color(46, 204, 113));
        btnUpdate = createButton("Update", new Color(241, 196, 15));
        btnDelete = createButton("Delete", new Color(231, 76, 60));
        btnClear = createButton("Clear", new Color(149, 165, 166));

        btnAdd.addActionListener(e -> addService());
        btnUpdate.addActionListener(e -> updateService());
        btnDelete.addActionListener(e -> deleteService());
        btnClear.addActionListener(e -> clearFields());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(btnPanel, gbc);

        String[] columns = {"ID", "Name", "Description", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblServices = new JTable(tableModel);
        tblServices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblServices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblServices.getSelectedRow() != -1) {
                populateFieldsFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblServices);
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = createButton("Refresh Services", new Color(52, 152, 219));
        btnRefresh.addActionListener(e -> loadServices());
        topPanel.add(btnRefresh);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(topPanel, BorderLayout.NORTH);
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

    public void loadServices() {
        populateTable(serviceDAO.getAllServices());
    }

    private void populateTable(List<Service> services) {
        tableModel.setRowCount(0);
        for (Service s : services) {
            tableModel.addRow(new Object[]{
                s.getServiceId(), s.getServiceName(), s.getServiceDescription(), s.getPrice()
            });
        }
    }

    private void populateFieldsFromTable() {
        int row = tblServices.getSelectedRow();
        txtId.setText(tblServices.getValueAt(row, 0).toString());
        txtName.setText(tblServices.getValueAt(row, 1).toString());
        txtDesc.setText(tblServices.getValueAt(row, 2) != null ? tblServices.getValueAt(row, 2).toString() : "");
        txtPrice.setText(tblServices.getValueAt(row, 3).toString());
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtDesc.setText("");
        txtPrice.setText("");
        tblServices.clearSelection();
    }

    private boolean validateInput() {
        if (txtName.getText().trim().isEmpty() || txtPrice.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Price are required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            double price = Double.parseDouble(txtPrice.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addService() {
        if (validateInput()) {
            Service s = new Service(
                0, 
                txtName.getText().trim(), 
                txtDesc.getText().trim(), 
                Double.parseDouble(txtPrice.getText().trim())
            );
            if (serviceDAO.addService(s)) {
                JOptionPane.showMessageDialog(this, "Service added successfully.");
                clearFields();
                loadServices();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add service.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateService() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a service to update.");
            return;
        }
        if (validateInput()) {
            Service s = new Service(
                Integer.parseInt(txtId.getText()), 
                txtName.getText().trim(), 
                txtDesc.getText().trim(), 
                Double.parseDouble(txtPrice.getText().trim())
            );
            if (serviceDAO.updateService(s)) {
                JOptionPane.showMessageDialog(this, "Service updated successfully.");
                clearFields();
                loadServices();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update service.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteService() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a service to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this service? It may affect existing orders.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (serviceDAO.deleteService(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Service deleted successfully.");
                clearFields();
                loadServices();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete service.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

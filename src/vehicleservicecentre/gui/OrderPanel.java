package vehicleservicecentre.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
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
import vehicleservicecentre.dao.OrderDAO;
import vehicleservicecentre.dao.ServiceDAO;
import vehicleservicecentre.dao.VehicleDAO;
import vehicleservicecentre.model.Customer;
import vehicleservicecentre.model.Order;
import vehicleservicecentre.model.OrderDetail;
import vehicleservicecentre.model.Service;
import vehicleservicecentre.model.Vehicle;
import vehicleservicecentre.service.OrderService;

public class OrderPanel extends JPanel {

    private OrderDAO orderDAO;
    private CustomerDAO customerDAO;
    private VehicleDAO vehicleDAO;
    private ServiceDAO serviceDAO;
    private OrderService orderService;

    private JComboBox<Customer> cmbCustomer;
    private JComboBox<Vehicle> cmbVehicle;
    private JComboBox<Service> cmbService;
    private JTextField txtQuantity;
    private JLabel lblTotalAmount;
    
    private JTable tblPendingServices;
    private DefaultTableModel pendingTableModel;
    private List<OrderDetail> currentOrderDetails;
    private double currentTotal = 0.0;
    
    private JTable tblOrders;
    private DefaultTableModel orderTableModel;
    
    // customer-specific mode
    private boolean customerMode = false;
    private int customerViewId = -1;
    private JPanel createPanel; // need reference to hide

    public OrderPanel() {
        this(false, -1);
    }

    public OrderPanel(int customerId) {
        this(true, customerId);
    }

    private OrderPanel(boolean customerMode, int cid) {
        this.customerMode = customerMode;
        this.customerViewId = cid;
        orderDAO = new OrderDAO();
        customerDAO = new CustomerDAO();
        vehicleDAO = new VehicleDAO();
        serviceDAO = new ServiceDAO();
        orderService = new OrderService();
        currentOrderDetails = new ArrayList<>();
        
        initComponents();
        loadData();

    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Create Order Panel (Top)
        createPanel = new JPanel(new BorderLayout(10, 10));
        createPanel.setBorder(new TitledBorder(new EmptyBorder(1, 1, 1, 1), "Create New Order", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));

        // Create Order Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Customer:*"), gbc);
        gbc.gridx = 1;
        cmbCustomer = new JComboBox<>();
        cmbCustomer.addActionListener(e -> updateVehiclesForCustomer());
        formPanel.add(cmbCustomer, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(new JLabel("Vehicle:*"), gbc);
        gbc.gridx = 3;
        cmbVehicle = new JComboBox<>();
        formPanel.add(cmbVehicle, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Service:*"), gbc);
        gbc.gridx = 1;
        cmbService = new JComboBox<>();
        formPanel.add(cmbService, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(new JLabel("Quantity:*"), gbc);
        gbc.gridx = 3;
        txtQuantity = new JTextField("1", 5);
        formPanel.add(txtQuantity, gbc);

        gbc.gridx = 4; gbc.gridy = 1;
        JButton btnAddService = createButton("Add Service to Order", new Color(46, 204, 113));
        btnAddService.addActionListener(e -> addServiceToPending());
        formPanel.add(btnAddService, gbc);

        createPanel.add(formPanel, BorderLayout.NORTH);

        // Pending Services Table
        String[] pendingCols = {"Service Name", "Quantity", "Price", "Subtotal"};
        pendingTableModel = new DefaultTableModel(pendingCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPendingServices = new JTable(pendingTableModel);
        JScrollPane scrollPending = new JScrollPane(tblPendingServices);
        
        JPanel pendingContainer = new JPanel(new BorderLayout());
        pendingContainer.add(scrollPending, BorderLayout.CENTER);
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalAmount = new JLabel("Total: $0.00");
        lblTotalAmount.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalAmount.setForeground(new Color(192, 57, 43));
        
        JButton btnRemoveService = createButton("Remove Selected Service", new Color(230, 126, 34));
        btnRemoveService.addActionListener(e -> removeSelectedPendingService());
        
        JButton btnPlaceOrder = createButton("Place Order", new Color(41, 128, 185));
        btnPlaceOrder.addActionListener(e -> placeOrder());
        
        totalPanel.add(btnRemoveService);
        totalPanel.add(lblTotalAmount);
        totalPanel.add(btnPlaceOrder);
        
        pendingContainer.add(totalPanel, BorderLayout.SOUTH);
        createPanel.add(pendingContainer, BorderLayout.CENTER);

        // Orders List Panel (Bottom)
        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.setBorder(new TitledBorder(new EmptyBorder(1, 1, 1, 1), "Order History", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));

        String[] orderCols = {"Order ID", "Customer ID", "Vehicle ID", "Date", "Total Amount"};
        orderTableModel = new DefaultTableModel(orderCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblOrders = new JTable(orderTableModel);
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollOrders = new JScrollPane(tblOrders);
        listPanel.add(scrollOrders, BorderLayout.CENTER);

        JPanel listActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = createButton("Refresh", new Color(155, 89, 182));
        btnRefresh.addActionListener(e -> {
            loadData();
            loadOrders();
        });
        
        JButton btnDeleteOrder = createButton("Delete Order", new Color(231, 76, 60));
        btnDeleteOrder.addActionListener(e -> deleteOrder());
        if (customerMode) {
            btnDeleteOrder.setEnabled(false);
        }
        
        listActionPanel.add(btnRefresh);
        listActionPanel.add(btnDeleteOrder);
        listPanel.add(listActionPanel, BorderLayout.NORTH);

        add(createPanel, BorderLayout.NORTH);
        add(listPanel, BorderLayout.CENTER);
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


    public void loadData() {
        cmbCustomer.removeAllItems();
        if (customerMode) {
            Customer c = customerDAO.getCustomerById(customerViewId);
            if (c != null) {
                cmbCustomer.addItem(c);
                cmbCustomer.setEnabled(false);
            }
        } else {
            for (Customer c : customerDAO.getAllCustomers()) {
                cmbCustomer.addItem(c);
            }
        }
        
        // if we already have a customer selected, update vehicle list
        if (customerMode) {
            updateVehiclesForCustomer();
        }
        
        cmbService.removeAllItems();
        for (Service s : serviceDAO.getAllServices()) {
            cmbService.addItem(s);
        }
        
        loadOrders();
    }

    private void updateVehiclesForCustomer() {
        cmbVehicle.removeAllItems();
        Customer selected = (Customer) cmbCustomer.getSelectedItem();
        if (selected != null) {
            for (Vehicle v : vehicleDAO.getVehiclesByCustomer(selected.getCustomerId())) {
                cmbVehicle.addItem(v);
            }
        }
    }

    private void addServiceToPending() {
        Service selectedService = (Service) cmbService.getSelectedItem();
        if (selectedService == null) {
            JOptionPane.showMessageDialog(this, "Please select a service.");
            return;
        }

        try {
            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            if (quantity <= 0) throw new NumberFormatException();
            
            double subtotal = quantity * selectedService.getPrice();
            
            OrderDetail detail = new OrderDetail(0, 0, selectedService.getServiceId(), quantity, subtotal);
            currentOrderDetails.add(detail);
            
            pendingTableModel.addRow(new Object[]{
                selectedService.getServiceName(), quantity, String.format("$%.2f", selectedService.getPrice()), String.format("$%.2f", subtotal)
            });
            
            currentTotal += subtotal;
            updateTotalLabel();
            
            txtQuantity.setText("1");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity.");
        }
    }

    private void removeSelectedPendingService() {
        int row = tblPendingServices.getSelectedRow();
        if (row != -1) {
            OrderDetail removed = currentOrderDetails.remove(row);
            currentTotal -= removed.getSubtotal();
            pendingTableModel.removeRow(row);
            updateTotalLabel();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a service to remove.");
        }
    }

    private void updateTotalLabel() {
        lblTotalAmount.setText(String.format("Total: $%.2f", currentTotal));
    }

    private void placeOrder() {
        if (cmbCustomer.getSelectedItem() == null || cmbVehicle.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select Customer and Vehicle.");
            return;
        }
        if (currentOrderDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one service to the order.");
            return;
        }

        Customer customer = (Customer) cmbCustomer.getSelectedItem();
        Vehicle vehicle = (Vehicle) cmbVehicle.getSelectedItem();

        Order order = new Order(0, customer.getCustomerId(), vehicle.getVehicleId(), LocalDate.now(), currentTotal);
        
        OrderService.Result result = orderService.createOrder(order, currentOrderDetails);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage());
            currentOrderDetails.clear();
            pendingTableModel.setRowCount(0);
            currentTotal = 0.0;
            updateTotalLabel();
            loadOrders();
        } else {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOrders() {
        orderTableModel.setRowCount(0);
        List<Order> orders;
        if (customerMode) {
            orders = orderDAO.getOrdersByCustomer(customerViewId);
        } else {
            orders = orderDAO.getAllOrders();
        }
        for (Order o : orders) {
            orderTableModel.addRow(new Object[]{
                o.getOrderId(), o.getCustomerId(), o.getVehicleId(), o.getOrderDate(), String.format("$%.2f", o.getTotalAmount())
            });
        }
    }

    private void deleteOrder() {
        int row = tblOrders.getSelectedRow();
        if (row != -1) {
            int orderId = Integer.parseInt(tblOrders.getValueAt(row, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this order? All details will be lost.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (orderDAO.deleteOrder(orderId)) {
                    JOptionPane.showMessageDialog(this, "Order deleted successfully.");
                    loadOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete order.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to delete.");
        }
    }
}

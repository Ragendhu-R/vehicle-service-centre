package vehicleservicecentre.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

import vehicleservicecentre.model.User;

public class MainDashboard extends JFrame {

    private String loggedInUser;
    private String userType;
    private int userId;
    private JTabbedPane tabbedPane;

    public MainDashboard(User user) {
        this.loggedInUser = user.getUsername();
        this.userType = user.getUserType();
        this.userId = user.getUserId();
        initComponents();
    }

    // keep old constructor for compatibility (assume service admin)
    public MainDashboard(String loggedInUser) {
        this.loggedInUser = loggedInUser;
        this.userType = "SERVICE";
        initComponents();
    }

    private void initComponents() {
        setTitle("Vehicle Service Centre Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("Vehicle Service Centre Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        // Center: Welcome message and user role
        JPanel centerHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerHeader.setBackground(new Color(41, 128, 185));
        JLabel lblWelcome = new JLabel("Welcome, " + loggedInUser + " (" + userType.toUpperCase() + ")");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome.setForeground(Color.WHITE);
        centerHeader.add(lblWelcome);
        headerPanel.add(centerHeader, BorderLayout.CENTER);

        // East: Logout button
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setFocusPainted(false);
        btnLogout.setOpaque(true);
        btnLogout.setContentAreaFilled(true);
        btnLogout.setBorderPainted(false);
        btnLogout.addActionListener(e -> performLogout());
        headerPanel.add(btnLogout, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);


        // Tabbed Pane for Navigation
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        if ("SERVICE".equalsIgnoreCase(userType)) {
            // service centre / admin view
            CustomerPanel customerPanel = new CustomerPanel();
            VehiclePanel vehiclePanel = new VehiclePanel();
            ServicePanel servicePanel = new ServicePanel();
            OrderPanel orderPanel = new OrderPanel();

            tabbedPane.addTab("Customers", customerPanel);
            tabbedPane.addTab("Vehicles", vehiclePanel);
            tabbedPane.addTab("Services", servicePanel);
            tabbedPane.addTab("Orders", orderPanel);
        } else if ("CUSTOMER".equalsIgnoreCase(userType)) {
            // customer view: only their vehicles and orders
            VehiclePanel vehiclePanel = new VehiclePanel(userId);
            OrderPanel orderPanel = new OrderPanel(userId);

            tabbedPane.addTab("My Vehicles", vehiclePanel);
            tabbedPane.addTab("My Orders", orderPanel);
        }

        // Add a ChangeListener to refresh data when switching tabs
        tabbedPane.addChangeListener(e -> {
            Object comp = tabbedPane.getSelectedComponent();
            if (comp instanceof VehiclePanel) {
                ((VehiclePanel) comp).refresh();
            } else if (comp instanceof OrderPanel) {
                ((OrderPanel) comp).loadData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}

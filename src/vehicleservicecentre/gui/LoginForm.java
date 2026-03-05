package vehicleservicecentre.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import vehicleservicecentre.model.User;
import vehicleservicecentre.service.AuthService;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private AuthService authService;

    public LoginForm() {
        authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setTitle("Vehicle Service Centre - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainPanel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ===== TITLE =====
        JLabel lblTitle = new JLabel("System Login", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(33, 37, 41));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        // ===== USERNAME =====
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        mainPanel.add(lblUser, gbc);

        gbc.gridx = 1;
        txtUsername = new JTextField(25);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtUsername.setPreferredSize(new java.awt.Dimension(300, 38));
        mainPanel.add(txtUsername, gbc);

        // ===== PASSWORD =====
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        mainPanel.add(lblPass, gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(25);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtPassword.setPreferredSize(new java.awt.Dimension(300, 38));
        mainPanel.add(txtPassword, gbc);

        // ===== LOGIN BUTTON =====
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        btnLogin = createStyledButton("Login", new Color(52, 152, 219));
        btnLogin.addActionListener(e -> performLogin());
        mainPanel.add(btnLogin, gbc);

        // ===== REGISTER BUTTON =====
        gbc.gridy = 4;
        JButton btnRegister = createStyledButton("Register", new Color(46, 204, 113));
        btnRegister.addActionListener(e -> openRegistration());
        mainPanel.add(btnRegister, gbc);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);

        button.setFocusPainted(false);
        button.setOpaque(true); // 🔥 Important
        button.setContentAreaFilled(true); // 🔥 Important
        button.setBorderPainted(false); // 🔥 Important

        button.setPreferredSize(new java.awt.Dimension(200, 40));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        return button;
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = authService.login(username, password);
        if (user != null) {
            // route based on role
            if ("SERVICE".equalsIgnoreCase(user.getUserType())) {
                MainDashboard dashboard = new MainDashboard(user);
                dashboard.setVisible(true);
            } else if ("CUSTOMER".equalsIgnoreCase(user.getUserType())) {
                MainDashboard dashboard = new MainDashboard(user); // same class handles both
                dashboard.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Unknown user type: " + user.getUserType(), "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials or Database Connection failed.", "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegistration() {
        RegistrationForm reg = new RegistrationForm();
        reg.setVisible(true);
        this.dispose();
    }
}

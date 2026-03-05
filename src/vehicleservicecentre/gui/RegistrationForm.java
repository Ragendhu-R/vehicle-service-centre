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
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import vehicleservicecentre.service.RegistrationService;
import vehicleservicecentre.util.InputValidator;

public class RegistrationForm extends JFrame {

    private JTextField txtName, txtPhone, txtEmail, txtAddress, txtUsername;
    private JPasswordField txtPassword;
    private JButton btnSubmit, btnBack;
    private RegistrationService registrationService;

    public RegistrationForm() {
        registrationService = new RegistrationService();
        initComponents();
    }

    private void initComponents() {

        // Optional: Use system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Vehicle Service Centre - Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 245, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblTitle = new JLabel("User Registration");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(40, 40, 40));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        // Name
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Name:*"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(25);
        mainPanel.add(txtName, gbc);

        // Phone
        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Phone:*"), gbc);
        gbc.gridx = 1;
        txtPhone = new JTextField(25);
        mainPanel.add(txtPhone, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(25);
        mainPanel.add(txtEmail, gbc);

        // Address
        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        txtAddress = new JTextField(25);
        mainPanel.add(txtAddress, gbc);

        // Username
        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Username:*"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(25);
        mainPanel.add(txtUsername, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Password:*"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(25);
        mainPanel.add(txtPassword, gbc);

        // Register Button
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        btnSubmit = new JButton("Register");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.setBackground(new Color(46, 204, 113));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setOpaque(true);
        btnSubmit.setBorderPainted(false);
        btnSubmit.setEnabled(true);
        btnSubmit.addActionListener(e -> performRegistration());

        mainPanel.add(btnSubmit, gbc);

        // Back Button
        gbc.gridy++;

        btnBack = new JButton("Back to Login");
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBack.setBackground(new Color(52, 152, 219));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setOpaque(true);
        btnBack.setBorderPainted(false);
        btnBack.addActionListener(e -> goBack());

        mainPanel.add(btnBack, gbc);

        add(mainPanel);
    }

    private void performRegistration() {

        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Required validation
        if (name.isEmpty() || phone.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Name, Phone, Username and Password are required.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Phone validation
        if (!InputValidator.isPhoneValid(phone)) {
            JOptionPane.showMessageDialog(this,
                    "Phone number must contain 10 to 15 digits.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Email validation
        if (!InputValidator.isEmailValid(email)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid email format.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!InputValidator.isUsernameValid(username)) {
            JOptionPane.showMessageDialog(this,
                    "Username must be 4-30 characters using letters, numbers, or underscore.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!InputValidator.isPasswordValid(password)) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 6 characters.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        RegistrationService.Result result = registrationService.registerCustomer(
                name, phone, email, address, username, password
        );

        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage());
            goBack();
        } else {
            JOptionPane.showMessageDialog(this,
                    result.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        new LoginForm().setVisible(true);
        this.dispose();
    }

    // Main method (for testing)
    public static void main(String[] args) {
        new RegistrationForm().setVisible(true);
    }
}

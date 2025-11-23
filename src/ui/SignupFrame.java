package ui;

import managers.UserAccountManager;

import javax.swing.*;
import java.awt.*;

public class SignupFrame extends JFrame {

    private final UserAccountManager manager;

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JComboBox<String> roleCombo;
    private JLabel statusLabel;
    private JPanel dynamicFieldsPanel;

    public SignupFrame(UserAccountManager manager) {
        this.manager = manager;
        setupUI();
    }

    private void setupUI() {
        setTitle("Student Management System - Sign Up");
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Apply Person 3's color scheme
        Color bgColor = new Color(240, 240, 240);
        Color primaryColor = new Color(70, 130, 180);
        Color accentColor = new Color(255, 0, 0);
        
        getContentPane().setBackground(bgColor);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(bgColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title (Person 3's style)
        JLabel titleLabel = new JLabel("Create New Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Role selection
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        mainPanel.add(roleLabel, gbc);

        roleCombo = new JComboBox<>(new String[]{"Student", "Instructor"});
        roleCombo.addActionListener(e -> updateDynamicFields());
        gbc.gridx = 1;
        mainPanel.add(roleCombo, gbc);

        // Username field
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 2; gbc.gridx = 0;
        mainPanel.add(usernameLabel, gbc);

        usernameField = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // Email field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 3; gbc.gridx = 0;
        mainPanel.add(emailLabel, gbc);

        emailField = new JTextField();
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);

        // Password field
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 4; gbc.gridx = 0;
        mainPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField();
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // Confirm password field
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 5; gbc.gridx = 0;
        mainPanel.add(confirmLabel, gbc);

        confirmField = new JPasswordField();
        gbc.gridx = 1;
        mainPanel.add(confirmField, gbc);

        // Dynamic fields panel (Person 3's concept)
        dynamicFieldsPanel = new JPanel(new CardLayout());
        dynamicFieldsPanel.setBackground(bgColor);
        dynamicFieldsPanel.setBorder(BorderFactory.createTitledBorder("Additional Information"));
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(dynamicFieldsPanel, gbc);

        // Student panel
        JPanel studentPanel = createStudentPanel(bgColor);
        dynamicFieldsPanel.add(studentPanel, "student");

        // Instructor panel
        JPanel instructorPanel = createInstructorPanel(bgColor);
        dynamicFieldsPanel.add(instructorPanel, "instructor");

        // Status label
        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setForeground(Color.RED);
        gbc.gridy = 7;
        mainPanel.add(statusLabel, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(bgColor);
        gbc.gridy = 8;

        JButton signupBtn = createStyledButton("Sign Up", primaryColor);
        signupBtn.addActionListener(e -> onSignup());
        buttonPanel.add(signupBtn);

        JButton backBtn = createStyledButton("Back to Login", accentColor);
        backBtn.addActionListener(e -> {
            new LoginFrame(manager).setVisible(true);
            this.dispose();
        });
        buttonPanel.add(backBtn);

        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
        updateDynamicFields(); // Initialize dynamic fields
    }

    private JPanel createStudentPanel(Color bgColor) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBackground(bgColor);
        
        JLabel studentIdLabel = new JLabel("Student ID:");
        JTextField studentIdField = new JTextField();
        
        JLabel departmentLabel = new JLabel("Department:");
        JTextField departmentField = new JTextField();
        
        panel.add(studentIdLabel);
        panel.add(studentIdField);
        panel.add(departmentLabel);
        panel.add(departmentField);
        
        return panel;
    }

    private JPanel createInstructorPanel(Color bgColor) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBackground(bgColor);
        
        JLabel instructorIdLabel = new JLabel("Instructor ID:");
        JTextField instructorIdField = new JTextField();
        
        JLabel specializationLabel = new JLabel("Specialization:");
        JTextField specializationField = new JTextField();
        
        panel.add(instructorIdLabel);
        panel.add(instructorIdField);
        panel.add(specializationLabel);
        panel.add(specializationField);
        
        return panel;
    }

    private void updateDynamicFields() {
        CardLayout cl = (CardLayout) dynamicFieldsPanel.getLayout();
        String role = (String) roleCombo.getSelectedItem();
        if ("Student".equals(role)) {
            cl.show(dynamicFieldsPanel, "student");
        } else {
            cl.show(dynamicFieldsPanel, "instructor");
        }
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private void onSignup() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String role = ((String) roleCombo.getSelectedItem()).toLowerCase();

        // Input validation (Person 3's enhanced validation)
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showStatus("Please fill in all required fields", true);
            return;
        }

        if (!manager.isValidEmail(email)) {
            showStatus("Please enter a valid email address", true);
            return;
        }

        if (!password.equals(confirm)) {
            showStatus("Passwords do not match", true);
            return;
        }

        if (password.length() < 6) {
            showStatus("Password must be at least 6 characters long", true);
            return;
        }

        // Use Person 1's backend functionality
        boolean success = manager.signup(username, email, password, role);

        if (success) {
            showStatus("Account created successfully! Redirecting to login...", false);
            
            // Auto-redirect after delay (Person 3's concept)
            Timer timer = new Timer(2000, e -> {
                new LoginFrame(manager).setVisible(true);
                this.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            showStatus("Signup failed! Email may already exist.", true);
        }
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? Color.RED : new Color(0, 128, 0));
        statusLabel.setText(message);
    }
}
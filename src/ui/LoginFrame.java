package ui;

import managers.UserAccountManager;
import managers.JsonDatabaseManager;
import managers.InstructorCourseManager;
import models.User;
import models.Student;
import models.Instructor;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private UserAccountManager manager;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel statusLabel;

    public LoginFrame(UserAccountManager manager) {
        this.manager = manager;
        setupUI();
    }

    private void setupUI() {
        setTitle("Student Management System - Login");
        setSize(400, 350);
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
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title (Person 3's style)
        JLabel titleLabel = new JLabel("Student Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(primaryColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Login to Your Account", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        gbc.gridy = 1;
        mainPanel.add(subtitleLabel, gbc);

        // Role selection (Person 3's concept)
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridwidth = 1; gbc.gridy = 2; gbc.gridx = 0;
        mainPanel.add(roleLabel, gbc);

        roleCombo = new JComboBox<>(new String[]{"Student", "Instructor"});
        gbc.gridx = 1;
        mainPanel.add(roleCombo, gbc);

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

        // Status label (Person 3's concept)
        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setForeground(Color.RED);
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(statusLabel, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(bgColor);
        gbc.gridy = 6;

        JButton loginBtn = createStyledButton("Login", primaryColor);
        loginBtn.addActionListener(e -> loginAction());
        buttonPanel.add(loginBtn);

        JButton signupBtn = createStyledButton("Sign Up", accentColor);
        signupBtn.addActionListener(e -> {
            new SignupFrame(manager).setVisible(true);
            this.dispose();
        });
        buttonPanel.add(signupBtn);

        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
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

    private void loginAction() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = ((String) roleCombo.getSelectedItem()).toLowerCase();

        // Input validation (Person 3's concept)
        if (email.isEmpty() || password.isEmpty()) {
            showStatus("Please fill in all fields", true);
            return;
        }

        if (!manager.isValidEmail(email)) {
            showStatus("Please enter a valid email address", true);
            return;
        }

        User user = manager.login(email, password);
        
        if (user == null) {
            showStatus("Invalid email or password", true);
            return;
        }

        // Check if selected role matches user's actual role
        if (!user.getRole().equals(role)) {
            showStatus("Selected role does not match account type", true);
            return;
        }

        showStatus("Login successful! Redirecting...", false);
        
        // Use Person 1's backend integration
        if (user instanceof Student) {
            JsonDatabaseManager dbManager = new JsonDatabaseManager();
            new StudentDashboardFrame(dbManager, user.getUserId()).setVisible(true);
            this.dispose();
        } else if (user instanceof Instructor) {
            JsonDatabaseManager dbManager = new JsonDatabaseManager();
            InstructorCourseManager courseManager = new InstructorCourseManager(dbManager);
            new InstructorDashboardFrame(courseManager, user.getUserId()).setVisible(true);
            this.dispose();
        }
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? Color.RED : new Color(0, 128, 0));
        statusLabel.setText(message);
    }
}
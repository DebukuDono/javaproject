package auth;

import javax.swing.*;
import java.sql.*;

public class UserAuth {
    private static final String URL = "jdbc:mysql://localhost:3306/reflux";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "69420";
    
    private String currentUsername = null;
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Show login dialog and authenticate user
     */
    public boolean login() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        
        int result = JOptionPane.showConfirmDialog(
            null, 
            panel, 
            "Login to Reflux", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            if (authenticateUser(username, password)) {
                currentUsername = username;
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Show registration dialog
     */
    public boolean register() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        
        int result = JOptionPane.showConfirmDialog(
            null, 
            panel, 
            "Register for Reflux", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            // Validation
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Username and password cannot be empty!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(null, 
                    "Passwords do not match!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (registerUser(username, password)) {
                JOptionPane.showMessageDialog(null, 
                    "Registration successful! You can now login.", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                currentUsername = username;
                return true;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Username already exists or registration failed!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Authenticate user credentials
     */
    private boolean authenticateUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM users WHERE username = ? AND password = ?")) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Register new user
     */
    private boolean registerUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO users (username, password) VALUES (?, ?)")) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            return true;
            
        } catch (SQLException e) {
            // Username already exists or other error
            return false;
        }
    }
    
    /**
     * Get currently logged in username
     */
    public String getUsername() {
        return currentUsername;
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        currentUsername = null;
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUsername != null;
    }
}
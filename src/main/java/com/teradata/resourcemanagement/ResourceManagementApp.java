package com.teradata.resourcemanagement;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.teradata.resourcemanagement.database.DatabaseConnection;
import com.teradata.resourcemanagement.gui.LoginFrame;

/**
 * Main Application Class untuk PT Teradata Resource Management System
 */
public class ResourceManagementApp {
    
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("Error setting Look and Feel: " + e.getMessage());
        }
        
        // Test database connection
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        if (dbConnection.testConnection()) {
            System.out.println("Database connection test successful!");
        } else {
            System.err.println("Database connection test failed!");
            System.exit(1);
        }
        
        // Launch GUI
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                System.err.println("Error launching application: " + e.getMessage());
            }
        });
    }
}

package app;

import javax.swing.*;

public class EmergencyContactApp {
    public static void main(String[] args) {
        System.out.println("[INFO] Starting Emergency Contact Manager...");
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new EmergencyContactGUI().setVisible(true));
    }
}

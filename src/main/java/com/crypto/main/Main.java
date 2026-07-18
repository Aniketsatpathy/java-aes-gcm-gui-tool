package com.crypto.main;

import com.crypto.gui.EncryptionFrame;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import javax.swing.*;

/**
 * Application Entry Point. Configures FlatLaf Look and Feel
 * and launches the main desktop frame.
 */
public class Main {
    public static void main(String[] args) {
        // Set Look and Feel to FlatMacDarkLaf for a premium, native look
        try {
            UIManager.setLookAndFeel(new FlatMacDarkLaf());
        } catch (Exception ex) {
            System.err.println("FlatLaf Theme configuration failed. Falling back to native system Look and Feel.");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception systemEx) {
                System.err.println("Fatal: System Look and Feel fallback failed.");
                systemEx.printStackTrace();
            }
        }

        // Boot GUI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                EncryptionFrame frame = new EncryptionFrame();
                frame.setVisible(true);
            } catch (Exception ex) {
                System.err.println("Fatal Error during application startup:");
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to launch application:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

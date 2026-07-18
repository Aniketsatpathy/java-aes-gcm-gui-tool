package com.crypto.gui;

import com.crypto.crypto.CryptoUtils;
import com.crypto.service.FileEncryptionService;
import com.crypto.utility.InputValidator;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.event.ActionEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

/**
 * Main application window for the Encryption/Decryption Tool.
 * Provides a modern, responsive layout using FlatLaf styling themes.
 */
public class EncryptionFrame extends JFrame {

    private final FileEncryptionService fileService;
    private File selectedFile = null;

    // UI Components - Text Tab
    private JTextArea textInputArea;
    private JTextArea textOutputArea;
    private JPasswordField textPasswordField;
    private JLabel textPasswordStrengthLabel;
    private JProgressBar textPasswordStrengthBar;
    private JButton btnTextEncrypt;
    private JButton btnTextDecrypt;
    private JCheckBox textShowPasswordCheck;

    // UI Components - File Tab
    private JPanel fileDropPanel;
    private JLabel fileInfoLabel;
    private JPasswordField filePasswordField;
    private JButton btnFileSelect;
    private JButton btnFileEncrypt;
    private JButton btnFileDecrypt;
    private JProgressBar fileProgressBar;
    private JCheckBox fileShowPasswordCheck;

    // UI Components - Logs Tab
    private JTextArea logArea;
    private JComboBox<String> themeChooser;

    public EncryptionFrame() {
        this.fileService = new FileEncryptionService();
        
        setTitle("Lumina Cryptography Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 650);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null); // Center window

        // Main Container
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainContent);

        // Header Panel (App Banner)
        mainContent.add(createHeaderPanel(), BorderLayout.NORTH);

        // Center Panel (Tabbed view)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.putClientProperty("JTabbedPane.showTabSeparators", true);
        tabbedPane.addTab("Text Cryptography", createTextCryptoPanel());
        tabbedPane.addTab("File Cryptography", createFileCryptoPanel());
        tabbedPane.addTab("System Logs & Themes", createLogsSettingsPanel());
        mainContent.add(tabbedPane, BorderLayout.CENTER);

        // Footer Panel (StatusBar)
        mainContent.add(createFooterPanel(), BorderLayout.SOUTH);

        // Set initial validation
        updateTextPasswordStrength();
        logEvent("Application initialized successfully.");
    }

    // --- Panel Constructors ---

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(5, 5, 15, 5));

        JLabel titleLabel = new JLabel("LUMINA CRYPTOGRAPHY ENGINE");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(112, 101, 240)); // Slate blue/purple accent

        JLabel subtitleLabel = new JLabel("Authenticated AES-256 GCM Desktop Security Utility");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);

        JPanel textLayout = new JPanel(new GridLayout(2, 1, 2, 2));
        textLayout.add(titleLabel);
        textLayout.add(subtitleLabel);

        panel.add(textLayout, BorderLayout.WEST);
        return panel;
    }

    private JPanel createTextCryptoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Row 0: Inputs Labels
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5; gbc.weighty = 0.0;
        panel.add(new JLabel("Plaintext Input:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel("Ciphertext Output (Base64 Payload):"), gbc);

        // Row 1: Text Areas
        textInputArea = new JTextArea(8, 30);
        textInputArea.setLineWrap(true);
        textInputArea.setWrapStyleWord(true);
        JScrollPane inputScroll = new JScrollPane(textInputArea);

        textOutputArea = new JTextArea(8, 30);
        textOutputArea.setLineWrap(true);
        textOutputArea.setWrapStyleWord(true);
        textOutputArea.setEditable(false);
        JScrollPane outputScroll = new JScrollPane(textOutputArea);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.5; gbc.weighty = 0.6;
        panel.add(inputScroll, gbc);
        gbc.gridx = 1;
        panel.add(outputScroll, gbc);

        // Row 2: Password Label & Controls
        JPanel pwdPanel = new JPanel(new GridBagLayout());
        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.fill = GridBagConstraints.HORIZONTAL;
        pgbc.insets = new Insets(2, 2, 2, 2);

        pgbc.gridx = 0; pgbc.gridy = 0; pgbc.weightx = 0.0;
        pwdPanel.add(new JLabel("Password: "), pgbc);

        textPasswordField = new JPasswordField(15);
        pgbc.gridx = 1; pgbc.weightx = 1.0;
        pwdPanel.add(textPasswordField, pgbc);

        textShowPasswordCheck = new JCheckBox("Show");
        textShowPasswordCheck.addActionListener(e -> toggleShowPassword(textPasswordField, textShowPasswordCheck.isSelected()));
        pgbc.gridx = 2; pgbc.weightx = 0.0;
        pwdPanel.add(textShowPasswordCheck, pgbc);

        // Password Strength Indicator Row
        textPasswordStrengthBar = new JProgressBar(0, 4);
        textPasswordStrengthBar.setPreferredSize(new Dimension(100, 6));
        textPasswordStrengthLabel = new JLabel("Empty");
        textPasswordStrengthLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JPanel strengthLayout = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        strengthLayout.add(new JLabel("Strength: "));
        strengthLayout.add(textPasswordStrengthBar);
        strengthLayout.add(textPasswordStrengthLabel);

        pgbc.gridx = 1; pgbc.gridy = 1; pgbc.gridwidth = 2;
        pwdPanel.add(strengthLayout, pgbc);

        // Bind Password strength listener
        textPasswordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateTextPasswordStrength(); }
            public void removeUpdate(DocumentEvent e) { updateTextPasswordStrength(); }
            public void changedUpdate(DocumentEvent e) { updateTextPasswordStrength(); }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 0.0;
        panel.add(pwdPanel, gbc);

        // Row 3: Action Buttons
        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        
        btnTextEncrypt = new JButton("Encrypt Text");
        btnTextEncrypt.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTextEncrypt.putClientProperty("JButton.buttonType", "accent");
        btnTextEncrypt.addActionListener(this::handleTextEncrypt);

        btnTextDecrypt = new JButton("Decrypt Text");
        btnTextDecrypt.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTextDecrypt.addActionListener(this::handleTextDecrypt);

        JButton btnCopy = new JButton("Copy Output");
        btnCopy.addActionListener(e -> copyOutputToClipboard());

        JButton btnClear = new JButton("Clear All");
        btnClear.addActionListener(e -> clearTextTab());

        actionButtonPanel.add(btnTextEncrypt);
        actionButtonPanel.add(btnTextDecrypt);
        actionButtonPanel.add(btnCopy);
        actionButtonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weighty = 0.1;
        panel.add(actionButtonPanel, gbc);

        return panel;
    }

    private JPanel createFileCryptoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Row 0: Drag and Drop Panel Zone
        fileDropPanel = new JPanel(new GridBagLayout());
        fileDropPanel.setBorder(BorderFactory.createDashedBorder(UIManager.getColor("Button.focusedBorderColor"), 3, 5, 2, true));
        fileDropPanel.setBackground(UIManager.getColor("Panel.background"));
        fileDropPanel.setPreferredSize(new Dimension(0, 140));

        // Drag and Drop Text info
        fileInfoLabel = new JLabel("Drag & Drop File Here  or  Click Browse File", JLabel.CENTER);
        fileInfoLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        fileInfoLabel.setForeground(Color.GRAY);
        fileDropPanel.add(fileInfoLabel);

        // Configure DnD target
        fileDropPanel.setDropTarget(new DropTarget() {
            @SuppressWarnings("unchecked")
            public synchronized void drop(DropTargetDropEvent evt) {
                try {
                    evt.acceptDrop(DnDConstants.ACTION_COPY);
                    Transferable transferable = evt.getTransferable();
                    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        java.util.List<File> droppedFiles = (java.util.List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                        if (droppedFiles != null && !droppedFiles.isEmpty()) {
                            setFileSelected(droppedFiles.get(0));
                        }
                    }
                } catch (Exception ex) {
                    logEvent("Error handling dropped file: " + ex.getMessage());
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.5;
        panel.add(fileDropPanel, gbc);

        // Row 1: File selector trigger buttons
        JPanel browseLayout = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnFileSelect = new JButton("Browse File...");
        btnFileSelect.addActionListener(this::handleFileBrowse);
        browseLayout.add(btnFileSelect);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weighty = 0.0;
        panel.add(browseLayout, gbc);

        // Row 2: File password configurations
        JPanel filePwdPanel = new JPanel(new GridBagLayout());
        GridBagConstraints fpgbc = new GridBagConstraints();
        fpgbc.fill = GridBagConstraints.HORIZONTAL;
        fpgbc.insets = new Insets(3, 3, 3, 3);

        fpgbc.gridx = 0; fpgbc.gridy = 0; fpgbc.weightx = 0.0;
        filePwdPanel.add(new JLabel("Password:  "), fpgbc);

        filePasswordField = new JPasswordField(20);
        fpgbc.gridx = 1; fpgbc.weightx = 1.0;
        filePwdPanel.add(filePasswordField, fpgbc);

        fileShowPasswordCheck = new JCheckBox("Show");
        fileShowPasswordCheck.addActionListener(e -> toggleShowPassword(filePasswordField, fileShowPasswordCheck.isSelected()));
        fpgbc.gridx = 2; fpgbc.weightx = 0.0;
        filePwdPanel.add(fileShowPasswordCheck, fpgbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 0.0;
        panel.add(filePwdPanel, gbc);

        // Row 3: Progress indicators
        fileProgressBar = new JProgressBar(0, 100);
        fileProgressBar.setStringPainted(true);
        fileProgressBar.setVisible(false);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weighty = 0.0;
        panel.add(fileProgressBar, gbc);

        // Row 4: Execution Buttons
        JPanel fileActionButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        
        btnFileEncrypt = new JButton("Encrypt Selected File");
        btnFileEncrypt.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnFileEncrypt.putClientProperty("JButton.buttonType", "accent");
        btnFileEncrypt.addActionListener(this::handleFileEncrypt);

        btnFileDecrypt = new JButton("Decrypt Selected File");
        btnFileDecrypt.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnFileDecrypt.addActionListener(this::handleFileDecrypt);

        JButton btnFileClear = new JButton("Clear Selection");
        btnFileClear.addActionListener(e -> clearFileTab());

        fileActionButtons.add(btnFileEncrypt);
        fileActionButtons.add(btnFileDecrypt);
        fileActionButtons.add(btnFileClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weighty = 0.1;
        panel.add(fileActionButtons, gbc);

        return panel;
    }

    private JPanel createLogsSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Settings row (Top)
        JPanel settingsTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        settingsTop.add(new JLabel("Select UI Theme: "));

        String[] themes = {"Mac Dark Theme", "Mac Light Theme", "Flat Dark Theme", "Flat Light Theme"};
        themeChooser = new JComboBox<>(themes);
        themeChooser.addActionListener(this::handleThemeChange);
        settingsTop.add(themeChooser);

        panel.add(settingsTop, BorderLayout.NORTH);

        // Log Console Area (Center)
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setForeground(new Color(40, 180, 100)); // Dark cyber green font
        
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Live Activity Log"));
        panel.add(logScroll, BorderLayout.CENTER);

        // Clear logs button
        JButton btnClearLogs = new JButton("Clear Activity Logs");
        btnClearLogs.addActionListener(e -> logArea.setText(""));
        JPanel logBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logBottom.add(btnClearLogs);
        panel.add(logBottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(5, 5, 0, 5));
        
        JLabel versionLabel = new JLabel("v1.0.0 Stable");
        versionLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        versionLabel.setForeground(Color.GRAY);

        JLabel safetyLabel = new JLabel("🛡️ Standard Cryptographic Mode (AES-GCM Authenticated)");
        safetyLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        safetyLabel.setForeground(Color.GRAY);

        panel.add(versionLabel, BorderLayout.WEST);
        panel.add(safetyLabel, BorderLayout.EAST);
        return panel;
    }

    // --- Interactive Callbacks ---

    private void updateTextPasswordStrength() {
        char[] password = textPasswordField.getPassword();
        if (password.length == 0) {
            textPasswordStrengthBar.setValue(0);
            textPasswordStrengthBar.setForeground(Color.GRAY);
            textPasswordStrengthLabel.setText("Empty");
            return;
        }

        int score = 0;
        if (password.length >= 8) score++;
        if (password.length >= 12) score++;

        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        if (hasUpper) score++;
        if (hasDigit || hasSpecial) score++;

        textPasswordStrengthBar.setValue(score);

        switch (score) {
            case 1 -> {
                textPasswordStrengthBar.setForeground(Color.RED);
                textPasswordStrengthLabel.setText("Very Weak ❌");
            }
            case 2 -> {
                textPasswordStrengthBar.setForeground(Color.ORANGE);
                textPasswordStrengthLabel.setText("Weak ⚠️");
            }
            case 3 -> {
                textPasswordStrengthBar.setForeground(Color.YELLOW);
                textPasswordStrengthLabel.setText("Medium ⚡");
            }
            case 4 -> {
                textPasswordStrengthBar.setForeground(Color.GREEN);
                textPasswordStrengthLabel.setText("Strong ✨");
            }
            default -> {
                textPasswordStrengthBar.setForeground(Color.RED);
                textPasswordStrengthLabel.setText("Very Weak ❌");
            }
        }
    }

    private void toggleShowPassword(JPasswordField field, boolean show) {
        if (show) {
            field.setEchoChar((char) 0); // Expose raw chars
        } else {
            field.setEchoChar('•'); // Mask characters
        }
    }

    private void handleThemeChange(ActionEvent e) {
        String selection = (String) themeChooser.getSelectedItem();
        if (selection == null) return;

        try {
            switch (selection) {
                case "Mac Dark Theme" -> UIManager.setLookAndFeel(new FlatMacDarkLaf());
                case "Mac Light Theme" -> UIManager.setLookAndFeel(new FlatMacLightLaf());
                case "Flat Dark Theme" -> UIManager.setLookAndFeel(new FlatDarkLaf());
                case "Flat Light Theme" -> UIManager.setLookAndFeel(new FlatLightLaf());
            }
            SwingUtilities.updateComponentTreeUI(this);
            logEvent("Theme switched to: " + selection);
        } catch (Exception ex) {
            logEvent("Failed to switch visual theme: " + ex.getMessage());
        }
    }

    private void setFileSelected(File file) {
        if (file == null) return;
        this.selectedFile = file;
        String sizeStr = formatFileSize(file.length());
        fileInfoLabel.setText(String.format("📁 Selected: %s (%s)", file.getName(), sizeStr));
        fileInfoLabel.setForeground(UIManager.getColor("Button.focusedBorderColor"));
        logEvent("File selected: " + file.getAbsolutePath());
    }

    private void handleFileBrowse(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select File for Cryptography");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            setFileSelected(chooser.getSelectedFile());
        }
    }

    private void handleTextEncrypt(ActionEvent e) {
        String plainText = textInputArea.getText();
        char[] password = textPasswordField.getPassword();

        // Validations
        InputValidator.ValidationResult txtVal = InputValidator.validateText(plainText, "Plaintext input");
        if (!txtVal.isValid()) {
            showError(txtVal.getMessage());
            return;
        }

        InputValidator.ValidationResult pwdVal = InputValidator.validatePassword(password);
        if (!pwdVal.isValid()) {
            showError(pwdVal.getMessage());
            return;
        }

        try {
            String encrypted = CryptoUtils.encryptText(plainText, password);
            textOutputArea.setText(encrypted);
            logEvent("Text encrypted successfully (GCM-256).");
        } catch (Exception ex) {
            showError("Encryption failed: " + ex.getMessage());
            logEvent("Error: Encryption failed -> " + ex.getMessage());
        } finally {
            // Securely clean local password array references
            Arrays.fill(password, '0');
        }
    }

    private void handleTextDecrypt(ActionEvent e) {
        String cipherText = textInputArea.getText(); // User pastes cipher to input area to decrypt
        char[] password = textPasswordField.getPassword();

        InputValidator.ValidationResult txtVal = InputValidator.validateText(cipherText, "Ciphertext input");
        if (!txtVal.isValid()) {
            showError(txtVal.getMessage());
            return;
        }

        if (password == null || password.length == 0) {
            showError("Password cannot be empty.");
            return;
        }

        try {
            String decrypted = CryptoUtils.decryptText(cipherText.trim(), password);
            textOutputArea.setText(decrypted);
            logEvent("Text decrypted successfully.");
        } catch (javax.crypto.AEADBadTagException ex) {
            showError("Decryption Failed: Incorrect password or corrupted payload.");
            logEvent("Security: Integrity tag validation failed on text decryption.");
        } catch (Exception ex) {
            showError("Decryption failed: " + ex.getMessage());
            logEvent("Error: Decryption failed -> " + ex.getMessage());
        } finally {
            Arrays.fill(password, '0');
        }
    }

    private void handleFileEncrypt(ActionEvent e) {
        if (selectedFile == null) {
            showError("Please select or drop a file first.");
            return;
        }

        char[] password = filePasswordField.getPassword();
        InputValidator.ValidationResult pwdVal = InputValidator.validatePassword(password);
        if (!pwdVal.isValid()) {
            showError(pwdVal.getMessage());
            return;
        }

        setFileControlsEnabled(false);
        fileProgressBar.setValue(0);
        fileProgressBar.setVisible(true);
        logEvent("Starting asynchronous file encryption for " + selectedFile.getName());

        // SwingWorker thread processing to prevent GUI locking
        SwingWorker<File, Integer> worker = new SwingWorker<>() {
            @Override
            protected File doInBackground() throws Exception {
                return fileService.encryptFile(selectedFile, null, password, this::publish);
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                if (!chunks.isEmpty()) {
                    fileProgressBar.setValue(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                try {
                    File resultFile = get();
                    logEvent("File encrypted successfully: " + resultFile.getName());
                    JOptionPane.showMessageDialog(EncryptionFrame.this,
                            "File encrypted successfully!\nSaved as: " + resultFile.getName(),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFileTab();
                } catch (Exception ex) {
                    showError("File encryption failed: " + ex.getCause().getMessage());
                    logEvent("Error: File encryption failed -> " + ex.getCause().getMessage());
                } finally {
                    Arrays.fill(password, '0');
                    setFileControlsEnabled(true);
                    fileProgressBar.setVisible(false);
                }
            }
        };

        worker.execute();
    }

    private void handleFileDecrypt(ActionEvent e) {
        if (selectedFile == null) {
            showError("Please select or drop a file first.");
            return;
        }

        char[] password = filePasswordField.getPassword();
        if (password == null || password.length == 0) {
            showError("Password cannot be empty.");
            return;
        }

        setFileControlsEnabled(false);
        fileProgressBar.setValue(0);
        fileProgressBar.setVisible(true);
        logEvent("Starting asynchronous file decryption for " + selectedFile.getName());

        SwingWorker<File, Integer> worker = new SwingWorker<>() {
            @Override
            protected File doInBackground() throws Exception {
                return fileService.decryptFile(selectedFile, null, password, this::publish);
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                if (!chunks.isEmpty()) {
                    fileProgressBar.setValue(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                try {
                    File resultFile = get();
                    logEvent("File decrypted successfully: " + resultFile.getName());
                    JOptionPane.showMessageDialog(EncryptionFrame.this,
                            "File decrypted successfully!\nSaved as: " + resultFile.getName(),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFileTab();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof javax.crypto.AEADBadTagException) {
                        showError("Decryption Failed: Incorrect password or tampered file.");
                        logEvent("Security: GCM tag validation failed on file decryption.");
                    } else {
                        showError("File decryption failed: " + cause.getMessage());
                        logEvent("Error: File decryption failed -> " + cause.getMessage());
                    }
                } finally {
                    Arrays.fill(password, '0');
                    setFileControlsEnabled(true);
                    fileProgressBar.setVisible(false);
                }
            }
        };

        worker.execute();
    }

    private void copyOutputToClipboard() {
        String text = textOutputArea.getText();
        if (text == null || text.isEmpty()) {
            showError("Nothing to copy. Process some text first!");
            return;
        }
        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        logEvent("Copied encrypted text result to system clipboard.");
    }

    private void clearTextTab() {
        textInputArea.setText("");
        textOutputArea.setText("");
        textPasswordField.setText("");
        textShowPasswordCheck.setSelected(false);
        textPasswordField.setEchoChar('•');
        updateTextPasswordStrength();
    }

    private void clearFileTab() {
        selectedFile = null;
        fileInfoLabel.setText("Drag & Drop File Here  or  Click Browse File");
        fileInfoLabel.setForeground(Color.GRAY);
        filePasswordField.setText("");
        fileShowPasswordCheck.setSelected(false);
        filePasswordField.setEchoChar('•');
        fileProgressBar.setValue(0);
        fileProgressBar.setVisible(false);
    }

    private void setFileControlsEnabled(boolean enabled) {
        btnFileSelect.setEnabled(enabled);
        btnFileEncrypt.setEnabled(enabled);
        btnFileDecrypt.setEnabled(enabled);
        filePasswordField.setEnabled(enabled);
        fileShowPasswordCheck.setEnabled(enabled);
    }

    private void logEvent(String msg) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        logArea.append(String.format("[%s] %s\n", timestamp, msg));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Check / Security Warning", JOptionPane.WARNING_MESSAGE);
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}

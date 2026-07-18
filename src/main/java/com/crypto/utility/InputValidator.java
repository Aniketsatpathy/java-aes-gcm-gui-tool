package com.crypto.utility;

import java.io.File;

/**
 * Utility class for validating inputs before executing cryptographic operations.
 */
public class InputValidator {

    /**
     * Represents the result of a validation check.
     */
    public static class ValidationResult {
        private final boolean isValid;
        private final String message;

        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }

        public boolean isValid() {
            return isValid;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Validates that the input text is not empty or null.
     */
    public static ValidationResult validateText(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            return new ValidationResult(false, fieldName + " cannot be empty.");
        }
        return new ValidationResult(true, "Valid");
    }

    /**
     * Validates that the password meets minimum complexity constraints.
     */
    public static ValidationResult validatePassword(char[] password) {
        if (password == null || password.length == 0) {
            return new ValidationResult(false, "Password field is empty.");
        }
        if (password.length < 8) {
            return new ValidationResult(false, "Password must be at least 8 characters long for security.");
        }
        
        boolean hasUppercase = false;
        boolean hasDigit = false;
        
        for (char c : password) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        
        if (!hasUppercase || !hasDigit) {
            return new ValidationResult(false, "Password should contain at least one uppercase letter and one digit.");
        }
        
        return new ValidationResult(true, "Valid");
    }

    /**
     * Validates a selected file path for encryption.
     */
    public static ValidationResult validateFileForEncryption(File file) {
        if (file == null) {
            return new ValidationResult(false, "No file selected.");
        }
        if (!file.exists()) {
            return new ValidationResult(false, "Selected file does not exist: " + file.getAbsolutePath());
        }
        if (file.isDirectory()) {
            return new ValidationResult(false, "Directories cannot be encrypted directly. Please select a file.");
        }
        if (!file.canRead()) {
            return new ValidationResult(false, "Cannot read selected file. Permission denied.");
        }
        if (file.length() == 0) {
            return new ValidationResult(false, "Selected file is empty.");
        }
        return new ValidationResult(true, "Valid");
    }

    /**
     * Validates a selected file path for decryption.
     */
    public static ValidationResult validateFileForDecryption(File file) {
        ValidationResult basicCheck = validateFileForEncryption(file);
        if (!basicCheck.isValid()) {
            return basicCheck;
        }
        // Additional GCM check can go here
        return new ValidationResult(true, "Valid");
    }
}

package com.crypto.service;

import com.crypto.crypto.CryptoUtils;
import com.crypto.utility.InputValidator;
import java.io.File;

/**
 * Service class that handles file input/output routing, output path generation,
 * validation, and coordinates with the CryptoUtils core.
 */
public class FileEncryptionService {

    public static final String ENCRYPTED_EXTENSION = ".enc";

    /**
     * Encrypts the source file and saves the result in the target directory (or same directory if null).
     * @return The created encrypted file.
     */
    public File encryptFile(File srcFile, File targetDir, char[] password, CryptoUtils.ProgressListener listener) throws Exception {
        // Validate source file
        InputValidator.ValidationResult validation = InputValidator.validateFileForEncryption(srcFile);
        if (!validation.isValid()) {
            throw new IllegalArgumentException(validation.getMessage());
        }

        // Generate output file path
        File parentDir = (targetDir != null && targetDir.isDirectory()) ? targetDir : srcFile.getParentFile();
        String outName = srcFile.getName() + ENCRYPTED_EXTENSION;
        File outFile = new File(parentDir, outName);

        // Prevent overwriting the original file
        if (outFile.getCanonicalPath().equals(srcFile.getCanonicalPath())) {
            throw new IllegalArgumentException("Output path cannot be identical to input path.");
        }

        // Perform streaming encryption
        CryptoUtils.encryptFile(srcFile, outFile, password, listener);
        
        return outFile;
    }

    /**
     * Decrypts the source file and saves the restored result.
     * @return The decrypted file.
     */
    public File decryptFile(File srcFile, File targetDir, char[] password, CryptoUtils.ProgressListener listener) throws Exception {
        // Validate source file
        InputValidator.ValidationResult validation = InputValidator.validateFileForDecryption(srcFile);
        if (!validation.isValid()) {
            throw new IllegalArgumentException(validation.getMessage());
        }

        // Generate output file path
        File parentDir = (targetDir != null && targetDir.isDirectory()) ? targetDir : srcFile.getParentFile();
        String srcName = srcFile.getName();
        String outName;

        if (srcName.endsWith(ENCRYPTED_EXTENSION)) {
            outName = srcName.substring(0, srcName.length() - ENCRYPTED_EXTENSION.length());
        } else {
            outName = "decrypted_" + srcName;
        }

        File outFile = new File(parentDir, outName);

        // Prevent overwriting the original file
        if (outFile.getCanonicalPath().equals(srcFile.getCanonicalPath())) {
            throw new IllegalArgumentException("Output path cannot be identical to input path.");
        }

        // Perform streaming decryption
        CryptoUtils.decryptFile(srcFile, outFile, password, listener);

        return outFile;
    }
}

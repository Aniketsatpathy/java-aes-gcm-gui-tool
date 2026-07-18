package com.crypto.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

/**
 * Utility class providing core cryptography functions including PBKDF2 key derivation
 * and AES-256 GCM authenticated encryption/decryption for both text and file streams.
 */
public class CryptoUtils {

    // Cryptographic Parameters
    private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String ENCRYPTION_ALGORITHM = "AES";
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    
    private static final int AES_KEY_SIZE_BITS = 256;
    private static final int PBKDF2_ITERATIONS = 600000;
    private static final int SALT_SIZE_BYTES = 16;
    private static final int GCM_IV_SIZE_BYTES = 12;
    private static final int GCM_TAG_SIZE_BITS = 128;
    
    // File format magic bytes to verify integrity of encrypted file header
    private static final byte[] MAGIC_BYTES = "JENC".getBytes(StandardCharsets.US_ASCII);
    
    private static final int BUFFER_SIZE = 8192; // 8KB buffer

    /**
     * Interface for tracking file encryption/decryption progress.
     */
    public interface ProgressListener {
        void onProgress(int percentage);
    }

    /**
     * Derives a cryptographically strong 256-bit AES key from a password and salt.
     */
    private static SecretKey deriveKey(char[] password, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, AES_KEY_SIZE_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGORITHM);
        byte[] tmp = factory.generateSecret(spec).getEncoded();
        try {
            return new SecretKeySpec(tmp, ENCRYPTION_ALGORITHM);
        } finally {
            // Overwrite temporary raw key bytes to clean memory
            Arrays.fill(tmp, (byte) 0);
            spec.clearPassword();
        }
    }

    /**
     * Encrypts plaintext string using AES-GCM-256 with PBKDF2.
     * Output format: Base64(salt):Base64(iv):Base64(ciphertext)
     */
    public static String encryptText(String plaintext, char[] password) throws Exception {
        if (plaintext == null || password == null || password.length == 0) {
            throw new IllegalArgumentException("Plaintext and password must not be empty");
        }

        SecureRandom random = SecureRandom.getInstanceStrong();
        
        // Generate random salt and IV
        byte[] salt = new byte[SALT_SIZE_BYTES];
        byte[] iv = new byte[GCM_IV_SIZE_BYTES];
        random.nextBytes(salt);
        random.nextBytes(iv);

        // Derive key
        SecretKey key = deriveKey(password, salt);

        // Configure Cipher
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_SIZE_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // Encrypt
        byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = cipher.doFinal(plaintextBytes);

        // Encode outputs
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        String encodedIv = Base64.getEncoder().encodeToString(iv);
        String encodedCiphertext = Base64.getEncoder().encodeToString(ciphertext);

        // Return combined text payload
        return encodedSalt + ":" + encodedIv + ":" + encodedCiphertext;
    }

    /**
     * Decrypts ciphertext formatted as Base64(salt):Base64(iv):Base64(ciphertext).
     */
    public static String decryptText(String combinedCiphertext, char[] password) throws Exception {
        if (combinedCiphertext == null || password == null || password.length == 0) {
            throw new IllegalArgumentException("Ciphertext and password must not be empty");
        }

        String[] parts = combinedCiphertext.split(":");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid encrypted text format. Expected Salt:IV:Ciphertext");
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] iv = Base64.getDecoder().decode(parts[1]);
        byte[] ciphertext = Base64.getDecoder().decode(parts[2]);

        // Derive key using extracted salt
        SecretKey key = deriveKey(password, salt);

        // Configure Cipher
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_SIZE_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        // Decrypt and verify integrity
        byte[] decryptedBytes = cipher.doFinal(ciphertext);
        
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * Encrypts a file block-by-block using AES-GCM-256 and streams the output to disk.
     */
    public static void encryptFile(File inputFile, File outputFile, char[] password, ProgressListener listener) throws Exception {
        if (!inputFile.exists() || !inputFile.isFile()) {
            throw new FileNotFoundException("Input file not found: " + inputFile.getAbsolutePath());
        }

        SecureRandom random = SecureRandom.getInstanceStrong();
        
        // Generate random salt and IV
        byte[] salt = new byte[SALT_SIZE_BYTES];
        byte[] iv = new byte[GCM_IV_SIZE_BYTES];
        random.nextBytes(salt);
        random.nextBytes(iv);

        // Derive key
        SecretKey key = deriveKey(password, salt);

        // Configure Cipher
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_SIZE_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        long totalBytes = inputFile.length();
        long processedBytes = 0;

        try (FileInputStream in = new FileInputStream(inputFile);
             FileOutputStream out = new FileOutputStream(outputFile)) {

            // Write File Header: Magic Bytes + Salt + IV
            out.write(MAGIC_BYTES);
            out.write(salt);
            out.write(iv);

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                byte[] outputBytes = cipher.update(buffer, 0, bytesRead);
                if (outputBytes != null) {
                    out.write(outputBytes);
                }
                processedBytes += bytesRead;
                if (listener != null && totalBytes > 0) {
                    listener.onProgress((int) ((processedBytes * 100) / totalBytes));
                }
            }

            // finalize encryption and write the GCM authentication tag
            byte[] finalBytes = cipher.doFinal();
            if (finalBytes != null) {
                out.write(finalBytes);
            }

            if (listener != null) {
                listener.onProgress(100);
            }
        }
    }

    /**
     * Decrypts an encrypted file using the derived key and validates its GCM authentication tag.
     */
    public static void decryptFile(File inputFile, File outputFile, char[] password, ProgressListener listener) throws Exception {
        if (!inputFile.exists() || !inputFile.isFile()) {
            throw new FileNotFoundException("Encrypted file not found: " + inputFile.getAbsolutePath());
        }

        long totalBytes = inputFile.length();
        
        // Calculate header size: Magic Bytes + Salt + IV
        int headerSize = MAGIC_BYTES.length + SALT_SIZE_BYTES + GCM_IV_SIZE_BYTES;
        if (totalBytes < headerSize) {
            throw new IllegalArgumentException("Invalid file format: File size is smaller than expected headers");
        }

        try (FileInputStream in = new FileInputStream(inputFile);
             FileOutputStream out = new FileOutputStream(outputFile)) {

            // 1. Verify Magic Bytes
            byte[] magic = new byte[MAGIC_BYTES.length];
            if (in.read(magic) != magic.length || !Arrays.equals(magic, MAGIC_BYTES)) {
                throw new IllegalArgumentException("Invalid file format: Magic bytes mismatch (not encrypted by this app)");
            }

            // 2. Read Salt
            byte[] salt = new byte[SALT_SIZE_BYTES];
            if (in.read(salt) != salt.length) {
                throw new IOException("Failed to read salt from file header");
            }

            // 3. Read IV
            byte[] iv = new byte[GCM_IV_SIZE_BYTES];
            if (in.read(iv) != iv.length) {
                throw new IOException("Failed to read IV from file header");
            }

            // 4. Derive key
            SecretKey key = deriveKey(password, salt);

            // 5. Configure Cipher
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_SIZE_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            long cryptoSize = totalBytes - headerSize;
            long processedBytes = 0;

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                byte[] outputBytes = cipher.update(buffer, 0, bytesRead);
                if (outputBytes != null) {
                    out.write(outputBytes);
                }
                processedBytes += bytesRead;
                if (listener != null && cryptoSize > 0) {
                    listener.onProgress((int) ((processedBytes * 100) / cryptoSize));
                }
            }

            // 6. finalize decryption and verify the auth tag
            byte[] finalBytes = cipher.doFinal();
            if (finalBytes != null) {
                out.write(finalBytes);
            }

            if (listener != null) {
                listener.onProgress(100);
            }
        }
    }
}

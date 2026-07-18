package com.crypto;

import com.crypto.crypto.CryptoUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.crypto.AEADBadTagException;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated Unit Test Suite for verify correctness of CryptoUtils engine.
 */
public class CryptoUtilsTest {

    private char[] correctPassword;
    private char[] wrongPassword;
    private String samplePlaintext;

    @BeforeEach
    void setUp() {
        correctPassword = "SecurePassword123!".toCharArray();
        wrongPassword = "WrongPassword999!".toCharArray();
        samplePlaintext = "This is a highly secret data block that needs to be encrypted using AES-GCM.";
    }

    @AfterEach
    void tearDown() {
        Arrays.fill(correctPassword, '0');
        Arrays.fill(wrongPassword, '0');
    }

    @Test
    void testTextEncryptionDecryptionSuccess() throws Exception {
        // Encrypt
        String ciphertext = CryptoUtils.encryptText(samplePlaintext, correctPassword);
        assertNotNull(ciphertext);
        assertNotEquals(samplePlaintext, ciphertext);
        
        // Decrypt
        String decrypted = CryptoUtils.decryptText(ciphertext, correctPassword);
        assertEquals(samplePlaintext, decrypted);
    }

    @Test
    void testTextDecryptionWithWrongPasswordFails() throws Exception {
        String ciphertext = CryptoUtils.encryptText(samplePlaintext, correctPassword);
        assertNotNull(ciphertext);

        // Attempt decryption with wrong password, should throw AEADBadTagException or associated crypto exception
        assertThrows(AEADBadTagException.class, () -> {
            CryptoUtils.decryptText(ciphertext, wrongPassword);
        });
    }

    @Test
    void testIvSaltUniqueness() throws Exception {
        String cipherText1 = CryptoUtils.encryptText(samplePlaintext, correctPassword);
        String cipherText2 = CryptoUtils.encryptText(samplePlaintext, correctPassword);

        // Even with same text & password, cipher results must differ due to unique salts & IVs
        assertNotEquals(cipherText1, cipherText2);
    }

    @Test
    void testFileEncryptionDecryption(@TempDir Path tempDir) throws Exception {
        // Create a temporary sample file
        Path originalFilePath = tempDir.resolve("original.txt");
        byte[] originalContent = "Some secret data inside file stream to check AES-GCM correctness.".getBytes();
        Files.write(originalFilePath, originalContent);

        File originalFile = originalFilePath.toFile();
        File encryptedFile = tempDir.resolve("encrypted.enc").toFile();
        File decryptedFile = tempDir.resolve("decrypted.txt").toFile();

        // 1. Encrypt File
        CryptoUtils.encryptFile(originalFile, encryptedFile, correctPassword, null);
        assertTrue(encryptedFile.exists());
        assertTrue(encryptedFile.length() > originalFile.length()); // Account for header & tag sizes

        // 2. Decrypt File
        CryptoUtils.decryptFile(encryptedFile, decryptedFile, correctPassword, null);
        assertTrue(decryptedFile.exists());
        assertEquals(originalFile.length(), decryptedFile.length());

        // Compare content byte-by-byte
        byte[] decryptedContent = Files.readAllBytes(decryptedFile.toPath());
        assertArrayEquals(originalContent, decryptedContent);
    }

    @Test
    void testFileDecryptionWithWrongPasswordFails(@TempDir Path tempDir) throws Exception {
        Path originalFilePath = tempDir.resolve("original.txt");
        byte[] originalContent = "Sensitive data stream".getBytes();
        Files.write(originalFilePath, originalContent);

        File originalFile = originalFilePath.toFile();
        File encryptedFile = tempDir.resolve("encrypted.enc").toFile();
        File decryptedFile = tempDir.resolve("decrypted.txt").toFile();

        // Encrypt File
        CryptoUtils.encryptFile(originalFile, encryptedFile, correctPassword, null);

        // Attempt Decrypt with wrong password
        assertThrows(Exception.class, () -> {
            CryptoUtils.decryptFile(encryptedFile, decryptedFile, wrongPassword, null);
        });
    }
}

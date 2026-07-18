# Lumina Cryptography Engine (AES-256 GCM GUI Utility)

An industry-standard, desktop application built in Java Swing designed for high-security file and text cryptography.

---

## 1. Project Overview
Lumina Cryptography Engine is a desktop utility that allows users to encrypt and decrypt sensitive text and local files securely. Built on top of the native Java Runtime Environment and styled with modern dark aesthetics (FlatLaf), it bridges rigorous backend security protocols with a clean, drag-and-drop client layout.

## 2. Problem Statement
In modern environments, sharing credentials, tokens, or files over local networks or public communication layers (Slack, email, cloud drives) exposes sensitive data to interception and data theft. Many existing utilities rely on legacy, broken cryptosystems (e.g., standard AES in ECB mode, or simple Caesar ciphers) that do not verify integrity. Lumina solves this by implementing authenticated symmetric encryption, making data unreadable to unauthorized parties and immediately detecting any tampering.

## 3. Industry Relevance
Authenticated encryption with key derivation is a mandatory standard in modern software teams, compliance structures (HIPAA, PCI-DSS, GDPR), financial transactions, and secure enterprise communications. This project demonstrates applied cryptography, secure memory disposal, multi-threaded file handling, and interactive desktop application design.

## 4. Java Concepts Used
- **Java Cryptography Architecture (JCA)**: Utilizing `javax.crypto.Cipher` and `SecretKeyFactory` for AES and PBKDF2 operations.
- **Asynchronous GUI Programming**: Using `SwingWorker` to offload heavy disk read/write encryption processes from the Event Dispatch Thread (EDT).
- **Object-Oriented Design**: Encapsulating validation schemas in `InputValidator` and cryptographic functions in stateless helper classes.
- **File System Handling**: Utilizing streaming buffers (`FileInputStream` / `FileOutputStream`) to maintain a flat memory profile during file operations.

## 5. Features
- **AES-GCM-256 Authenticated Encryption**: Appends a 128-bit authentication tag, making the payload immune to ciphertext modification attacks.
- **PBKDF2 Key Derivation**: Applies 600,000 iterations of HMAC-SHA256 with random salts to derive cryptographic keys.
- **Interactive Drag & Drop**: Visual file import panel with drag-and-drop transfer listeners.
- **Memory Zeroing**: Overwrites password arrays (`char[]`) with zeros immediately after key derivation to mitigate memory-scraping attacks.
- **Theme Engine**: Real-time look-and-feel switching.
- **Log Panel**: Live audit logging console.

## 6. Encryption/Decryption Data Lifecycle
```
Plaintext/File Input
        │
        ▼
Generate CSPRNG Salt & IV
        │
        ▼
Derive AES-256 Key (PBKDF2)
        │
        ▼
Configure AES-GCM-256 Cipher
        │
        ▼
Process data blocks (append Tag)
        │
        ▼
Format Output (Base64 string OR Header-prepended File)
```

## 7. Architecture Block Diagram
```
┌────────────────────────┐      ┌────────────────────────┐
│   EncryptionFrame      │◄────►│   InputValidator       │
│   (Swing View/EDT)     │      │   (Sanitizer checks)   │
└──────────┬─────────────┘      └────────────────────────┘
           │ (Spawns worker)
           ▼
┌────────────────────────┐      ┌────────────────────────┐
│   FileCryptoWorker     │◄────►│   FileEncryptionService│
│   (Background thread)  │      │   (Path configurations)│
└────────────────────────┘      └──────────┬─────────────┘
                                           │ (Delegates)
                                           ▼
                                ┌────────────────────────┐
                                │   CryptoUtils          │
                                │   (Cipher core engine) │
                                └────────────────────────┘
```

## 8. Folder Structure
```
Encryption-Decryption-Tool-Java-GUI/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── crypto/
│   │               ├── main/         # Application entry point
│   │               ├── gui/          # UI frame layout and controls
│   │               ├── crypto/       # Core cryptosystem methods (GCM/PBKDF2)
│   │               ├── service/      # Background threads (SwingWorker)
│   │               └── utility/      # Input validations & checks
│   └── test/
│       └── java/
│           └── com/
│               └── crypto/           # JUnit test cases
├── Preparation/                      # Local interview study guides (ignored)
├── sample_files/                     # Text files for sandbox testing
├── encrypted_files/                  # Encrypted outputs (.enc)
├── decrypted_files/                  # Restored outputs
├── outputs/                          # Logs or saved ciphertexts
├── screenshots/                      # GUI visual layout logs
└── pom.xml                           # Maven dependencies (FlatLaf, JUnit)
```

## 9. Local Storage Approach
- **No Password Retention**: The application maintains a zero-knowledge architecture. Secrets are never saved to disk.
- **Binary Header Structure**: Encrypted files are saved to disk with a custom header layout:
  - Magic Bytes: `JENC` (4 bytes)
  - Salt: Cryptographic Salt (16 bytes)
  - IV: Initialization Vector (12 bytes)
  - Ciphertext: Appended with GCM Auth Tag.

## 10. How to Run
Ensure you have JDK 17+ and Maven installed:
```bash
# 1. Compile and Run using Maven
mvn compile exec:java

# 2. Package into a single executable JAR
mvn clean package
java -jar target/encryption-decryption-tool-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## 11. Sample Panel Guide
- **Text Tab**: Two main columns (Plaintext left, Ciphertext right) with password fields and control buttons at the bottom.
- **File Tab**: Large center box for drag-and-drop interaction, a file browser button, a password field, progress bar, and encryption/decryption execution buttons.

## 12. Sample Output
### Text Encryption payload:
```text
qDESVCnsEmEopOgzoVqcyQ==:eo4UDGleoSnBhgM:jFghr0wVIKolgfACz/tnq0/2hObCTV+z3sNJHIHErwq+PUwRM4P/Kk4QVhrpy1lPeHXiHvwojcZ94yDVIEVo=
```

## 13. Screenshots

Here is the visual showcase of the application interface:

### File Encryption View
![File Encryption](screenshots/Encryption_functionality.png)

### File Decryption View
![File Decryption](screenshots/Decryption_Functionality.png)

## 14. Limitations
- **No Password Recovery**: If a user forgets their password, the data is permanently lost.
- **System Memory**: Though keys are zeroed, OS swap space or unmanaged JVM objects can theoretically cache data under debugger inspection.

## 15. Future Improvements
- **Argon2 Key Derivation**: Upgrade KDF from PBKDF2 to memory-hard Argon2id.
- **Asymmetric Support**: Add RSA/ECC key pair generation for secure key exchanges.
- **Key Rotation**: Implement key rotation schemas for enterprise storage.

## 16. Learning Outcomes
- Implementing authenticated encryption standards (AES-GCM).
- Mitigating RAM-scraping security vulnerabilities in Java.
- Offloading EDT tasks to manage responsive Swing applications.
- Design systems using FlatLaf.

## 17. Author Section
Developed as an Industry-Oriented Capstone project demonstrating Applied Cryptography and Java Software Engineering.

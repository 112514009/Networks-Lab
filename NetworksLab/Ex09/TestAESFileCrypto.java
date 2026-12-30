// Import SecretKey to hold the generated AES encryption key
import javax.crypto.SecretKey;
// Import File to reference the plaintext, encrypted, and decrypted files
import java.io.File;

public class TestAESFileCrypto {
    // Program entry point
    public static void main(String[] args) {
        // Create an instance of AESFileCrypto to access file encryption and decryption methods
        AESFileCrypto aesCrypto = new AESFileCrypto();

        // Define file handles for the input plaintext, encrypted output, and decrypted output
        File plain = new File("plaintext.txt");
        File enc = new File("encrypted.dat");
        File dec = new File("decrypted.txt");

        try {
            // Create a sample plaintext file with test content
            aesCrypto.createSampleFile(plain, "Confidential Network Security Payload - Lab 19.");
            // Generate a fresh 128-bit AES secret key
            SecretKey key = aesCrypto.generateKey();

            // Encrypt plaintext.txt and write the IV + ciphertext to encrypted.dat
            aesCrypto.encryptFile(plain, enc, key);
            // Confirm creation of the encrypted file
            System.out.println("Encrypted file created: " + enc.getName());

            // Decrypt encrypted.dat back into decrypted.txt using the same secret key
            aesCrypto.decryptFile(enc, dec, key);
            // Confirm creation of the decrypted file
            System.out.println("Decrypted file created: " + dec.getName());
        } catch (Exception e) {
            // Print any encryption, decryption, or file I/O error to standard error
            System.err.println("AES File Crypto Failed: " + e.getMessage());
        }
    }
}
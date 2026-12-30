import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.security.*;

/**
 * Utility class for encrypting and decrypting local files using
 * AES-128 in CBC mode with PKCS5 padding.
 *
 * <p>Stores a freshly generated 16-byte random IV at the beginning of the encrypted
 * output file so {@link #decryptFile(File, File, SecretKey)} can recover it before
 * decrypting the remaining data stream.
 */
public class AESFileCrypto {
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE = 128;
    private static final int IV_SIZE = 16;

    /**
     * Writes sample text content to a local file for testing file encryption.
     *
     * @param file the destination {@link File} to create or overwrite
     * @param content the text line to write into the file
     * @throws IOException if the file cannot be created or written to
     */
    public void createSampleFile(File file, String content) throws IOException {
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println(content);
        }
    }

    /**
     * Generates a new random 128-bit AES secret key.
     *
     * @return a newly generated {@link SecretKey} for AES encryption and decryption
     * @throws NoSuchAlgorithmException if the AES algorithm is not available in the JVM
     */
    public SecretKey generateKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(KEY_SIZE);
        return keyGen.generateKey();
    }

    /**
     * Encrypts an input file and writes the 16-byte random IV followed by the
     * encrypted bytes to the output file.
     *
     * @param inputFile the source plaintext {@link File} to encrypt
     * @param outputFile the destination {@link File} that will store the IV header and ciphertext
     * @param key the AES {@link SecretKey} used for encryption
     * @throws GeneralSecurityException if cipher initialization fails
     * @throws IOException if an error occurs while reading or writing either file
     */
    public void encryptFile(File inputFile, File outputFile, SecretKey key)
            throws GeneralSecurityException, IOException {
        byte[] iv = generateRandomIv();
        Cipher cipher = initCipher(Cipher.ENCRYPT_MODE, key, iv);

        try (
            FileOutputStream fos = new FileOutputStream(outputFile);
            FileInputStream fis = new FileInputStream(inputFile)
        ) {
            fos.write(iv);
            try (CipherOutputStream cos = new CipherOutputStream(fos, cipher)) {
                transferStreams(fis, cos);
            }
        }
    }

    /**
     * Decrypts a file previously created by {@link #encryptFile(File, File, SecretKey)}.
     * Reads the leading 16-byte IV header and writes the decrypted bytes to the output file.
     *
     * @param encryptedFile the source encrypted {@link File} containing the IV header and ciphertext
     * @param decryptedFile the destination {@link File} for the recovered plaintext
     * @param key the same AES {@link SecretKey} that was used during encryption
     * @throws GeneralSecurityException if cipher initialization or decryption fails
     * @throws IOException if the IV header is missing/invalid or a file I/O error occurs
     */
    public void decryptFile(File encryptedFile, File decryptedFile, SecretKey key)
            throws GeneralSecurityException, IOException {
        try (FileInputStream fis = new FileInputStream(encryptedFile)) {
            byte[] iv = readIvHeader(fis);
            Cipher cipher = initCipher(Cipher.DECRYPT_MODE, key, iv);

            try (
                CipherInputStream cis = new CipherInputStream(fis, cipher);
                FileOutputStream fos = new FileOutputStream(decryptedFile)
            ) {
                transferStreams(cis, fos);
            }
        }
    }

    /**
     * Generates a cryptographically strong random 16-byte initialization vector (IV).
     *
     * @return a 16-byte array filled with random bytes
     */
    private byte[] generateRandomIv() {
        byte[] iv = new byte[IV_SIZE];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * Reads the leading 16-byte IV header from the start of an encrypted input stream.
     *
     * @param in the open {@link InputStream} positioned at the start of the encrypted file
     * @return the 16-byte initialization vector
     * @throws IOException if fewer than 16 bytes can be read from the stream
     */
    private byte[] readIvHeader(InputStream in) throws IOException {
        byte[] iv = new byte[IV_SIZE];
        if (in.read(iv) != IV_SIZE) {
            throw new IOException("Invalid IV header");
        }
        return iv;
    }

    /**
     * Initializes an AES/CBC/PKCS5Padding {@link Cipher} in either encrypt or decrypt mode.
     *
     * @param mode {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @param key the AES {@link SecretKey}
     * @param iv the 16-byte initialization vector
     * @return the initialized {@link Cipher} instance
     * @throws GeneralSecurityException if the transformation is unavailable or key/IV are invalid
     */
    private Cipher initCipher(int mode, SecretKey key, byte[] iv) throws GeneralSecurityException {
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(mode, key, ivSpec);
        return cipher;
    }

    /**
     * Copies bytes from an input stream to an output stream in 4 KB (4096-byte) chunks
     * until end-of-stream is reached.
     *
     * @param in the source {@link InputStream}
     * @param out the destination {@link OutputStream}
     * @throws IOException if an I/O error occurs while reading or writing
     */
    private void transferStreams(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }
}
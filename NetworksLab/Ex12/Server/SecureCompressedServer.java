import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.*;
import java.util.zip.GZIPOutputStream;

/**
 * Single-threaded TCP server that serves requested files after compressing them
 * with GZIP and encrypting them with AES-128-CBC (PKCS5 padding).
 *
 * <p>Pairs with {@code SecureCompressedClient}. For each found file, transmits an
 * availability flag ({@code true}), a freshly generated 16-byte random IV, the
 * encrypted payload length, and the encrypted-compressed bytes.
 */
public class SecureCompressedServer {
    private static final byte[] KEY_BYTES = "SecNetLab2026Key".getBytes(StandardCharsets.UTF_8);
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int IV_SIZE = 16;

    private final ServerSocket serverSocket;
    private final int port;

    /**
     * Binds a new {@link ServerSocket} to the specified local TCP port.
     *
     * @param port the TCP port number to listen on (e.g., {@code 5050})
     * @throws IOException if the port is already in use or the socket cannot be opened
     */
    public SecureCompressedServer(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(port);
    }

    /**
     * Creates or overwrites a UTF-8 sample file on the server's local disk for testing.
     *
     * @param fileName the path or name of the file to create (e.g., {@code "secret_report.txt"})
     * @param content the text content to write into the file
     * @throws IOException if the file cannot be created or written to
     */
    public void prepareSampleFile(String fileName, String content) throws IOException {
        Files.write(new File(fileName).toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Starts an infinite accept loop that waits for incoming client connections
     * and processes each request sequentially via {@link #handleClient(Socket)}.
     *
     * @throws Exception if a socket accept, compression, encryption, or I/O error occurs
     */
    public void start() throws Exception {
        System.out.println("Secure Compressed File Server listening on port " + port + "...");
        while (true) {
            try (Socket socket = serverSocket.accept()) {
                handleClient(socket);
            }
        }
    }

    /**
     * Closes the listening {@link ServerSocket} if it is still open.
     * Logs any {@link IOException} to standard error instead of rethrowing it.
     */
    public void close() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server socket: " + e.getMessage());
        }
    }

    /**
     * Reads the requested filename from the client, verifies the file exists,
     * compresses and encrypts its bytes, and transmits the availability flag, IV,
     * payload length, and ciphertext back over the socket.
     *
     * @param socket the accepted client {@link Socket}
     * @throws Exception if reading, compressing, encrypting, or transmitting the file fails
     */
    private void handleClient(Socket socket) throws Exception {
        try (
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream())
        ) {
            String requestedFile = dis.readUTF();
            File file = new File(requestedFile);
            if (!file.exists()) {
                dos.writeBoolean(false);
                return;
            }
            dos.writeBoolean(true);

            byte[] rawBytes = Files.readAllBytes(file.toPath());
            byte[] compressedData = compressBytes(rawBytes);

            byte[] iv = generateRandomIv();
            byte[] encryptedPayload = encryptBytes(compressedData, iv);

            dos.write(iv);
            dos.writeInt(encryptedPayload.length);
            dos.write(encryptedPayload);
            dos.flush();
            System.out.println("Sent encrypted-compressed file: " + requestedFile);
        }
    }

    /**
     * Compresses a raw byte array in memory using GZIP.
     *
     * @param data the uncompressed source bytes
     * @return the GZIP-compressed byte array
     * @throws IOException if an I/O error occurs during compression
     */
    private byte[] compressBytes(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
            gzos.write(data);
        }
        return baos.toByteArray();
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
     * Encrypts bytes using AES/CBC/PKCS5Padding with the shared secret key and given IV.
     *
     * @param plainBytes the input bytes (GZIP-compressed file contents) to encrypt
     * @param iv the 16-byte initialization vector
     * @return the resulting ciphertext bytes
     * @throws GeneralSecurityException if cipher initialization or encryption fails
     */
    private byte[] encryptBytes(byte[] plainBytes, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(iv));
        return cipher.doFinal(plainBytes);
    }
}

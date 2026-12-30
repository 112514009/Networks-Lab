import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.util.zip.GZIPInputStream;

/**
 * TCP client utility class that requests a file from {@code SecureCompressedServer},
 * decrypts the AES-128-CBC payload, decompresses the GZIP data, and saves the
 * restored plaintext file locally with a {@code "client_"} prefix.
 *
 * <p>Uses a shared 16-byte AES key ({@code SecNetLab2026Key}) matching the server
 * and expects the wire format: availability flag (boolean), 16-byte IV, payload
 * length (int), and encrypted-compressed bytes.
 */
public class SecureCompressedClient {
    private static final byte[] KEY_BYTES = "SecNetLab2026Key".getBytes(StandardCharsets.UTF_8);
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int IV_SIZE = 16;

    private final String host;
    private final int port;

    /**
     * Creates a new {@code SecureCompressedClient} configured to connect to the target server.
     *
     * @param host the server hostname or IP address (e.g., {@code "127.0.0.1"})
     * @param port the TCP port number the server is listening on (e.g., {@code 5050})
     */
    public SecureCompressedClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Connects to the server, requests the specified filename, receives the IV and
     * encrypted payload, decrypts and decompresses it, saves the result as
     * {@code client_<targetFile>}, and prints the content to standard output.
     *
     * @param targetFile the filename to request from the server (e.g., {@code "secret_report.txt"})
     * @throws Exception if a network, file I/O, decryption, or decompression error occurs
     */
    public void requestAndSaveFile(String targetFile) throws Exception {
        try (
            Socket socket = new Socket(host, port);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream())
        ) {
            dos.writeUTF(targetFile);
            if (!dis.readBoolean()) {
                System.out.println("Server Error: File not found.");
                return;
            }

            byte[] iv = new byte[IV_SIZE];
            dis.readFully(iv);
            int length = dis.readInt();
            byte[] encryptedPayload = new byte[length];
            dis.readFully(encryptedPayload);

            byte[] compressedData = decryptBytes(encryptedPayload, iv);
            byte[] plainBytes = decompressBytes(compressedData);

            Files.write(new File("client_" + targetFile).toPath(), plainBytes);
            System.out.println("--- Decrypted & Decompressed Content ---");
            System.out.println(new String(plainBytes, StandardCharsets.UTF_8));
        }
    }

    /**
     * Decrypts AES/CBC/PKCS5Padding ciphertext bytes using the shared secret key
     * and the initialization vector received from the server.
     *
     * @param encryptedBytes the raw encrypted payload bytes
     * @param iv the 16-byte initialization vector sent by the server
     * @return the decrypted (still GZIP-compressed) byte array
     * @throws GeneralSecurityException if cipher initialization or decryption fails
     */
    private byte[] decryptBytes(byte[] encryptedBytes, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(iv));
        return cipher.doFinal(encryptedBytes);
    }

    /**
     * Decompresses GZIP-formatted bytes in memory using 1 KB buffered reads.
     *
     * @param compressedData the GZIP-compressed byte array
     * @return the restored uncompressed plaintext bytes
     * @throws IOException if the data is not valid GZIP or a stream error occurs
     */
    private byte[] decompressBytes(byte[] compressedData) throws IOException {
        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();
        try (GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(compressedData))) {
            byte[] buf = new byte[1024];
            int r;
            while ((r = gzis.read(buf)) != -1) {
                decompressedOut.write(buf, 0, r);
            }
        }
        return decompressedOut.toByteArray();
    }
}

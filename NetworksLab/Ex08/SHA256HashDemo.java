import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;

/**
 * Utility class for computing SHA-256 cryptographic hashes of text strings and local files.
 *
 * <p>Uses Java's {@link MessageDigest} API to produce 256-bit (32-byte) digests
 * encoded as lowercase 64-character hexadecimal strings.
 */
public class SHA256HashDemo {

    /**
     * Computes the SHA-256 hash of a UTF-8 encoded text string.
     *
     * @param text the input string to hash
     * @return the 64-character lowercase hexadecimal SHA-256 digest
     * @throws NoSuchAlgorithmException if the SHA-256 algorithm is not available in the JVM
     */
    public String hashString(String text) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digestBytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(digestBytes);
    }

    /**
     * Computes the SHA-256 hash of a local file by reading it incrementally in 8 KB chunks.
     *
     * @param file the local {@link File} to hash
     * @return the 64-character lowercase hexadecimal SHA-256 digest of the file's contents
     * @throws IOException if the file cannot be opened or an error occurs while reading it
     * @throws NoSuchAlgorithmException if the SHA-256 algorithm is not available in the JVM
     */
    public String hashFile(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        return bytesToHex(digest.digest());
    }

    /**
     * Converts a raw byte array digest into a zero-padded lowercase hexadecimal string.
     *
     * @param hash the raw digest bytes produced by {@link MessageDigest}
     * @return the hexadecimal string representation (two characters per byte)
     */
    private String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}

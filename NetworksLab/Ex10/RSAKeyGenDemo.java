import java.io.*;
import java.security.*;
import java.util.Base64;

/**
 * Utility class for generating an RSA asymmetric key pair and exporting both
 * the public and private keys to disk in standard PEM format.
 *
 * <p>Uses Java's {@link KeyPairGenerator} to create the key pair and encodes the
 * DER-formatted key bytes as 64-character-wide MIME Base64 wrapped in PEM headers.
 */
public class RSAKeyGenDemo {

    /**
     * Generates an RSA public/private key pair of the specified bit length and saves
     * each key to its corresponding PEM file.
     *
     * @param keySize the RSA modulus length in bits (e.g., {@code 2048})
     * @param publicKeyFile the output file path for the PEM-encoded public key
     * @param privateKeyFile the output file path for the PEM-encoded private key
     * @throws NoSuchAlgorithmException if the RSA algorithm is not available in the JVM
     * @throws IOException if either PEM file cannot be created or written to
     */
    public void generateAndSaveKeyPair(int keySize, String publicKeyFile, String privateKeyFile)
            throws NoSuchAlgorithmException, IOException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(keySize);
        KeyPair pair = keyGen.generateKeyPair();

        savePemKey(publicKeyFile, "PUBLIC KEY", pair.getPublic().getEncoded());
        savePemKey(privateKeyFile, "PRIVATE KEY", pair.getPrivate().getEncoded());
    }

    /**
     * Writes an encoded key byte array to a file wrapped in standard PEM header
     * and footer lines.
     *
     * @param fileName the destination file path for the PEM output
     * @param header the PEM label to place in the boundary lines (e.g., {@code "PUBLIC KEY"} or {@code "PRIVATE KEY"})
     * @param encoded the raw DER-encoded key bytes from {@link Key#getEncoded()}
     * @throws IOException if an error occurs while creating or writing to the file
     */
    private void savePemKey(String fileName, String header, byte[] encoded) throws IOException {
        String base64 = formatAsMimeBase64(encoded);
        try (PrintWriter out = new PrintWriter(fileName)) {
            out.println("-----BEGIN " + header + "-----");
            out.println(base64);
            out.println("-----END " + header + "-----");
        }
    }

    /**
     * Encodes raw key bytes into a Base64 string wrapped at 64 characters per line,
     * separated by newline ({@code \n}) characters, as required by PEM formatting.
     *
     * @param encoded the raw DER-encoded key bytes
     * @return the line-wrapped MIME Base64 string
     */
    private String formatAsMimeBase64(byte[] encoded) {
        return Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(encoded);
    }
}

public class TestRSAKeyGenDemo {
    // Program entry point
    public static void main(String[] args) {
        // Create an instance of RSAKeyGenDemo to access the key generation method
        RSAKeyGenDemo keyGenDemo = new RSAKeyGenDemo();
        try {
            // Generate a 2048-bit RSA key pair and save both keys as PEM files
            keyGenDemo.generateAndSaveKeyPair(2048, "public_key.pem", "private_key.pem");
            // Confirm that both PEM key files were written successfully
            System.out.println("RSA-2048 Key Pair successfully saved to public_key.pem and private_key.pem.");
        } catch (Exception e) {
            // Print any algorithm or file I/O error to standard error
            System.err.println("RSA Key Generation Failed: " + e.getMessage());
        }
    }
}

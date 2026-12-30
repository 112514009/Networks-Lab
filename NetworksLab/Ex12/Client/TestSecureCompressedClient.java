public class TestSecureCompressedClient {
    // Program entry point (start TestSecureCompressedServer before running this client)
    public static void main(String[] args) {
        // Configure the client to connect to localhost (127.0.0.1) on port 5050
        SecureCompressedClient client = new SecureCompressedClient("127.0.0.1", 5050);
        try {
            // Request, decrypt, decompress, save, and display secret_report.txt
            client.requestAndSaveFile("secret_report.txt");
        } catch (Exception e) {
            // Print any network, decryption, decompression, or file I/O error to standard error
            System.err.println("Secure Compressed Client Error: " + e.getMessage());
        }
    }
}

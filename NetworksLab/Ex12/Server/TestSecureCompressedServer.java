public class TestSecureCompressedServer {
    // Program entry point (start this server before running TestSecureCompressedClient)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        SecureCompressedServer server = null;
        try {
            // Create the secure compressed file server bound to port 5050
            server = new SecureCompressedServer(5050);
            // Create the sample file that the client will request
            server.prepareSampleFile(
                "secret_report.txt",
                "TOP SECRET NETWORK REPORT:\nAll nodes operational.\nEnd of transmission."
            );
            // Start accepting client requests indefinitely
            server.start();
        } catch (Exception e) {
            // Print any startup, network, compression, or encryption error to standard error
            System.err.println("Secure Compressed Server Error: " + e.getMessage());
        } finally {
            // Close the listening server socket if it was initialized before exiting
            if (server != null) {
                server.close();
            }
        }
    }
}

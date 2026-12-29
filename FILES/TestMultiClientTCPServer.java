public class TestMultiClientTCPServer {
    // Program entry point (run this server before starting any TestTCPClient instances)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        MultiClientTCPServer server = null;
        try {
            // Create the TCP server bound to port 5000
            server = new MultiClientTCPServer(5000);
            // Begin accepting incoming client connections indefinitely
            server.start();
        } catch (Exception e) {
            // Print any startup or socket error to standard error
            System.err.println("TCP Server Error: " + e.getMessage());
        } finally {
            // Close the server socket if it was initialized before exiting
            if (server != null) {
                server.close();
            }
        }
    }
}

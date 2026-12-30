public class TestUDPTimeServer {
    // Program entry point (start this server before running TestUDPTimeClient)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        UDPTimeServer server = null;
        try {
            // Create the UDP time server bound to port 6002
            server = new UDPTimeServer(6002);
            // Begin listening for incoming time requests indefinitely
            server.start();
        } catch (Exception e) {
            // Print any startup or socket error to standard error
            System.err.println("UDP Time Server Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if the server was initialized before exiting
            if (server != null) {
                server.close();
            }
        }
    }
}

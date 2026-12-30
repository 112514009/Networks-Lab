public class TestUDPEchoServer {
    // Program entry point (start this server before running TestUDPEchoClient)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        UDPEchoServer server = null;
        try {
            // Create the UDP echo server bound to port 6000
            server = new UDPEchoServer(6000);
            // Begin listening for incoming UDP datagrams indefinitely
            server.start();
        } catch (Exception e) {
            // Print any startup or socket error to standard error
            System.err.println("UDP Echo Server Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if it was initialized before exiting
            if (server != null) {
                server.close();
            }
        }
    }
}

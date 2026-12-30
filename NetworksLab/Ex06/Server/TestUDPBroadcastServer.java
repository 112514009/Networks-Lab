public class TestUDPBroadcastServer {
    // Program entry point (broadcasts beacons to any listening TestUDPBroadcastClient on the subnet)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        UDPBroadcastServer server = null;
        try {
            // Create a broadcast server targeting 255.255.255.255:6001 every 2000 ms (2 seconds)
            server = new UDPBroadcastServer("255.255.255.255", 6001, 2000);
            // Start transmitting numbered beacon packets in a loop
            server.start();
        } catch (Exception e) {
            // Print any socket, DNS, sleep interruption, or send error to standard error
            System.err.println("UDP Broadcast Server Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if the server was initialized before exiting
            if (server != null) {
                server.close();
            }
        }
    }
}

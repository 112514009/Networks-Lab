public class TestUDPBroadcastClient {
    // Program entry point (start this client before or alongside TestUDPBroadcastServer to catch broadcasts)
    public static void main(String[] args) {
        // Declare the client reference outside try so it can be closed in finally
        UDPBroadcastClient client = null;
        try {
            // Create a UDP broadcast listener bound to port 6001
            client = new UDPBroadcastClient(6001);
            // Start listening indefinitely for incoming broadcast packets
            client.listen();
        } catch (Exception e) {
            // Print any socket binding or receive error to standard error
            System.err.println("UDP Broadcast Client Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if the client was created before exiting
            if (client != null) {
                client.close();
            }
        }
    }
}

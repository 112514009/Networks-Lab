public class TestUDPTimeClient {
    // Program entry point (start TestUDPTimeServer before running this client)
    public static void main(String[] args) {
        // Declare the client reference outside try so it can be closed in finally
        UDPTimeClient client = null;
        try {
            // Create a UDP time client targeting 127.0.0.1:6002 with a 3000 ms (3 second) timeout
            client = new UDPTimeClient("127.0.0.1", 6002, 3000);
            // Send the time request, display the server timestamp, and print the measured RTT
            client.requestTimeAndMeasureRTT();
        } catch (Exception e) {
            // Print any socket, timeout, DNS, or I/O error to standard error
            System.err.println("UDP Time Client Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if the client was created before exiting
            if (client != null) {
                client.close();
            }
        }
    }
}

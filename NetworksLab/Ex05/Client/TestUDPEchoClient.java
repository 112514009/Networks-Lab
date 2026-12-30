// Import Scanner to read user messages from the console
import java.util.Scanner;

public class TestUDPEchoClient {
    // Program entry point (start TestUDPEchoServer before running this client)
    public static void main(String[] args) {
        // Create a Scanner to capture keyboard input from standard input
        Scanner sc = new Scanner(System.in);
        // Declare the client reference outside try so it can be closed in finally
        UDPEchoClient client = null;

        try {
            // Create a UDP client targeting localhost (127.0.0.1) on port 6000
            client = new UDPEchoClient("127.0.0.1", 6000);
            // Prompt the user to enter messages and explain how to quit
            System.out.println("Enter UDP message (type EXIT to quit):");

            // Continuously read messages and send them until the user types EXIT
            while (true) {
                // Read a full line of input typed by the user
                String msg = sc.nextLine();
                // Stop the loop if the user types EXIT (case-insensitive)
                if ("EXIT".equalsIgnoreCase(msg)) {
                    break;
                }
                // Send the message as a UDP datagram and wait for the server's echo
                String response = client.sendAndReceive(msg);
                // Print the echoed response received from the server
                System.out.println(response);
            }
        } catch (Exception e) {
            // Print any socket, DNS resolution, or I/O error to standard error
            System.err.println("UDP Client Error: " + e.getMessage());
        } finally {
            // Close the UDP socket if the client was created
            if (client != null) {
                client.close();
            }
            // Close the Scanner to release the input stream resource
            sc.close();
        }
    }
}

// Import Scanner to read user messages from the console
import java.util.Scanner;

public class TestTCPClient {
    // Program entry point (start TestMultiClientTCPServer before running this client)
    public static void main(String[] args) {
        // Create a Scanner to capture keyboard input from standard input
        Scanner scanner = new Scanner(System.in);
        // Declare the client reference outside try so it can be closed in finally
        TCPClient client = null;

        try {
            // Connect to the TCP server running on localhost (127.0.0.1) at port 5000
            client = new TCPClient("127.0.0.1", 5000);
            // Notify the user that the connection succeeded and how to exit
            System.out.println("Connected to Server. Type messages (type BYE to quit):");

            // Keep reading and sending messages until the user types BYE
            while (true) {
                // Read a full line of input typed by the user
                String input = scanner.nextLine();
                // Send the user's message to the server
                client.sendMessage(input);
                // Exit the loop immediately if the user typed BYE (case-insensitive)
                if ("BYE".equalsIgnoreCase(input.trim())) {
                    break;
                }
                // Wait for the server's echoed reply and print it to the console
                System.out.println(client.receiveReply());
            }
        } catch (Exception e) {
            // Print any connection or communication error to standard error
            System.err.println("TCP Client Error: " + e.getMessage());
        } finally {
            // Close the client socket and streams if the client was created
            if (client != null) {
                client.close();
            }
            // Close the Scanner to release the input stream resource
            scanner.close();
        }
    }
}

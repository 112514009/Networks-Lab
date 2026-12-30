// Import File to represent and validate the local file chosen by the user
import java.io.File;
// Import Scanner to read the file path from console input
import java.util.Scanner;

public class TestFileSenderClient {
    // Program entry point (start TestFileReceiverServer before running this client)
    public static void main(String[] args) {
        // Create a Scanner to read input from standard input (keyboard)
        Scanner sc = new Scanner(System.in);
        // Configure the client to connect to localhost (127.0.0.1) on port 5001
        FileSenderClient client = new FileSenderClient("127.0.0.1", 5001);

        try {
            // Prompt the user to type the path of the file they want to send
            System.out.print("Enter file path to send: ");
            // Create a File object from the path entered by the user
            File file = new File(sc.nextLine());

            // Check whether the specified file exists before attempting to connect
            if (!file.exists()) {
                // Inform the user if the file is missing and exit early
                System.out.println("File not found.");
                return;
            }

            // Connect to the server and transmit the file metadata and bytes
            client.sendFile(file);
            // Confirm that the file transfer completed without errors
            System.out.println("File transmitted successfully.");
        } catch (Exception e) {
            // Print any file or network error message to standard error
            System.err.println("File Sender Client Error: " + e.getMessage());
        } finally {
            // Close the Scanner to release the input stream resource
            sc.close();
        }
    }
}

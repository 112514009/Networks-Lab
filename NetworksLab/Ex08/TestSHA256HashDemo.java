// Import File to represent the local file selected by the user
import java.io.File;
// Import Scanner to read menu choices and input values from the console
import java.util.Scanner;

public class TestSHA256HashDemo {
    // Program entry point
    public static void main(String[] args) {
        // Create a Scanner to capture keyboard input from standard input
        Scanner sc = new Scanner(System.in);
        // Create an instance of SHA256HashDemo to access its hashing methods
        SHA256HashDemo hasher = new SHA256HashDemo();

        try {
            // Display the menu options for hashing a string or a file
            System.out.println("1. Hash String   2. Hash File");
            // Read the user's menu choice, trim whitespace, and convert it to an integer
            int choice = Integer.parseInt(sc.nextLine().trim());

            // Check if the user selected option 1 (string hashing)
            if (choice == 1) {
                // Prompt the user to enter the text to hash
                System.out.print("Enter text: ");
                // Read the full line of text entered by the user
                String text = sc.nextLine();
                // Compute and print the SHA-256 hash of the entered string
                System.out.println("SHA-256: " + hasher.hashString(text));
            // Check if the user selected option 2 (file hashing)
            } else if (choice == 2) {
                // Prompt the user to enter the path of the file to hash
                System.out.print("Enter file path: ");
                // Create a File object from the trimmed file path input
                File f = new File(sc.nextLine().trim());
                // Compute and print the SHA-256 hash of the specified file
                System.out.println("SHA-256: " + hasher.hashFile(f));
            } else {
                // Print an error message if the user entered an option other than 1 or 2
                System.err.println("Invalid option selected.");
            }
        } catch (Exception e) {
            // Catch and display any parsing, file I/O, or hashing errors to standard error
            System.err.println("Hashing Failed: " + e.getMessage());
        } finally {
            // Close the Scanner to release the input stream resource
            sc.close();
        }
    }
}

public class TestFileReceiverServer {
    // Program entry point (start this server before running TestFileSenderClient)
    public static void main(String[] args) {
        // Declare the server reference outside try so it can be closed in finally
        FileReceiverServer server = null;
        try {
            // Create the file receiver server bound to port 5001
            server = new FileReceiverServer(5001);
            // Wait for a single client connection and save the incoming file
            server.receiveFile();
        } catch (Exception e) {
            // Print any startup, network, or file-saving error to standard error
            System.err.println("File Receiver Server Error: " + e.getMessage());
        } finally {
            // Close the listening server socket if it was initialized
            if (server != null) {
                server.close();
            }
        }
    }
}

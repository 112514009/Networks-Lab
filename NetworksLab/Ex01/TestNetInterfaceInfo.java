// Import SocketException to handle errors while querying network interfaces
import java.net.SocketException;

public class TestNetInterfaceInfo {
    // Program entry point
    public static void main(String[] args) {
        // Create a NetInterfaceInfo object to access its interface-listing method
        NetInterfaceInfo netInfo = new NetInterfaceInfo();
        try {
            // Scan and display all active network interfaces, MAC addresses, and IP addresses
            netInfo.displayActiveInterfaces();
        } catch (SocketException e) {
            // Print the error message to standard error if interface retrieval fails
            System.err.println("Error retrieving network interfaces: " + e.getMessage());
        }
    }
}

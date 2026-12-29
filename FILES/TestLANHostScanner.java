public class TestLANHostScanner {
    // Program entry point
    public static void main(String[] args) {
        // Create a LANHostScanner using 50 worker threads and a 300 ms timeout per host
        LANHostScanner scanner = new LANHostScanner(50, 300);
        try {
            // Scan the detected local /24 subnet (.1 to .254) and print the report
            scanner.scanLocalSubnet();
        } catch (Exception e) {
            // Print any network interface, thread execution, or I/O error to standard error
            System.err.println("LAN Host Scan Failed: " + e.getMessage());
        }
    }
}
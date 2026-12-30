// Import File to represent the sample, compressed, and restored files
import java.io.File;
// Import IOException to handle file read/write and GZIP stream errors
import java.io.IOException;

public class TestGZIPFileDemo {
    // Program entry point
    public static void main(String[] args) {
        // Create an instance of GZIPFileDemo to access its file and compression methods
        GZIPFileDemo gzipDemo = new GZIPFileDemo();

        // Define file handles for the original text file, .gz archive, and decompressed output
        File original = new File("sample_data.txt");
        File compressed = new File("sample_data.txt.gz");
        File decompressed = new File("restored_sample_data.txt");

        try {
            // Generate a sample text file containing 500 numbered lines
            gzipDemo.createSampleFile(original, 500);
            // Compress sample_data.txt into sample_data.txt.gz
            gzipDemo.compressGzip(original, compressed);
            // Decompress sample_data.txt.gz back into restored_sample_data.txt
            gzipDemo.decompressGzip(compressed, decompressed);
            // Print the original size, compressed size, and compression ratio
            gzipDemo.printCompressionStats(original, compressed);
        } catch (IOException e) {
            // Print any file I/O or GZIP error message to standard error
            System.err.println("GZIP File Operation Failed: " + e.getMessage());
        }
    }
}

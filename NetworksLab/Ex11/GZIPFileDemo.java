import java.io.*;
import java.util.zip.*;

/**
 * Utility class for demonstrating GZIP file compression and decompression using
 * Java's {@link GZIPOutputStream} and {@link GZIPInputStream}.
 *
 * <p>Provides helper methods to generate a repetitive sample text file, compress it
 * into a {@code .gz} archive, restore it to its original form, and display compression statistics.
 */
public class GZIPFileDemo {

    /**
     * Creates or overwrites a local text file populated with repeated test lines
     * suitable for demonstrating GZIP compression.
     *
     * @param file the destination {@link File} to write sample content to
     * @param lineCount the total number of numbered text lines to generate
     * @throws IOException if the file cannot be created or written to
     */
    public void createSampleFile(File file, int lineCount) throws IOException {
        try (PrintWriter pw = new PrintWriter(file)) {
            for (int i = 0; i < lineCount; i++) {
                pw.println("Data Communication and Networks Lab GZIP Test Line " + i);
            }
        }
    }

    /**
     * Compresses a source file into a GZIP-formatted target file using 4 KB buffered streaming.
     * Uses try-with-resources to flush and close all streams automatically.
     *
     * @param source the uncompressed input {@link File} to read from
     * @param target the destination GZIP ({@code .gz}) {@link File} to write compressed bytes to
     * @throws IOException if an error occurs while reading the source or writing the archive
     */
    public void compressGzip(File source, File target) throws IOException {
        try (
            FileInputStream fis = new FileInputStream(source);
            FileOutputStream fos = new FileOutputStream(target);
            GZIPOutputStream gzos = new GZIPOutputStream(fos)
        ) {
            transferStreams(fis, gzos);
        }
    }

    /**
     * Decompresses a GZIP-formatted source file back into an uncompressed target file.
     * Uses try-with-resources to close all streams automatically.
     *
     * @param source the GZIP ({@code .gz}) input {@link File} to read compressed data from
     * @param target the destination {@link File} where the restored bytes will be written
     * @throws IOException if the input is not valid GZIP data or a file I/O error occurs
     */
    public void decompressGzip(File source, File target) throws IOException {
        try (
            FileInputStream fis = new FileInputStream(source);
            GZIPInputStream gzis = new GZIPInputStream(fis);
            FileOutputStream fos = new FileOutputStream(target)
        ) {
            transferStreams(gzis, fos);
        }
    }

    /**
     * Prints the byte sizes of the original and compressed files along with
     * the calculated compression ratio (original size divided by compressed size).
     *
     * @param original the uncompressed source {@link File}
     * @param compressed the GZIP-compressed {@link File}
     */
    public void printCompressionStats(File original, File compressed) {
        System.out.printf(
            "Original: %d bytes | Compressed: %d bytes | Ratio: %.2fx%n",
            original.length(), compressed.length(),
            (double) original.length() / compressed.length()
        );
    }

    /**
     * Copies bytes from an input stream to an output stream in 4 KB (4096-byte) chunks
     * until end-of-stream is reached.
     *
     * @param in the source {@link InputStream}
     * @param out the destination {@link OutputStream}
     * @throws IOException if an I/O error occurs while reading or writing
     */
    private void transferStreams(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[4096];
        int len;
        while ((len = in.read(buffer)) > 0) {
            out.write(buffer, 0, len);
        }
    }
}

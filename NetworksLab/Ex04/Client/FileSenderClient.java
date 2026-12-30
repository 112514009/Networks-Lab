import java.io.*;
import java.net.*;

/**
 * TCP client utility class for transmitting a local file to a listening
 * {@code FileReceiverServer}.
 *
 * <p>Sends the file name (UTF string), file size (64-bit long), and raw file bytes
 * over a single TCP connection using 4 KB chunks.
 */
public class FileSenderClient {
    private final String host;
    private final int port;

    /**
     * Creates a new {@code FileSenderClient} configured to connect to the target server.
     *
     * @param host the server hostname or IP address (e.g., {@code "127.0.0.1"})
     * @param port the TCP port number the file server is listening on (e.g., {@code 5001})
     */
    public FileSenderClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Connects to the server and sends the specified file's metadata followed by its contents.
     * Uses try-with-resources to automatically close the socket and streams when finished.
     *
     * @param file the local file to transmit; must exist and be a regular file (not a directory)
     * @throws FileNotFoundException if {@code file} does not exist or is not a regular file
     * @throws IOException if a network or file I/O error occurs during transmission
     */
    public void sendFile(File file) throws IOException {
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Invalid file: " + file.getPath());
        }

        try (
            Socket socket = new Socket(host, port);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            FileInputStream fis = new FileInputStream(file)
        ) {
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());
            transferFileBytes(fis, dos);
            dos.flush();
        }
    }

    /**
     * Copies raw bytes from the input file stream to the socket output stream
     * in 4 KB (4096-byte) chunks until end-of-file is reached.
     *
     * @param fis the open {@link FileInputStream} reading from the source file
     * @param dos the open {@link DataOutputStream} connected to the server socket
     * @throws IOException if an error occurs while reading from the file or writing to the socket
     */
    private void transferFileBytes(FileInputStream fis, DataOutputStream dos) throws IOException {
        byte[] buffer = new byte[4096];
        int read;
        while ((read = fis.read(buffer)) > 0) {
            dos.write(buffer, 0, read);
        }
    }
}

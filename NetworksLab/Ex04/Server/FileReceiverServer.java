import java.io.*;
import java.net.*;

/**
 * Single-connection TCP server utility class that receives a file transmitted by
 * {@code FileSenderClient} and saves it locally with a {@code "received_"} prefix.
 *
 * <p>Expects the client to send the file name (UTF string), file size (64-bit long),
 * and then the exact number of raw file bytes.
 */
public class FileReceiverServer {
    private final ServerSocket serverSocket;
    private final int port;

    /**
     * Binds a new {@link ServerSocket} to the specified local TCP port.
     *
     * @param port the TCP port number to listen on (e.g., {@code 5001})
     * @throws IOException if the port is already in use or the socket cannot be opened
     */
    public FileReceiverServer(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(port);
    }

    /**
     * Waits for one incoming client connection, reads the file name and expected size,
     * and writes the incoming bytes to disk as {@code received_<fileName>}.
     * This method blocks until a client connects and completes the transfer.
     *
     * @throws IOException if an I/O or network error occurs while accepting or reading the file
     */
    public void receiveFile() throws IOException {
        System.out.println("File Server listening on port " + port + "...");
        try (
            Socket socket = serverSocket.accept();
            DataInputStream dis = new DataInputStream(socket.getInputStream())
        ) {
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();
            saveStreamToFile(dis, "received_" + fileName, fileSize);
            System.out.println("Saved: received_" + fileName + " (" + fileSize + " bytes)");
        }
    }

    /**
     * Closes the listening {@link ServerSocket} if it is still open.
     * Logs any {@link IOException} to standard error instead of rethrowing it.
     */
    public void close() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server socket: " + e.getMessage());
        }
    }

    /**
     * Reads exactly {@code fileSize} bytes from the socket input stream in 4 KB chunks
     * and writes them to the specified output file.
     *
     * @param dis the open {@link DataInputStream} connected to the client socket
     * @param outputFileName the destination filename on the server's local disk
     * @param fileSize the exact number of bytes expected to be read and saved
     * @throws IOException if an error occurs while reading from the socket or writing to disk
     */
    private void saveStreamToFile(DataInputStream dis, String outputFileName, long fileSize) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFileName)) {
            byte[] buffer = new byte[4096];
            int read;
            long remaining = fileSize;
            while (remaining > 0 && (read = dis.read(buffer, 0, (int) Math.min(buffer.length, remaining))) > 0) {
                fos.write(buffer, 0, read);
                remaining -= read;
            }
        }
    }
}

import java.io.*;
import java.net.*;

/**
 * TCP client utility class for connecting to a multi-client TCP server,
 * sending text messages, and receiving line-based replies.
 *
 * <p>Pairs with {@code MultiClientTCPServer} over a persistent TCP connection.
 */
public class TCPClient {
    private final Socket socket;
    private final PrintWriter out;
    private final BufferedReader in;

    /**
     * Opens a TCP socket connection to the specified server host and port,
     * and initializes the output writer (with auto-flush enabled) and input reader.
     *
     * @param host the server hostname or IP address (e.g., {@code "127.0.0.1"})
     * @param port the TCP port number the server is listening on (e.g., {@code 5000})
     * @throws IOException if the connection cannot be established or I/O streams fail to initialize
     */
    public TCPClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /**
     * Sends a single line of text to the connected TCP server.
     *
     * @param message the text message to transmit (sending {@code "BYE"} ends the session on the server)
     */
    public void sendMessage(String message) {
        out.println(message);
    }

    /**
     * Reads a single line of response from the server.
     * This call blocks until the server sends a newline-terminated message or closes the connection.
     *
     * @return the reply line received from the server, or {@code null} if the server closed the stream
     * @throws IOException if an I/O error occurs while reading from the socket
     */
    public String receiveReply() throws IOException {
        return in.readLine();
    }

    /**
     * Safely closes the input reader, output writer, and underlying TCP socket.
     * Logs any {@link IOException} to standard error instead of rethrowing it.
     */
    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client resources: " + e.getMessage());
        }
    }
}

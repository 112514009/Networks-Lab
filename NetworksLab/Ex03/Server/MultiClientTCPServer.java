import java.io.*;
import java.net.*;

/**
 * Multi-threaded TCP echo server that listens on a configured port and
 * spawns a dedicated worker thread for each connected client.
 *
 * <p>Pairs with {@code TCPClient}. Each received message is converted to uppercase
 * and echoed back until the client sends {@code "BYE"} or disconnects.
 */
public class MultiClientTCPServer {
    private final ServerSocket serverSocket;
    private final int port;

    /**
     * Binds a new {@link ServerSocket} to the specified local TCP port.
     *
     * @param port the TCP port number to listen on (e.g., {@code 5000})
     * @throws IOException if the port is already in use or the socket cannot be opened
     */
    public MultiClientTCPServer(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(port);
    }

    /**
     * Starts an infinite accept loop that waits for incoming TCP connections.
     * Each accepted client socket is handed off to a new {@link Thread} running
     * {@link ClientHandler} so multiple clients can be served concurrently.
     *
     * @throws IOException if an I/O error occurs while waiting for a connection
     */
    public void start() throws IOException {
        System.out.println("TCP Multi-Threaded Server started on port " + port + "...");
        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("New client connected: " + clientSocket.getInetAddress());
            new Thread(new ClientHandler(clientSocket)).start();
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
     * Per-client worker task executed on its own thread.
     * Reads incoming lines from the assigned client socket and sends back
     * an uppercase echo until the client sends {@code "BYE"} or closes the connection.
     */
    private static class ClientHandler implements Runnable {
        private final Socket socket;

        /**
         * Creates a handler bound to a single accepted client socket.
         *
         * @param socket the connected client {@link Socket} to communicate with
         */
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        /**
         * Manages the full read-reply lifecycle for the client using try-with-resources
         * so the socket and streams close automatically when the loop exits or fails.
         */
        @Override
        public void run() {
            try (
                Socket clientSocket = this.socket;
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
            ) {
                String line;
                while ((line = in.readLine()) != null) {
                    if ("BYE".equalsIgnoreCase(line.trim())) {
                        break;
                    }
                    System.out.println("Received [" + clientSocket.getPort() + "]: " + line);
                    out.println("SERVER ECHO: " + line.toUpperCase());
                }
            } catch (IOException e) {
                System.err.println("Client disconnected abruptly.");
            }
        }
    }
}

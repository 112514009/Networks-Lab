import java.io.IOException;
import java.net.*;

/**
 * Single-threaded UDP echo server that listens for incoming datagrams on a
 * specified port and echoes each message back with an {@code "ECHO: "} prefix.
 *
 * <p>Pairs with {@code UDPEchoClient}. Because UDP is connectionless, replies
 * are addressed directly using each request packet's source IP and port.
 */
public class UDPEchoServer {
    private final DatagramSocket socket;
    private final int port;

    /**
     * Opens a {@link DatagramSocket} bound to the specified local UDP port.
     *
     * @param port the UDP port number to listen on (e.g., {@code 6000})
     * @throws SocketException if the port is already in use or the socket cannot be bound
     */
    public UDPEchoServer(int port) throws SocketException {
        this.port = port;
        this.socket = new DatagramSocket(port);
    }

    /**
     * Starts an infinite receive loop that waits for incoming UDP datagrams
     * (up to 1024 bytes each) and delegates each packet to {@link #handleRequest(DatagramPacket)}.
     *
     * @throws IOException if an I/O error occurs while receiving or replying to a packet
     */
    public void start() throws IOException {
        byte[] buffer = new byte[1024];
        System.out.println("UDP Echo Server running on port " + port + "...");

        while (true) {
            DatagramPacket request = new DatagramPacket(buffer, buffer.length);
            socket.receive(request);
            handleRequest(request);
        }
    }

    /**
     * Closes the listening {@link DatagramSocket} if it is still open.
     */
    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    /**
     * Decodes an incoming datagram payload, logs the client's address, port, and message,
     * and triggers an echo reply back to the sender.
     *
     * @param request the received {@link DatagramPacket} from a client
     * @throws IOException if an I/O error occurs while sending the reply
     */
    private void handleRequest(DatagramPacket request) throws IOException {
        String msg = new String(request.getData(), 0, request.getLength());
        System.out.println("Client [" + request.getAddress() + ":" + request.getPort() + "]: " + msg);
        sendEchoReply(msg, request.getAddress(), request.getPort());
    }

    /**
     * Constructs a reply datagram prefixed with {@code "ECHO: "} and sends it
     * back to the specified client IP address and port.
     *
     * @param message the original message text received from the client
     * @param clientAddr the client's source {@link InetAddress}
     * @param clientPort the client's source UDP port number
     * @throws IOException if an I/O error occurs while transmitting the reply packet
     */
    private void sendEchoReply(String message, InetAddress clientAddr, int clientPort) throws IOException {
        byte[] replyBytes = ("ECHO: " + message).getBytes();
        DatagramPacket reply = new DatagramPacket(
            replyBytes, replyBytes.length, clientAddr, clientPort
        );
        socket.send(reply);
    }
}

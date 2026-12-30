import java.io.IOException;
import java.net.*;

/**
 * UDP client utility class for sending text messages as datagrams to a
 * {@code UDPEchoServer} and receiving echoed replies.
 *
 * <p>Unlike TCP, UDP is connectionless—each message is sent and received as an
 * independent {@link DatagramPacket} without establishing a persistent stream.
 */
public class UDPEchoClient {
    private final DatagramSocket socket;
    private final InetAddress serverAddr;
    private final int serverPort;

    /**
     * Opens an unbound local {@link DatagramSocket} and resolves the target server's
     * IP address and port number.
     *
     * @param host the server hostname or IP address (e.g., {@code "127.0.0.1"})
     * @param port the UDP port number the echo server is listening on (e.g., {@code 6000})
     * @throws SocketException if the local UDP socket cannot be opened
     * @throws UnknownHostException if the specified {@code host} cannot be resolved to an IP address
     */
    public UDPEchoClient(String host, int port) throws SocketException, UnknownHostException {
        this.socket = new DatagramSocket();
        this.serverAddr = InetAddress.getByName(host);
        this.serverPort = port;
    }

    /**
     * Encodes the given message as bytes, transmits it to the server as a UDP datagram,
     * and waits for the server's echoed response.
     *
     * @param message the text message to send to the echo server
     * @return the reply message received from the server
     * @throws IOException if an I/O error occurs while sending or receiving the datagram
     */
    public String sendAndReceive(String message) throws IOException {
        sendPacket(message.getBytes());
        return receivePacket();
    }

    /**
     * Closes the underlying {@link DatagramSocket} if it is still open.
     */
    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    /**
     * Wraps a byte array in a {@link DatagramPacket} addressed to the configured server
     * and transmits it over the UDP socket.
     *
     * @param data the raw payload bytes to send
     * @throws IOException if an I/O error occurs while sending the packet
     */
    private void sendPacket(byte[] data) throws IOException {
        DatagramPacket packet = new DatagramPacket(data, data.length, serverAddr, serverPort);
        socket.send(packet);
    }

    /**
     * Waits for an incoming UDP reply packet (up to 1024 bytes) and decodes
     * the received payload bytes into a {@link String}.
     *
     * <p>This call blocks until a datagram arrives from the server.
     *
     * @return the decoded text content from the received datagram
     * @throws IOException if an I/O error occurs while receiving the packet
     */
    private String receivePacket() throws IOException {
        byte[] buf = new byte[1024];
        DatagramPacket reply = new DatagramPacket(buf, buf.length);
        socket.receive(reply);
        return new String(reply.getData(), 0, reply.getLength());
    }
}

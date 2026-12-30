import java.io.IOException;
import java.net.*;

/**
 * UDP broadcast listener client that binds to a specified local port with
 * address reuse enabled and displays incoming broadcast datagrams.
 *
 * <p>Pairs with {@code UDPBroadcastServer}. Enabling {@code SO_REUSEADDR} allows
 * multiple client instances on the same host to listen on the broadcast port simultaneously.
 */
public class UDPBroadcastClient {
    private final DatagramSocket socket;
    private final int port;

    /**
     * Creates an unbound {@link DatagramSocket}, enables address reuse, and binds it
     * to the specified local UDP port to receive broadcast packets.
     *
     * @param port the UDP port number to listen on (e.g., {@code 6001})
     * @throws SocketException if the socket cannot be created, configured, or bound to the port
     */
    public UDPBroadcastClient(int port) throws SocketException {
        this.port = port;
        this.socket = new DatagramSocket(null);
        this.socket.setReuseAddress(true);
        this.socket.bind(new InetSocketAddress(port));
    }

    /**
     * Starts an infinite receive loop that waits for incoming UDP broadcast packets
     * (up to 1024 bytes each) and passes each packet to {@link #displayPacket(DatagramPacket)}.
     *
     * @throws IOException if an I/O error occurs while receiving a packet
     */
    public void listen() throws IOException {
        byte[] buffer = new byte[1024];
        System.out.println("Listening for UDP Broadcasts on port " + port + "...");

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            displayPacket(packet);
        }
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
     * Decodes the payload bytes of a received broadcast packet and prints the
     * sender's IP address along with the message content.
     *
     * @param packet the received {@link DatagramPacket}
     */
    private void displayPacket(DatagramPacket packet) {
        String received = new String(packet.getData(), 0, packet.getLength());
        System.out.println("From " + packet.getAddress() + " -> " + received);
    }
}

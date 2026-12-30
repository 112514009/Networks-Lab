import java.io.IOException;
import java.net.*;

/**
 * UDP broadcast beacon server that periodically transmits numbered
 * {@code "BEACON_PKT #N"} datagrams to a broadcast address and port.
 *
 * <p>Pairs with {@code UDPBroadcastClient}. Enables the socket broadcast option
 * ({@code SO_BROADCAST}) so packets can be sent to addresses such as
 * {@code 255.255.255.255}.
 */
public class UDPBroadcastServer {
    private final DatagramSocket socket;
    private final InetAddress broadcastAddr;
    private final int port;
    private final long intervalMs;

    /**
     * Opens a {@link DatagramSocket} with broadcast enabled and configures the
     * target broadcast address, destination port, and send interval.
     *
     * @param broadcastIp the broadcast IP address (e.g., {@code "255.255.255.255"})
     * @param port the destination UDP port number (e.g., {@code 6001})
     * @param intervalMs the delay in milliseconds between consecutive broadcast packets
     * @throws SocketException if the UDP socket cannot be opened or configured for broadcast
     * @throws UnknownHostException if {@code broadcastIp} cannot be resolved to an IP address
     */
    public UDPBroadcastServer(String broadcastIp, int port, long intervalMs)
            throws SocketException, UnknownHostException {
        this.socket = new DatagramSocket();
        this.socket.setBroadcast(true);
        this.broadcastAddr = InetAddress.getByName(broadcastIp);
        this.port = port;
        this.intervalMs = intervalMs;
    }

    /**
     * Starts an infinite loop that builds sequentially numbered beacon messages,
     * broadcasts each via {@link #sendBroadcast(String)}, and pauses for
     * {@code intervalMs} milliseconds between transmissions.
     *
     * @throws IOException if an I/O error occurs while sending a broadcast packet
     * @throws InterruptedException if the thread is interrupted while sleeping between broadcasts
     */
    public void start() throws IOException, InterruptedException {
        int seq = 1;
        System.out.println("Broadcasting packets to " + broadcastAddr.getHostAddress() + ":" + port + "...");

        while (true) {
            String message = "BEACON_PKT #" + seq++;
            sendBroadcast(message);
            System.out.println("Sent: " + message);
            Thread.sleep(intervalMs);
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
     * Encodes the given message as bytes, wraps it in a {@link DatagramPacket}
     * targeting the configured broadcast address and port, and sends it.
     *
     * @param message the beacon text payload to broadcast
     * @throws IOException if an I/O error occurs while transmitting the datagram
     */
    private void sendBroadcast(String message) throws IOException {
        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddr, port);
        socket.send(packet);
    }
}

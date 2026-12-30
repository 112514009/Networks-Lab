import java.io.IOException;
import java.net.*;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Single-threaded UDP time server that listens for incoming datagrams on a
 * specified port and responds with the current date and time formatted in RFC 1123.
 *
 * <p>Pairs with {@code UDPTimeClient}. Each incoming packet triggers an immediate
 * timestamp reply addressed to the sender's IP address and source port.
 */
public class UDPTimeServer {
    private final DatagramSocket socket;
    private final int port;

    /**
     * Opens a {@link DatagramSocket} bound to the specified local UDP port.
     *
     * @param port the UDP port number to listen on (e.g., {@code 6002})
     * @throws SocketException if the port is already in use or the socket cannot be bound
     */
    public UDPTimeServer(int port) throws SocketException {
        this.port = port;
        this.socket = new DatagramSocket(port);
    }

    /**
     * Starts an infinite receive loop that waits for incoming UDP requests
     * (up to 1024 bytes) and replies to each sender with the current server timestamp.
     *
     * @throws IOException if an I/O error occurs while receiving or sending a packet
     */
    public void start() throws IOException {
        byte[] buf = new byte[1024];
        System.out.println("UDP Time Server active on port " + port + "...");

        while (true) {
            DatagramPacket req = new DatagramPacket(buf, buf.length);
            socket.receive(req);
            sendTimestampReply(req.getAddress(), req.getPort());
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
     * Encodes the current formatted timestamp as bytes and sends it back to the
     * requesting client's IP address and port as a UDP datagram.
     *
     * @param clientAddr the client's source {@link InetAddress}
     * @param clientPort the client's source UDP port number
     * @throws IOException if an I/O error occurs while transmitting the reply packet
     */
    private void sendTimestampReply(InetAddress clientAddr, int clientPort) throws IOException {
        String timestamp = getFormattedTimestamp();
        byte[] respBytes = timestamp.getBytes();
        DatagramPacket reply = new DatagramPacket(
            respBytes, respBytes.length, clientAddr, clientPort
        );
        socket.send(reply);
    }

    /**
     * Generates the current server date and time with time zone information,
     * formatted according to {@link DateTimeFormatter#RFC_1123_DATE_TIME}.
     *
     * @return the RFC 1123 formatted timestamp string
     */
    private String getFormattedTimestamp() {
        return ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);
    }
}

import java.io.IOException;
import java.net.*;

/**
 * UDP client utility class that requests the current timestamp from a
 * {@code UDPTimeServer} and measures the round-trip time (RTT) in microseconds.
 *
 * <p>Configures a receive timeout ({@code SO_TIMEOUT}) on the socket so the client
 * does not block indefinitely if the server is unreachable or a datagram is lost.
 */
public class UDPTimeClient {
    private final DatagramSocket socket;
    private final InetAddress serverAddr;
    private final int serverPort;

    /**
     * Opens an unbound local {@link DatagramSocket}, applies a receive timeout,
     * and resolves the target server's IP address and port number.
     *
     * @param host the server hostname or IP address (e.g., {@code "127.0.0.1"})
     * @param port the UDP port number the time server is listening on (e.g., {@code 6002})
     * @param timeoutMs the maximum time in milliseconds to wait for a reply before throwing
     *                  {@link SocketTimeoutException}
     * @throws SocketException if the local UDP socket cannot be opened or configured
     * @throws UnknownHostException if the specified {@code host} cannot be resolved to an IP address
     */
    public UDPTimeClient(String host, int port, int timeoutMs) throws SocketException, UnknownHostException {
        this.socket = new DatagramSocket();
        this.socket.setSoTimeout(timeoutMs);
        this.serverAddr = InetAddress.getByName(host);
        this.serverPort = port;
    }

    /**
     * Sends a {@code "TIME_REQ"} datagram to the server, waits for the timestamp reply,
     * calculates the elapsed round-trip time (RTT) using {@link System#nanoTime()},
     * and prints both values to standard output.
     *
     * @throws SocketTimeoutException if no reply arrives within the configured timeout window
     * @throws IOException if an I/O error occurs while sending or receiving the datagram
     */
    public void requestTimeAndMeasureRTT() throws IOException {
        long start = System.nanoTime();
        sendTimeRequest();
        String serverTimestamp = receiveTimestamp();
        long rttMicros = (System.nanoTime() - start) / 1000;

        System.out.println("Server Timestamp: " + serverTimestamp);
        System.out.println("Round-Trip Time (RTT): " + rttMicros + " us");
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
     * Sends the {@code "TIME_REQ"} payload bytes as a UDP datagram to the configured server.
     *
     * @throws IOException if an I/O error occurs while transmitting the request packet
     */
    private void sendTimeRequest() throws IOException {
        byte[] reqData = "TIME_REQ".getBytes();
        DatagramPacket reqPacket = new DatagramPacket(reqData, reqData.length, serverAddr, serverPort);
        socket.send(reqPacket);
    }

    /**
     * Waits for an incoming timestamp reply packet (up to 1024 bytes) and decodes
     * its payload bytes into a {@link String}.
     *
     * @return the formatted timestamp string returned by the server
     * @throws SocketTimeoutException if no datagram arrives before the socket timeout expires
     * @throws IOException if an I/O error occurs while receiving the packet
     */
    private String receiveTimestamp() throws IOException {
        byte[] respBuf = new byte[1024];
        DatagramPacket resp = new DatagramPacket(respBuf, respBuf.length);
        socket.receive(resp);
        return new String(resp.getData(), 0, resp.getLength());
    }
}

import java.net.*;
import java.util.*;

/**
 * Utility class for discovering and displaying active network interfaces
 * along with their MAC (hardware) addresses and assigned IP addresses.
 */
public class NetInterfaceInfo {

    /**
     * Scans all network interfaces on the host machine and prints details
     * for every interface that is currently up (active).
     *
     * @throws SocketException if an I/O or network-level error occurs while retrieving interfaces
     */
    public void displayActiveInterfaces() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {
            NetworkInterface nif = interfaces.nextElement();
            if (!nif.isUp()) continue;

            System.out.println("Interface: " + nif.getName() + " (" + nif.getDisplayName() + ")");

            String macAddress = formatMacAddress(nif.getHardwareAddress());
            if (macAddress != null) {
                System.out.println("  MAC Address: " + macAddress);
            }

            printIpAddresses(nif.getInetAddresses());
        }
    }

    /**
     * Converts a raw hardware (MAC) address byte array into a standard
     * colon-separated uppercase hexadecimal string (e.g., {@code AA:BB:CC:DD:EE:FF}).
     *
     * @param mac the raw MAC address bytes, or {@code null} if unavailable
     * @return the formatted MAC address string, or {@code null} if {@code mac} is {@code null}
     */
    private String formatMacAddress(byte[] mac) {
        if (mac == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mac.length; i++) {
            sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
        }
        return sb.toString();
    }

    /**
     * Iterates through an enumeration of IP addresses and prints each host address
     * to standard output.
     *
     * @param addresses the enumeration of {@link InetAddress} objects bound to an interface
     */
    private void printIpAddresses(Enumeration<InetAddress> addresses) {
        while (addresses.hasMoreElements()) {
            InetAddress addr = addresses.nextElement();
            System.out.println("  IP Address : " + addr.getHostAddress());
        }
    }
}

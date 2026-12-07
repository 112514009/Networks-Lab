import java.net.*;
import java.util.*;

public class IPv4SubnetCalculatorV2 {

    public static void main(String[] args) {
        try {
            Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

            if (interfaces == null) {
                System.out.println("No network interfaces found.");
                return;
            }

            int count = 0;

            while (interfaces.hasMoreElements()) {
                NetworkInterface network = interfaces.nextElement();

                try {
                    // Skip inactive and loopback interfaces
                    if (!network.isUp() || network.isLoopback()) {
                        continue;
                    }

                    for (InterfaceAddress address :
                            network.getInterfaceAddresses()) {

                        InetAddress inet = address.getAddress();

                        // Process only IPv4 addresses
                        if (!(inet instanceof Inet4Address)) {
                            continue;
                        }

                        String ip = inet.getHostAddress();
                        int cidr = address.getNetworkPrefixLength();

                        if (cidr < 0 || cidr > 32) {
                            continue;
                        }

                        long ipNum = ipToLong(ip);

                        // Calculate subnet mask (special-case /0)
                        long mask = (cidr == 0)
                                ? 0L
                                : (0xFFFFFFFFL << (32 - cidr)) & 0xFFFFFFFFL;

                        long networkAddress = ipNum & mask;
                        long broadcast = networkAddress |
                                (~mask & 0xFFFFFFFFL);

                        long totalIPs = 1L << (32 - cidr);

                        // Conventional usable-host count.
                        // /31 point-to-point networks have 2 usable addresses;
                        // /32 represents one individual address.
                        long usableHosts;
                        if (cidr == 32) {
                            usableHosts = 1;
                        } else if (cidr == 31) {
                            usableHosts = 2;
                        } else {
                            usableHosts = totalIPs - 2;
                        }

                        count++;

                        System.out.println("\n================================");
                        System.out.println("     IPv4 SUBNET CALCULATOR");
                        System.out.println("             VERSION 2");
                        System.out.println("================================");
                        System.out.println("Network Interface : " + network.getName());
                        System.out.println("Display Name      : " + network.getDisplayName());
                        System.out.println("Connection Type   : " +
                                getConnectionType(network.getName()));
                        System.out.println("IP Address        : " + ip);
                        System.out.println("CIDR              : /" + cidr);
                        System.out.println("Subnet Mask       : " + toIP(mask));
                        System.out.println("Network Address   : " + toIP(networkAddress));
                        System.out.println("Broadcast Address : " + toIP(broadcast));
                        System.out.println("Total IPs         : " + totalIPs);
                        System.out.println("Usable Hosts      : " + usableHosts);
                        System.out.println("================================");
                    }
                } catch (SocketException e) {
                    System.out.println("Could not inspect interface " +
                            network.getName() + ": " + e.getMessage());
                }
            }

            if (count == 0) {
                System.out.println("No active IPv4 interfaces found.");
            } else {
                System.out.println("\nTotal IPv4 interfaces detected: " + count);
            }

        } catch (SocketException e) {
            System.err.println("Unable to retrieve network interfaces: " +
                    e.getMessage());
        } catch (SecurityException e) {
            System.err.println("Permission denied while accessing network information: " +
                    e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Convert IPv4 address into an unsigned 32-bit value stored in long.
    static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");

        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IPv4 address: " + ip);
        }

        long result = 0;

        for (String part : parts) {
            int octet = Integer.parseInt(part);

            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("Invalid IPv4 address: " + ip);
            }

            result = (result << 8) | octet;
        }

        return result;
    }

    // Convert an unsigned 32-bit value into dotted-decimal IPv4 notation.
    static String toIP(long ip) {
        return ((ip >> 24) & 255) + "." +
               ((ip >> 16) & 255) + "." +
               ((ip >> 8) & 255) + "." +
               (ip & 255);
    }

    // Best-effort classification based on common interface-name conventions.
    static String getConnectionType(String name) {
        if (name.startsWith("wlan")) {
            return "Wi-Fi";
        } else if (name.startsWith("rmnet")) {
            return "Mobile Data";
        } else if (name.startsWith("tun") || name.startsWith("tap")) {
            return "VPN / Tunnel";
        } else if (name.startsWith("eth")) {
            return "Ethernet";
        } else {
            return "Other / Unknown";
        }
    }
}

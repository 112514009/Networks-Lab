
import java.net.*;
import java.util.*;

public class IPv4SubnetCalculator {

    public static void main(String[] args) throws Exception {

        Enumeration<NetworkInterface> interfaces =
                NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {

            NetworkInterface network = interfaces.nextElement();

            if (!network.isUp() || network.isLoopback())
                continue;

            for (InterfaceAddress address :
                    network.getInterfaceAddresses()) {

                InetAddress inet = address.getAddress();

                if (!(inet instanceof Inet4Address))
                    continue;

                String ip = inet.getHostAddress();
                int cidr = address.getNetworkPrefixLength();

                long ipNum = ipToLong(ip);
                long mask = (0xFFFFFFFFL << (32 - cidr))
                            & 0xFFFFFFFFL;

                long networkAddress = ipNum & mask;
                long broadcast = networkAddress |
                                 (~mask & 0xFFFFFFFFL);

                System.out.println("\nIPv4 SUBNET CALCULATOR");
                System.out.println("----------------------");
                System.out.println("IP Address       : " + ip);
                System.out.println("CIDR             : /" + cidr);
                System.out.println("Subnet Mask      : " + toIP(mask));
                System.out.println("Network Address  : " + toIP(networkAddress));
                System.out.println("Broadcast Address: " + toIP(broadcast));

                System.out.println("Total IPs        : " +
                        (1L << (32 - cidr)));

                System.out.println("Usable Hosts     : " +
                        (cidr >= 31 ? (cidr == 31 ? 2 : 1) :
                        (1L << (32 - cidr)) - 2));
            }
        }
    }

    static long ipToLong(String ip) {
        long result = 0;

        for (String part : ip.split("\\.")) {
            result = (result << 8) | Integer.parseInt(part);
        }

        return result;
    }

    static String toIP(long ip) {
        return ((ip >> 24) & 255) + "." +
               ((ip >> 16) & 255) + "." +
               ((ip >> 8) & 255) + "." +
               (ip & 255);
    }
}

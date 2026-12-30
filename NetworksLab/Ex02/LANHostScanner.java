import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Concurrent LAN host discovery utility that detects the local IPv4 subnet prefix
 * and probes addresses {@code .1} through {@code .254} using a fixed thread pool.
 *
 * <p>Uses {@link InetAddress#isReachable(int)} to test host availability and prints
 * a summary report listing active hosts (with resolved hostnames) and a sample of
 * inactive or unreachable IP addresses.
 */
public class LANHostScanner {
    private final int threadPoolSize;
    private final int timeoutMs;

    /**
     * Creates a new {@code LANHostScanner} with the specified concurrency and timeout settings.
     *
     * @param threadPoolSize the number of worker threads used to probe hosts in parallel
     * @param timeoutMs the per-host reachability timeout in milliseconds
     */
    public LANHostScanner(int threadPoolSize, int timeoutMs) {
        this.threadPoolSize = threadPoolSize;
        this.timeoutMs = timeoutMs;
    }

    /**
     * Discovers the local subnet prefix, submits reachability tasks for all host IDs
     * from {@code .1} to {@code .254}, collects the results, and prints the scan report.
     * Guarantees thread pool shutdown in a {@code finally} block.
     *
     * @throws Exception if detecting the local subnet fails or a scan task throws an exception
     */
    public void scanLocalSubnet() throws Exception {
        String subnet = getLocalSubnetPrefix();
        System.out.println("Scanning Local Subnet: " + subnet + "1 to " + subnet + "254 ...");

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        try {
            Map<String, Future<Boolean>> futures = submitScanTasks(executor, subnet);
            List<String> activeHosts = new ArrayList<>();
            List<String> inactiveHosts = new ArrayList<>();

            collectScanResults(futures, activeHosts, inactiveHosts);
            printScanReport(activeHosts, inactiveHosts);
        } finally {
            executor.shutdown();
        }
    }

    /**
     * Inspects active, non-loopback network interfaces to find the first site-local
     * IPv4 address and extracts its first three octets as a subnet prefix (e.g., {@code "192.168.1."}).
     *
     * @return the dotted subnet prefix ending with a trailing period; defaults to {@code "192.168.1."}
     *         if no suitable local IPv4 address is found
     * @throws SocketException if an I/O or network-level error occurs while enumerating interfaces
     */
    public String getLocalSubnetPrefix() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface nif = interfaces.nextElement();
            if (!nif.isUp() || nif.isLoopback()) {
                continue;
            }
            Enumeration<InetAddress> addresses = nif.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) {
                    String ip = addr.getHostAddress();
                    return ip.substring(0, ip.lastIndexOf('.') + 1);
                }
            }
        }
        return "192.168.1.";
    }

    /**
     * Submits reachability-check tasks for host IDs {@code 1} through {@code 254}
     * within the given subnet prefix and preserves IP ordering using a {@link LinkedHashMap}.
     *
     * @param executor the thread pool used to execute the probe tasks concurrently
     * @param subnet the IPv4 subnet prefix ending with a dot (e.g., {@code "192.168.1."})
     * @return an ordered map linking each target IP address to its pending {@link Future} result
     */
    private Map<String, Future<Boolean>> submitScanTasks(ExecutorService executor, String subnet) {
        Map<String, Future<Boolean>> futures = new LinkedHashMap<>();
        for (int i = 1; i <= 254; i++) {
            final String hostIp = subnet + i;
            futures.put(hostIp, executor.submit(() -> isHostReachable(hostIp)));
        }
        return futures;
    }

    /**
     * Tests whether the given IP address is reachable within {@code timeoutMs} milliseconds.
     *
     * @param hostIp the IPv4 address to probe
     * @return {@code true} if the host responds as reachable, or {@code false} on timeout or error
     */
    private boolean isHostReachable(String hostIp) {
        try {
            InetAddress inet = InetAddress.getByName(hostIp);
            return inet.isReachable(timeoutMs);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Waits for each submitted scan {@link Future} to finish, resolves hostnames for
     * reachable hosts, and partitions IP addresses into active and inactive lists.
     *
     * @param futures the ordered map of IP addresses to their pending reachability futures
     * @param activeHosts output list populated with reachable entries in the format {@code "IP (hostname)"}
     * @param inactiveHosts output list populated with unreachable IP addresses
     * @throws Exception if retrieving a future's result or resolving an address fails
     */
    private void collectScanResults(
            Map<String, Future<Boolean>> futures,
            List<String> activeHosts,
            List<String> inactiveHosts) throws Exception {
        for (Map.Entry<String, Future<Boolean>> entry : futures.entrySet()) {
            String ip = entry.getKey();
            if (entry.getValue().get()) {
                String hostName = InetAddress.getByName(ip).getHostName();
                activeHosts.add(ip + " (" + hostName + ")");
            } else {
                inactiveHosts.add(ip);
            }
        }
    }

    /**
     * Prints a formatted summary showing all discovered online hosts and up to
     * ten sample inactive IP addresses.
     *
     * @param activeHosts list of reachable host strings with resolved hostnames
     * @param inactiveHosts list of unreachable IP address strings
     */
    private void printScanReport(List<String> activeHosts, List<String> inactiveHosts) {
        System.out.println("\n=== ACTIVE LAN HOSTS (" + activeHosts.size() + ") ===");
        activeHosts.forEach(h -> System.out.println("[ONLINE]  " + h));

        System.out.println("\n=== INACTIVE / UNREACHABLE LAN HOSTS (" + inactiveHosts.size() + ") ===");
        System.out.println("Sample Inactive IPs: " + inactiveHosts.subList(0, Math.min(10, inactiveHosts.size())) + " ...");
    }
}
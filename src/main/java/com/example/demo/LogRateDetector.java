package com.example.demo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Detects users who hit the same endpoint more than K times within a rolling,
 * inclusive T-second window.
 *
 * <p>Each log entry is "userId,timestamp,endpoint" with timestamps in ascending order.
 * A sliding window (Deque of timestamps) is kept per (user, endpoint) pair, so the
 * whole scan is O(N) amortized (each timestamp is added and evicted at most once),
 * plus O(U log U) to sort the resulting unique userIds.
 */
public class LogRateDetector {

    /**
     * @param logs list of "userId,timestamp,endpoint" strings, sorted by timestamp ascending
     * @param k    maximum allowed hits within the window; an alert fires when count &gt; k
     * @param t    window size in seconds (inclusive: window is [ts - t, ts])
     * @return sorted list of unique userIds that triggered at least one alert
     */
    public List<String> detect(List<String> logs, int k, int t) {
        Map<String, Deque<Integer>> windows = new HashMap<>();
        Set<String> flagged = new HashSet<>();

        for (String log : logs) {
            // Split into at most 3 parts so an endpoint containing commas stays intact.
            String[] parts = log.split(",", 3);
            String userId = parts[0].trim();
            int timestamp = Integer.parseInt(parts[1].trim());
            String endpoint = parts[2].trim();

            // Already flagged users can't change the result; skip further work.
            if (flagged.contains(userId)) {
                continue;
            }

            Deque<Integer> window = windows.computeIfAbsent(userId + ":" + endpoint, key -> new ArrayDeque<>());

            // Evict timestamps strictly older than (timestamp - t); boundary is inclusive.
            while (!window.isEmpty() && window.peekFirst() < timestamp - t) {
                window.pollFirst();
            }

            window.addLast(timestamp);

            if (window.size() > k) {
                flagged.add(userId);
                windows.remove(userId + ":" + endpoint);
            }
        }

        return flagged.stream().sorted().toList();
    }

    public static int countAlertEvents(List<Integer> timestamps, int windowSeconds, int threshold) {
        if (timestamps == null || timestamps.isEmpty())  {
            return 0;
        }
        if (timestamps.size() > 100000) {
            throw new IllegalArgumentException("Timestamps list size must be between 0 and 10^5");
        }
        if (threshold < 0 || threshold > 100000 ) {
            throw new IllegalArgumentException("Threshold must be between 0 and 10^5");
        }
        if (windowSeconds < 0 || windowSeconds > 1000000000) {
            throw new IllegalArgumentException("Window seconds must be between 0 and 10^9");
        }
        int count = 0;
        final Deque<Integer> window = new ArrayDeque<>();
        List<Integer> identicalTimestamps = new ArrayList<>();
        for (int i = 0; i < timestamps.size(); i++) {
            Integer timestamp = timestamps.get(i);
            // validate timestamp is within the allowed range and not null
            if (timestamp == null) {
                continue;
            }
            if (timestamp < 0 || timestamp > 1000000000) {
                throw new IllegalArgumentException("Timestamp at index " + i + " must be between 0 and 10^9");
            }
            // aggregate consecutive identical timestamps to avoid double counting
            if (identicalTimestamps.isEmpty() || identicalTimestamps.get(0).equals(timestamp)) {
                identicalTimestamps.add(timestamp);
            } else {
                identicalTimestamps.clear();
                identicalTimestamps.add(timestamp);
            }
            // skip processing if the next timestamp is identical to the current one
            if ( i < timestamps.size() - 1 && timestamp.equals(timestamps.get(i + 1))) {
                continue;
            }
            window.addAll(identicalTimestamps);
            // Logic to count alert events based on the given timestamps, windowSeconds, and threshold
            long timestampInWindow = (long) timestamp - windowSeconds;
            while (!window.isEmpty() && window.peekFirst() < timestampInWindow) {
                window.pollFirst();
            }
            if (window.size() > threshold) {
                count = count + identicalTimestamps.size();
            }
        }
        return count; // Placeholder for the countAlertEvents method implementation
    }

    /**
     *
     * @param logs
     * @param maxAvgLatency
     * @return
     */
    public static List<String> findUnhealthyServices(List<String> logs, int maxAvgLatency) {
        if (logs == null || logs.isEmpty()) {
            return Collections.emptyList();
        }
        return logs.stream()
                .filter(log -> log != null && !log.isEmpty())
                .map(log -> log.split(" "))
                .filter(parts -> parts.length == 3)
                .map(parts -> {
                    try {
                        return new Log(parts[0], Integer.parseInt(parts[1]), Long.parseLong(parts[2]));
                    } catch (NumberFormatException e) {
                        return null;
                    }
                }).filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Log::serviceName, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> {
                    List<Log> serviceLogList = entry.getValue();
                    return new ServiceStats(entry.getKey(),
                            (int) serviceLogList.stream().filter(log -> log.statusCode() >= 500).count(),
                            serviceLogList.stream().mapToLong(Log::latencyMs).sum(), serviceLogList.size());
                })
                .filter(serviceStats -> serviceStats.errorCount() >= 2 || serviceStats.totalLatency() > (long) maxAvgLatency * serviceStats.count())
                .sorted(Comparator.comparingInt(ServiceStats::errorCount).reversed().thenComparing(ServiceStats::serviceName))
                .map(ServiceStats::serviceName).collect(Collectors.toList());
    }

    private static record Log(String serviceName, int statusCode, long latencyMs) {};

    private static record ServiceStats(String serviceName, int errorCount, long totalLatency, int count) {};

    public static void main(String[] args) {
        testFindUnhealthyServices();
    }

    public static void testFindUnhealthyServices()  {
        // Test case 1
        List<String> logs1 = List.of(
                "auth-service 200 40",
                "auth-service 500 60",
                "auth-service 502 50",
                "billing-service 200 150",
                "billing-service 200 170",
                "search-service 503 80",
                "search-service 200 20");
        int maxAvgLatency1 = 100;
        if (List.of("auth-service", "billing-service").equals(findUnhealthyServices(logs1, maxAvgLatency1))) {
            System.out.println("Test case 1 passed.");
        } else {
            System.out.println("Test case 1 failed.");
        }
    }
}

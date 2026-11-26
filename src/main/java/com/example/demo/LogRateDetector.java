package com.example.demo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
}

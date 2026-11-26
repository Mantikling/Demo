package com.example.demo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public final class DeploymentScheduler {

    private DeploymentScheduler() {
    }

    /**
     * Minimum total time to deploy all services (longest weighted path in the DAG),
     * using Kahn's algorithm. Services with no unmet dependencies deploy in parallel.
     *
     * @param buildTime    buildTime[i] = minutes to deploy service i
     * @param dependencies each pair [u, v] means u must finish before v starts
     * @return the makespan, or -1 if the graph contains a cycle
     */
    public static int minDeployTime(int[] buildTime, int[][] dependencies) {
        int n = buildTime.length;

        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        int[] indegree = new int[n];
        for (int[] d : dependencies) {
            graph.get(d[0]).add(d[1]);
            indegree[d[1]]++;
        }

        // finish[v] = earliest time v can complete = buildTime[v] + max(finish[pred]).
        int[] finish = new int[n];
        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            finish[i] = buildTime[i];
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        int processed = 0;
        int result = 0;
        while (!queue.isEmpty()) {
            int u = queue.poll();
            processed++;
            result = Math.max(result, finish[u]);
            for (int v : graph.get(u)) {
                finish[v] = Math.max(finish[v], finish[u] + buildTime[v]);
                if (--indegree[v] == 0) {
                    queue.offer(v);
                }
            }
        }

        return processed == n ? result : -1;
    }
}

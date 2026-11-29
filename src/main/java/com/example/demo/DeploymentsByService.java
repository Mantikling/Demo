package com.example.demo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DeploymentsByService {

    /**
     * Fetches all deployments for the given environment and returns a map of service name to number of failed deployments
     * that have a duration greater than to minDurationSec.
     * • Pages are 1-indexed (page = 1, 2, ..., total_pages).
     * • total_pages may be 0 or data may be empty [].
     * @param client
     * @param environment
     * @param minDurationSec
     * @return
     * @throws Exception
     */
    public static Map<String, Integer> getFailedDeploymentsByService(
            DeploymentApiClient client,
            String environment,
            int minDurationSec) throws Exception {
        if (client == null || environment == null || environment.isBlank()) {
            return Collections.emptyMap();
        }
        int totalPages = 1;
        HashMap<String, Integer> failedDeploymentsByService = new HashMap<>();
        for (int page = 1; page <= totalPages; page++) {
            String currentPage = client.fetchPage(environment, page);
            if (currentPage == null || currentPage.isBlank()) {
                if (page > 1) {
                    // If we have already processed at least one page, we can assume there are no more pages.
                    break;
                }
                return Collections.emptyMap();
            }
            JSONObject root = new JSONObject(currentPage);
            if (page == 1) {
                // Parse total_pages from the first page
                totalPages = root.getInt("total_pages");
                if (totalPages == 0) {
                    return Collections.emptyMap();
                }
            }
            JSONArray data = root.getJSONArray("data");
            for (int i = 0; i < data.length(); i++) {
                JSONObject deployment = data.getJSONObject(i);
                // Process each deployment
                if (!environment.equals(deployment.getString("environment"))) {
                    continue;
                }
                String service = deployment.getString("service");
                String status = deployment.getString("status");
                int durationSec = deployment.getInt("duration_sec");
                if ("FAILED".equals(status) && durationSec > minDurationSec) {
                    failedDeploymentsByService.put(service, failedDeploymentsByService.getOrDefault(service,0) + 1);
                }
            }
        }
        return failedDeploymentsByService;
    }

    @FunctionalInterface
    public interface DeploymentApiClient {
        /**
         * Fetches a 1-indexed page from GET /api/deployments?env={environment}&page={page}
         * Returns raw JSON string.
         */
        String fetchPage(String environment, int page) throws Exception;
    }

}

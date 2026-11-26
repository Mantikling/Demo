package com.example.demo;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Fetches every page of GET {baseUrl}/api/transactions?page=N using
 * java.net.http.HttpClient and Jackson's ObjectMapper, keeps COMPLETED transactions with
 * amount > threshold, and returns the userId with the highest total spend
 * (ties broken lexicographically, smallest userId wins).
 *
 * Expected response shape:
 * {"page":1,"total_pages":3,"data":[{"id":1,"userId":"u1","amount":12.5,"status":"COMPLETED"}, ...]}
 */
public class TransactionAggregator {

    public record Transaction(String id, String userId, double amount, String status) {}

    record Page(@JsonProperty("total_pages") int totalPages, List<Transaction> data) {}

    private final ObjectMapper mapper = JsonMapper.builder().build();
    private final HttpClient client;
    private final String baseUrl;

    public TransactionAggregator(String baseUrl) {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(), baseUrl);
    }

    public TransactionAggregator(HttpClient client, String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /** Top spender among COMPLETED transactions with amount strictly above threshold. */
    public Optional<String> topSpender(double threshold) throws IOException, InterruptedException {
        Map<String, Double> totals = fetchAll().stream()
                .filter(t -> "COMPLETED".equals(t.status()))
                .filter(t -> t.amount() > threshold)
                .collect(Collectors.groupingBy(Transaction::userId,
                        Collectors.summingDouble(Transaction::amount)));

        return totals.entrySet().stream()
                .max(Map.Entry.<String, Double>comparingByValue()
                        // max() keeps the "greater" element, so reverse key order to prefer the smaller id on ties
                        .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
                .map(Map.Entry::getKey);
    }

    public List<Transaction> fetchAll() throws IOException, InterruptedException {
        Page first = fetchPage(1);
        List<Transaction> all = new ArrayList<>(first.data());
        for (int p = 2; p <= first.totalPages(); p++) {
            all.addAll(fetchPage(p).data());
        }
        return all;
    }

    private Page fetchPage(int page) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/transactions?page=" + page))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Page " + page + " failed with HTTP " + response.statusCode());
        }
        return parse(response.body());
    }

    private Page parse(String body) {
        Page page = mapper.readValue(body, Page.class);
        return page.data() == null ? new Page(page.totalPages(), List.of()) : page;
    }
}

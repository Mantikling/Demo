package com.example.demo;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionAggregatorTests {

    private HttpServer server;
    private Map<String, String> pages;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/transactions", ex -> {
            String page = ex.getRequestURI().getQuery().replace("page=", "");
            String body = pages.get(page);
            byte[] bytes = (body == null ? "" : body).getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(body == null ? 404 : 200, bytes.length);
            ex.getResponseBody().write(bytes);
            ex.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private TransactionAggregator aggregator() {
        return new TransactionAggregator("http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static String tx(int id, String user, double amount, String status) {
        return "{\"id\":%d,\"userId\":\"%s\",\"amount\":%s,\"status\":\"%s\"}".formatted(id, user, amount, status);
    }

    @Test
    void sumsAcrossPagesAndIgnoresPendingAndBelowThreshold() throws Exception {
        pages = Map.of(
                "1", "{\"page\":1,\"total_pages\":2,\"data\":[" + tx(1, "alice", 60, "COMPLETED") + ","
                        + tx(2, "bob", 500, "PENDING") + "," + tx(3, "bob", 40, "COMPLETED") + "]}",
                "2", "{\"page\":2,\"total_pages\":2,\"data\":[" + tx(4, "alice", 70, "COMPLETED") + ","
                        + tx(5, "bob", 120, "COMPLETED") + "]}");

        // threshold 50: alice 60+70=130, bob 120 (40 filtered, 500 pending)
        assertEquals("alice", aggregator().topSpender(50).orElseThrow());
    }

    @Test
    void tieBrokenLexicographically() throws Exception {
        pages = Map.of("1", "{\"page\":1,\"total_pages\":1,\"data\":[" + tx(1, "zed", 100, "COMPLETED") + ","
                + tx(2, "amy", 100, "COMPLETED") + "]}");

        assertEquals("amy", aggregator().topSpender(0).orElseThrow());
    }

    @Test
    void emptyWhenNothingQualifies() throws Exception {
        pages = Map.of("1", "{\"page\":1,\"total_pages\":1,\"data\":[" + tx(1, "amy", 10, "FAILED") + "]}");

        assertTrue(aggregator().topSpender(0).isEmpty());
    }
}

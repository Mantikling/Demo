package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class LogRateDetectorTests {

    private final LogRateDetector detector = new LogRateDetector();

    @Test
    void flagsUserExceedingKWithinInclusiveWindow() {
        List<String> logs = List.of(
                "bob,1,/a", "alice,1,/a", "alice,5,/a", "alice,10,/a");
        // K=2, T=9: window [1,10] holds 3 alice hits -> alert
        assertEquals(List.of("alice"), detector.detect(logs, 2, 9));
    }

    @Test
    void windowBoundaryIsInclusiveAndEvictsOlder() {
        List<String> logs = List.of("alice,1,/a", "alice,5,/a", "alice,11,/a");
        // T=9: at ts=11 window is [2,11] -> ts=1 evicted, only 2 hits
        assertEquals(List.of(), detector.detect(logs, 2, 9));
        // T=10: window [1,11] keeps all 3
        assertEquals(List.of("alice"), detector.detect(logs, 2, 10));
    }

    @Test
    void differentEndpointsAreCountedSeparately() {
        List<String> logs = List.of("alice,1,/a", "alice,2,/b", "alice,3,/c");
        assertEquals(List.of(), detector.detect(logs, 1, 10));
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void handlesHundredThousandEntriesQuickly() {
        int n = 100_000;
        List<String> logs = new ArrayList<>(n);
        // 1000 users x 100 hits each on one endpoint, timestamps ascending (1 per second).
        // user u hits at ts = u, u+1000, u+2000, ... so consecutive hits are 1000s apart.
        for (int ts = 0; ts < n; ts++) {
            logs.add(String.format("user%04d,%d,/api", ts % 1000, ts));
        }

        // T=3600 covers ~4 hits per user (1000s apart): K=3 flags everyone, K=4 flags no one.
        List<String> all = detector.detect(logs, 3, 3600);
        assertEquals(1000, all.size());
        assertEquals("user0000", all.get(0));
        assertEquals("user0999", all.get(999));

        assertEquals(List.of(), detector.detect(logs, 4, 3600));
    }

    @Test
    void resultIsSortedAndUnique() {
        List<String> logs = List.of(
                "zed,1,/a", "zed,2,/a", "amy,3,/a", "amy,4,/a", "zed,5,/a", "amy,6,/a", "amy,7,/a");
        assertEquals(List.of("amy", "zed"), detector.detect(logs, 1, 10));
    }
}

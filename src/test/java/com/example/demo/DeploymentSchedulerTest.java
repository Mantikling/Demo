package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DeploymentSchedulerTest {

    @Test
    void singleService() {
        assertEquals(5, DeploymentScheduler.minDeployTime(new int[] {5}, new int[][] {}));
    }

    @Test
    void independentServicesRunInParallel() {
        assertEquals(7, DeploymentScheduler.minDeployTime(new int[] {3, 7, 2}, new int[][] {}));
    }

    @Test
    void diamond() {
        // 0 -> 1 -> 3, 0 -> 2 -> 3 ; longest path is 0,2,3 = 2+6+1
        assertEquals(9, DeploymentScheduler.minDeployTime(
                new int[] {2, 3, 6, 1}, new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 3}}));
    }

    @Test
    void chain() {
        assertEquals(6, DeploymentScheduler.minDeployTime(
                new int[] {1, 2, 3}, new int[][] {{0, 1}, {1, 2}}));
    }

    @Test
    void cycleReturnsMinusOne() {
        assertEquals(-1, DeploymentScheduler.minDeployTime(
                new int[] {1, 1}, new int[][] {{0, 1}, {1, 0}}));
    }
}

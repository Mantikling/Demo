package com.example.demo;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongSupplier;

public final class ExpiringTokenStore {

    private final long ttlMillis;
    private final LongSupplier clockMillis;
    private final ConcurrentHashMap<String, UserExpiry> userTokenInfoStore;

    public ExpiringTokenStore(long ttlMillis, LongSupplier clockMillis) {
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("ttlMillis must be positive.");
        }
        if (clockMillis == null) {
            throw new IllegalArgumentException("clockMillis must not be null.");
        }
        this.ttlMillis = ttlMillis;
        this.clockMillis = clockMillis;
        userTokenInfoStore = new ConcurrentHashMap<>();
    }

    public void put(String token, String userId) {
        if (token == null || token.isBlank() || userId == null || userId.isBlank()) {
            return;
        }
        userTokenInfoStore.put(token, new UserExpiry(userId, clockMillis.getAsLong() + ttlMillis));
    }

    public Optional<String> getUserIfValid(String token) {
        return getUserExpiry(token).map(UserExpiry::userId);
    }

    public boolean revoke(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        AtomicBoolean revoked = new AtomicBoolean(false);
        userTokenInfoStore.computeIfPresent(token, (t, info) -> {
            if (clockMillis.getAsLong() < info.expiryAt()) {
                revoked.set(true);
            }
            return null;
        });
        return revoked.get();
    }

    public int activeCount() {
        final long now = clockMillis.getAsLong();
        userTokenInfoStore.forEach((key, value) -> {
            if (now >= value.expiryAt()) {
                userTokenInfoStore.remove(key, value);
            }
        });
        return userTokenInfoStore.size();
    }

    private Optional<UserExpiry> getUserExpiry(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        UserExpiry userExpiry = userTokenInfoStore.computeIfPresent(token, (t, info) -> {
            if (clockMillis.getAsLong() >= info.expiryAt()) {
                return null;
            }
            return info;
        });
        return Optional.ofNullable(userExpiry);
    }

    private record UserExpiry(String userId, long expiryAt) {}
}

package com.liftore.apis.authentication.serviceimpl;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

public class RDRateLimiter {

    private final int maxRequests;
    private final long timeFrameInSeconds;
    private final ConcurrentHashMap<String, UserRequestData> requestCounts = new ConcurrentHashMap<>();

    public RDRateLimiter(int maxRequests, long timeFrameInSeconds) {
        this.maxRequests = maxRequests;
        this.timeFrameInSeconds = timeFrameInSeconds;
    }

    public boolean isAllowed(String userId) {
        LocalDateTime now = LocalDateTime.now();
        requestCounts.compute(userId, (key, value) -> {
            if (value == null || value.getLastRequestTime().plusSeconds(timeFrameInSeconds).isBefore(now)) {
                // Reset the counter if the time frame has expired
                return new UserRequestData(1, now);
            } else {
                // Increment the counter if within the time frame
                value.incrementRequestCount();
                value.setLastRequestTime(now);
                return value;
            }
        });

        // Check if the user has exceeded the request limit
        return requestCounts.get(userId).getRequestCount() <= maxRequests;
    }

    // Inner class to hold the request count and last request time for each user
    private static class UserRequestData {
        private int requestCount;
        private LocalDateTime lastRequestTime;

        public UserRequestData(int requestCount, LocalDateTime lastRequestTime) {
            this.requestCount = requestCount;
            this.lastRequestTime = lastRequestTime;
        }

        public int getRequestCount() {
            return requestCount;
        }

        public void incrementRequestCount() {
            this.requestCount++;
        }

        public LocalDateTime getLastRequestTime() {
            return lastRequestTime;
        }

        public void setLastRequestTime(LocalDateTime lastRequestTime) {
            this.lastRequestTime = lastRequestTime;
        }
    }
}


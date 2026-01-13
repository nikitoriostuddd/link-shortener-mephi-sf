package com.linkshortener.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Link {
    private final String shortCode;
    private final String originalUrl;
    private final UUID ownerId;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private int clickLimit;
    private int clickCount;

    public Link(String shortCode, String originalUrl, UUID ownerId,
                int clickLimit, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.clickLimit = clickLimit;
        this.clickCount = 0;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isClickLimitReached() {
        return clickCount >= clickLimit;
    }

    public boolean isActive() {
        return !isExpired() && !isClickLimitReached();
    }

    public void incrementClickCount() {
        this.clickCount++;
    }

    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
    }

    // Getters
    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getClickLimit() {
        return clickLimit;
    }

    public int getClickCount() {
        return clickCount;
    }

    @Override
    public String toString() {
        return String.format("Link{shortCode='%s', originalUrl='%s', clicks=%d/%d, expires=%s, active=%s}",
                shortCode, originalUrl, clickCount, clickLimit, expiresAt, isActive());
    }
}
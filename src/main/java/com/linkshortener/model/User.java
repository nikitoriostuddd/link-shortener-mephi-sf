package com.linkshortener.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private final UUID id;
    private final LocalDateTime createdAt;
    private final List<String> linkShortCodes;

    public User(UUID id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
        this.linkShortCodes = new ArrayList<>();
    }

    public void addLink(String shortCode) {
        linkShortCodes.add(shortCode);
    }

    public void removeLink(String shortCode) {
        linkShortCodes.remove(shortCode);
    }

    public boolean hasLink(String shortCode) {
        return linkShortCodes.contains(shortCode);
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<String> getLinkShortCodes() {
        return new ArrayList<>(linkShortCodes);
    }

    @Override
    public String toString() {
        return String.format("User{id=%s, links=%d, created=%s}",
                id, linkShortCodes.size(), createdAt);
    }
}
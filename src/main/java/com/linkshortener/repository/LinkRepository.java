package com.linkshortener.repository;

import com.linkshortener.model.Link;

import java.util.*;
import java.util.stream.Collectors;

public class LinkRepository {
    private final Map<String, Link> links = new HashMap<>();

    public void save(Link link) {
        links.put(link.getShortCode(), link);
    }

    public Optional<Link> findByShortCode(String shortCode) {
        return Optional.ofNullable(links.get(shortCode));
    }

    public List<Link> findByOwnerId(UUID ownerId) {
        return links.values().stream()
                .filter(link -> link.getOwnerId().equals(ownerId))
                .collect(Collectors.toList());
    }

    public void delete(String shortCode) {
        links.remove(shortCode);
    }

    public boolean existsByShortCode(String shortCode) {
        return links.containsKey(shortCode);
    }

    public List<Link> findExpiredLinks() {
        return links.values().stream()
                .filter(Link::isExpired)
                .collect(Collectors.toList());
    }

    public List<Link> findAll() {
        return new ArrayList<>(links.values());
    }

    public int count() {
        return links.size();
    }
}
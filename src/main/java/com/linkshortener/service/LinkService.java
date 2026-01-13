package com.linkshortener.service;

import com.linkshortener.config.AppConfig;
import com.linkshortener.model.Link;
import com.linkshortener.repository.LinkRepository;

import java.awt.Desktop;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

public class LinkService {
    private final LinkRepository linkRepository;
    private final AppConfig config;
    private final NotificationService notificationService;
    private static final String BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    public LinkService(LinkRepository linkRepository, NotificationService notificationService) {
        this.linkRepository = linkRepository;
        this.config = AppConfig.getInstance();
        this.notificationService = notificationService;
    }

    public Link createShortLink(String originalUrl, UUID ownerId, Integer customClickLimit) {
        validateUrl(originalUrl);

        String shortCode = generateUniqueShortCode(originalUrl, ownerId);
        int clickLimit = customClickLimit != null ? customClickLimit : config.getDefaultClickLimit();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(config.getLinkTtlHours());

        Link link = new Link(shortCode, originalUrl, ownerId, clickLimit, expiresAt);
        linkRepository.save(link);

        return link;
    }

    public boolean openLink(String shortCode) {
        Optional<Link> linkOpt = linkRepository.findByShortCode(shortCode);

        if (linkOpt.isEmpty()) {
            notificationService.notifyLinkNotFound(shortCode);
            return false;
        }

        Link link = linkOpt.get();

        if (link.isExpired()) {
            notificationService.notifyLinkExpired(link);
            linkRepository.delete(shortCode);
            return false;
        }

        if (link.isClickLimitReached()) {
            notificationService.notifyClickLimitReached(link);
            return false;
        }

        link.incrementClickCount();
        linkRepository.save(link);

        try {
            Desktop.getDesktop().browse(new URI(link.getOriginalUrl()));
            return true;
        } catch (Exception e) {
            notificationService.notifyError("Failed to open URL: " + e.getMessage());
            return false;
        }
    }

    public List<Link> getUserLinks(UUID userId) {
        return linkRepository.findByOwnerId(userId);
    }

    public boolean deleteLink(String shortCode, UUID userId) {
        Optional<Link> linkOpt = linkRepository.findByShortCode(shortCode);

        if (linkOpt.isEmpty()) {
            notificationService.notifyLinkNotFound(shortCode);
            return false;
        }

        Link link = linkOpt.get();
        if (!link.getOwnerId().equals(userId)) {
            notificationService.notifyUnauthorized();
            return false;
        }

        linkRepository.delete(shortCode);
        return true;
    }

    public boolean updateClickLimit(String shortCode, UUID userId, int newLimit) {
        Optional<Link> linkOpt = linkRepository.findByShortCode(shortCode);

        if (linkOpt.isEmpty()) {
            notificationService.notifyLinkNotFound(shortCode);
            return false;
        }

        Link link = linkOpt.get();
        if (!link.getOwnerId().equals(userId)) {
            notificationService.notifyUnauthorized();
            return false;
        }

        if (newLimit < 1) {
            notificationService.notifyError("Click limit must be at least 1");
            return false;
        }

        link.setClickLimit(newLimit);
        linkRepository.save(link);
        return true;
    }

    public void cleanupExpiredLinks() {
        List<Link> expiredLinks = linkRepository.findExpiredLinks();
        for (Link link : expiredLinks) {
            linkRepository.delete(link.getShortCode());
            notificationService.notifyLinkExpired(link);
        }
    }

    private String generateUniqueShortCode(String originalUrl, UUID ownerId) {
        String input = originalUrl + ownerId.toString() + System.nanoTime();
        String hash = hashString(input);
        String shortCode = encodeBase62(hash).substring(0, config.getShortLinkLength());

        while (linkRepository.existsByShortCode(shortCode)) {
            input = input + System.nanoTime();
            hash = hashString(input);
            shortCode = encodeBase62(hash).substring(0, config.getShortLinkLength());
        }

        return shortCode;
    }

    private String hashString(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    private String encodeBase62(String hex) {
        long num = Math.abs(Long.parseLong(hex.substring(0, 15), 16));
        StringBuilder encoded = new StringBuilder();

        while (num > 0) {
            encoded.insert(0, BASE62_CHARS.charAt((int) (num % 62)));
            num /= 62;
        }

        return encoded.length() > 0 ? encoded.toString() : "0";
    }

    private void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be empty");
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }
    }

    public String getFullShortUrl(String shortCode) {
        return config.getBaseUrl() + shortCode;
    }
}
package com.linkshortener.service;

import com.linkshortener.model.Link;
import com.linkshortener.repository.LinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    private LinkService linkService;
    private LinkRepository linkRepository;
    private NotificationService notificationService;
    private UUID userId;

    @BeforeEach
    void setUp() {
        linkRepository = new LinkRepository();
        notificationService = new NotificationService();
        linkService = new LinkService(linkRepository, notificationService);
        userId = UUID.randomUUID();
    }

    @Test
    void shouldCreateShortLinkWithDefaultLimit() {
        Link link = linkService.createShortLink("https://example.com", userId, null);

        assertNotNull(link);
        assertNotNull(link.getShortCode());
        assertEquals("https://example.com", link.getOriginalUrl());
        assertEquals(userId, link.getOwnerId());
        assertEquals(100, link.getClickLimit()); // default from config
        assertTrue(link.getExpiresAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void shouldCreateShortLinkWithCustomLimit() {
        Link link = linkService.createShortLink("https://example.com", userId, 50);

        assertEquals(50, link.getClickLimit());
    }

    @Test
    void shouldGenerateUniqueShortCodesForDifferentUsers() {
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        Link link1 = linkService.createShortLink("https://example.com", user1, null);
        Link link2 = linkService.createShortLink("https://example.com", user2, null);

        assertNotEquals(link1.getShortCode(), link2.getShortCode());
    }

    @Test
    void shouldThrowExceptionForInvalidUrl() {
        assertThrows(IllegalArgumentException.class,
                () -> linkService.createShortLink("invalid-url", userId, null));

        assertThrows(IllegalArgumentException.class,
                () -> linkService.createShortLink("", userId, null));

        assertThrows(IllegalArgumentException.class,
                () -> linkService.createShortLink(null, userId, null));
    }

    @Test
    void shouldGetUserLinks() {
        linkService.createShortLink("https://example1.com", userId, null);
        linkService.createShortLink("https://example2.com", userId, null);
        linkService.createShortLink("https://example3.com", UUID.randomUUID(), null);

        List<Link> userLinks = linkService.getUserLinks(userId);

        assertEquals(2, userLinks.size());
        assertTrue(userLinks.stream().allMatch(l -> l.getOwnerId().equals(userId)));
    }

    @Test
    void shouldDeleteLinkWhenOwnerMatches() {
        Link link = linkService.createShortLink("https://example.com", userId, null);

        boolean deleted = linkService.deleteLink(link.getShortCode(), userId);

        assertTrue(deleted);
        assertFalse(linkRepository.existsByShortCode(link.getShortCode()));
    }

    @Test
    void shouldNotDeleteLinkWhenOwnerDoesNotMatch() {
        Link link = linkService.createShortLink("https://example.com", userId, null);
        UUID otherUser = UUID.randomUUID();

        boolean deleted = linkService.deleteLink(link.getShortCode(), otherUser);

        assertFalse(deleted);
        assertTrue(linkRepository.existsByShortCode(link.getShortCode()));
    }

    @Test
    void shouldUpdateClickLimitWhenOwnerMatches() {
        Link link = linkService.createShortLink("https://example.com", userId, 100);

        boolean updated = linkService.updateClickLimit(link.getShortCode(), userId, 200);

        assertTrue(updated);
        Link updatedLink = linkRepository.findByShortCode(link.getShortCode()).get();
        assertEquals(200, updatedLink.getClickLimit());
    }

    @Test
    void shouldNotUpdateClickLimitWhenOwnerDoesNotMatch() {
        Link link = linkService.createShortLink("https://example.com", userId, 100);
        UUID otherUser = UUID.randomUUID();

        boolean updated = linkService.updateClickLimit(link.getShortCode(), otherUser, 200);

        assertFalse(updated);
        Link unchangedLink = linkRepository.findByShortCode(link.getShortCode()).get();
        assertEquals(100, unchangedLink.getClickLimit());
    }

    @Test
    void shouldCleanupExpiredLinks() {
        // Create expired link
        Link expiredLink = new Link("EXP123", "https://example.com", userId,
                100, LocalDateTime.now().minusHours(1));
        linkRepository.save(expiredLink);

        // Create active link
        Link activeLink = linkService.createShortLink("https://example2.com", userId, null);

        linkService.cleanupExpiredLinks();

        assertFalse(linkRepository.existsByShortCode("EXP123"));
        assertTrue(linkRepository.existsByShortCode(activeLink.getShortCode()));
    }

    @Test
    void shouldNotUpdateClickLimitWhenLessThanOne() {
        Link link = linkService.createShortLink("https://example.com", userId, 100);

        boolean updated = linkService.updateClickLimit(link.getShortCode(), userId, 0);

        assertFalse(updated);
        assertEquals(100, linkRepository.findByShortCode(link.getShortCode()).get().getClickLimit());
    }
}
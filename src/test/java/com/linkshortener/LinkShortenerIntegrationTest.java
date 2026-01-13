package com.linkshortener;

import com.linkshortener.model.Link;
import com.linkshortener.repository.LinkRepository;
import com.linkshortener.repository.UserRepository;
import com.linkshortener.service.LinkService;
import com.linkshortener.service.NotificationService;
import com.linkshortener.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для проверки основных сценариев работы сервиса
 */
class LinkShortenerIntegrationTest {

    private LinkService linkService;
    private UserService userService;
    private LinkRepository linkRepository;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        linkRepository = new LinkRepository();
        userRepository = new UserRepository();
        NotificationService notificationService = new NotificationService();

        linkService = new LinkService(linkRepository, notificationService);
        userService = new UserService(userRepository);
    }

    @Test
    void testCompleteUserJourney_CreateListDeleteLink() {
        // Scenario: User creates account, creates link, lists links, deletes link

        // 1. Create user
        UUID userId = userService.createUser().getId();

        // 2. Create short link
        Link link = linkService.createShortLink("https://example.com/long-url", userId, 50);
        userService.addLinkToUser(userId, link.getShortCode());

        assertNotNull(link.getShortCode());
        assertEquals(50, link.getClickLimit());

        // 3. List user's links
        List<Link> userLinks = linkService.getUserLinks(userId);
        assertEquals(1, userLinks.size());

        // 4. Delete link
        boolean deleted = linkService.deleteLink(link.getShortCode(), userId);
        assertTrue(deleted);

        // 5. Verify link is gone
        userLinks = linkService.getUserLinks(userId);
        assertEquals(0, userLinks.size());
    }

    @Test
    void testMultipleUsersWithSameUrl_ShouldGetUniqueLinks() {
        // Scenario: Two users shorten the same URL and get different short codes

        UUID user1 = userService.createUser().getId();
        UUID user2 = userService.createUser().getId();

        String sameUrl = "https://example.com/same-page";

        Link link1 = linkService.createShortLink(sameUrl, user1, null);
        Link link2 = linkService.createShortLink(sameUrl, user2, null);

        assertNotEquals(link1.getShortCode(), link2.getShortCode());
        assertEquals(link1.getOriginalUrl(), link2.getOriginalUrl());
    }

    @Test
    void testClickLimitReached_ShouldBlockAccess() {
        // Scenario: Link with limit 2 should block after 2 clicks

        UUID userId = userService.createUser().getId();
        Link link = linkService.createShortLink("https://example.com", userId, 2);

        // Simulate clicks
        link.incrementClickCount();
        link.incrementClickCount();

        assertTrue(link.isClickLimitReached());
        assertFalse(link.isActive());
    }

    @Test
    void testExpiredLink_ShouldBeInactive() {
        // Scenario: Expired link should not be active

        UUID userId = UUID.randomUUID();
        Link expiredLink = new Link("EXP123", "https://example.com", userId,
                100, LocalDateTime.now().minusHours(1));

        assertTrue(expiredLink.isExpired());
        assertFalse(expiredLink.isActive());
    }

    @Test
    void testCleanupExpiredLinks_ShouldRemoveOnlyExpired() {
        // Scenario: Cleanup should remove expired links but keep active ones

        UUID userId = userService.createUser().getId();

        // Create expired link
        Link expiredLink = new Link("EXP123", "https://example.com", userId,
                100, LocalDateTime.now().minusHours(1));
        linkRepository.save(expiredLink);
        userService.addLinkToUser(userId, expiredLink.getShortCode());

        // Create active link
        Link activeLink = linkService.createShortLink("https://example.com", userId, null);
        userService.addLinkToUser(userId, activeLink.getShortCode());

        // Run cleanup
        linkService.cleanupExpiredLinks();

        // Verify
        assertFalse(linkRepository.existsByShortCode("EXP123"));
        assertTrue(linkRepository.existsByShortCode(activeLink.getShortCode()));
    }

    @Test
    void testUserCannotDeleteOthersLinks() {
        // Scenario: User A cannot delete User B's link

        UUID userA = userService.createUser().getId();
        UUID userB = userService.createUser().getId();

        Link linkA = linkService.createShortLink("https://example.com", userA, null);
        userService.addLinkToUser(userA, linkA.getShortCode());

        // User B tries to delete User A's link
        boolean deleted = linkService.deleteLink(linkA.getShortCode(), userB);

        assertFalse(deleted);
        assertTrue(linkRepository.existsByShortCode(linkA.getShortCode()));
    }

    @Test
    void testUserCannotEditOthersLinks() {
        // Scenario: User A cannot edit User B's link

        UUID userA = userService.createUser().getId();
        UUID userB = userService.createUser().getId();

        Link linkA = linkService.createShortLink("https://example.com", userA, 100);
        userService.addLinkToUser(userA, linkA.getShortCode());

        // User B tries to edit User A's link
        boolean updated = linkService.updateClickLimit(linkA.getShortCode(), userB, 200);

        assertFalse(updated);
        assertEquals(100, linkRepository.findByShortCode(linkA.getShortCode()).get().getClickLimit());
    }

    @Test
    void testMultipleLinksPerUser() {
        // Scenario: User creates multiple links and manages them

        UUID userId = userService.createUser().getId();

        Link link1 = linkService.createShortLink("https://example1.com", userId, 50);
        Link link2 = linkService.createShortLink("https://example2.com", userId, 100);
        Link link3 = linkService.createShortLink("https://example3.com", userId, 150);

        userService.addLinkToUser(userId, link1.getShortCode());
        userService.addLinkToUser(userId, link2.getShortCode());
        userService.addLinkToUser(userId, link3.getShortCode());

        List<Link> userLinks = linkService.getUserLinks(userId);

        assertEquals(3, userLinks.size());
        assertTrue(userLinks.stream().allMatch(l -> l.getOwnerId().equals(userId)));
    }

    @Test
    void testEditLinkClickLimit() {
        // Scenario: User updates click limit of their link

        UUID userId = userService.createUser().getId();
        Link link = linkService.createShortLink("https://example.com", userId, 100);

        boolean updated = linkService.updateClickLimit(link.getShortCode(), userId, 200);

        assertTrue(updated);
        Link updatedLink = linkRepository.findByShortCode(link.getShortCode()).get();
        assertEquals(200, updatedLink.getClickLimit());
    }
}
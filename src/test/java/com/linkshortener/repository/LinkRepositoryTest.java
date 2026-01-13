package com.linkshortener.repository;

import com.linkshortener.model.Link;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkRepositoryTest {

    private LinkRepository repository;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        repository = new LinkRepository();
        ownerId = UUID.randomUUID();
    }

    @Test
    void shouldSaveAndFindLinkByShortCode() {
        Link link = new Link("ABC123", "https://example.com", ownerId,
                100, LocalDateTime.now().plusHours(24));

        repository.save(link);
        Optional<Link> found = repository.findByShortCode("ABC123");

        assertTrue(found.isPresent());
        assertEquals("ABC123", found.get().getShortCode());
        assertEquals("https://example.com", found.get().getOriginalUrl());
    }

    @Test
    void shouldReturnEmptyWhenLinkNotFound() {
        Optional<Link> found = repository.findByShortCode("NOTEXIST");
        assertFalse(found.isPresent());
    }

    @Test
    void shouldFindLinksByOwnerId() {
        Link link1 = new Link("ABC123", "https://example1.com", ownerId,
                100, LocalDateTime.now().plusHours(24));
        Link link2 = new Link("XYZ789", "https://example2.com", ownerId,
                100, LocalDateTime.now().plusHours(24));
        Link link3 = new Link("DEF456", "https://example3.com", UUID.randomUUID(),
                100, LocalDateTime.now().plusHours(24));

        repository.save(link1);
        repository.save(link2);
        repository.save(link3);

        List<Link> userLinks = repository.findByOwnerId(ownerId);

        assertEquals(2, userLinks.size());
        assertTrue(userLinks.stream().allMatch(l -> l.getOwnerId().equals(ownerId)));
    }

    @Test
    void shouldDeleteLink() {
        Link link = new Link("ABC123", "https://example.com", ownerId,
                100, LocalDateTime.now().plusHours(24));

        repository.save(link);
        assertTrue(repository.existsByShortCode("ABC123"));

        repository.delete("ABC123");
        assertFalse(repository.existsByShortCode("ABC123"));
    }

    @Test
    void shouldFindExpiredLinks() {
        Link expiredLink = new Link("EXP123", "https://example.com", ownerId,
                100, LocalDateTime.now().minusHours(1));
        Link activeLink = new Link("ACT123", "https://example.com", ownerId,
                100, LocalDateTime.now().plusHours(24));

        repository.save(expiredLink);
        repository.save(activeLink);

        List<Link> expired = repository.findExpiredLinks();

        assertEquals(1, expired.size());
        assertEquals("EXP123", expired.get(0).getShortCode());
    }

    @Test
    void shouldReturnCorrectCount() {
        assertEquals(0, repository.count());

        repository.save(new Link("ABC123", "https://example.com", ownerId,
                100, LocalDateTime.now().plusHours(24)));
        repository.save(new Link("XYZ789", "https://example.com", ownerId,
                100, LocalDateTime.now().plusHours(24)));

        assertEquals(2, repository.count());
    }
}
package com.linkshortener.service;

import com.linkshortener.model.User;
import com.linkshortener.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService userService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);
    }

    @Test
    void shouldCreateNewUser() {
        User user = userService.createUser();

        assertNotNull(user);
        assertNotNull(user.getId());
        assertTrue(userRepository.existsById(user.getId()));
    }

    @Test
    void shouldGetExistingUser() {
        User user = userService.createUser();
        UUID userId = user.getId();

        Optional<User> found = userService.getUser(userId);

        assertTrue(found.isPresent());
        assertEquals(userId, found.get().getId());
    }

    @Test
    void shouldReturnEmptyForNonExistingUser() {
        Optional<User> found = userService.getUser(UUID.randomUUID());
        assertFalse(found.isPresent());
    }

    @Test
    void shouldGetOrCreateExistingUser() {
        User user = userService.createUser();
        UUID userId = user.getId();

        User retrieved = userService.getOrCreateUser(userId);

        assertEquals(userId, retrieved.getId());
        assertEquals(1, userRepository.count()); // Should not create new user
    }

    @Test
    void shouldCreateUserWhenNotExists() {
        UUID newUserId = UUID.randomUUID();

        User user = userService.getOrCreateUser(newUserId);

        assertEquals(newUserId, user.getId());
        assertTrue(userRepository.existsById(newUserId));
    }

    @Test
    void shouldAddLinkToUser() {
        UUID userId = UUID.randomUUID();

        userService.addLinkToUser(userId, "ABC123");

        User user = userRepository.findById(userId).get();
        assertTrue(user.hasLink("ABC123"));
        assertEquals(1, user.getLinkShortCodes().size());
    }

    @Test
    void shouldRemoveLinkFromUser() {
        UUID userId = UUID.randomUUID();
        userService.addLinkToUser(userId, "ABC123");

        userService.removeLinkFromUser(userId, "ABC123");

        User user = userRepository.findById(userId).get();
        assertFalse(user.hasLink("ABC123"));
        assertEquals(0, user.getLinkShortCodes().size());
    }

    @Test
    void shouldCheckIfUserOwnsLink() {
        UUID userId = UUID.randomUUID();
        userService.addLinkToUser(userId, "ABC123");

        assertTrue(userService.userOwnsLink(userId, "ABC123"));
        assertFalse(userService.userOwnsLink(userId, "XYZ789"));
        assertFalse(userService.userOwnsLink(UUID.randomUUID(), "ABC123"));
    }
}
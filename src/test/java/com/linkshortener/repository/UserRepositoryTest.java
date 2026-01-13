package com.linkshortener.repository;

import com.linkshortener.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    private UserRepository repository;
    private UUID userId;

    @BeforeEach
    void setUp() {
        repository = new UserRepository();
        userId = UUID.randomUUID();
    }

    @Test
    void shouldSaveAndFindUserById() {
        User user = new User(userId);
        repository.save(user);

        Optional<User> found = repository.findById(userId);

        assertTrue(found.isPresent());
        assertEquals(userId, found.get().getId());
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        Optional<User> found = repository.findById(UUID.randomUUID());
        assertFalse(found.isPresent());
    }

    @Test
    void shouldCheckIfUserExists() {
        User user = new User(userId);
        repository.save(user);

        assertTrue(repository.existsById(userId));
        assertFalse(repository.existsById(UUID.randomUUID()));
    }

    @Test
    void shouldReturnCorrectCount() {
        assertEquals(0, repository.count());

        repository.save(new User(UUID.randomUUID()));
        repository.save(new User(UUID.randomUUID()));

        assertEquals(2, repository.count());
    }
}
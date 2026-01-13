package com.linkshortener.service;

import com.linkshortener.model.User;
import com.linkshortener.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser() {
        UUID userId = UUID.randomUUID();
        User user = new User(userId);
        userRepository.save(user);
        return user;
    }

    public Optional<User> getUser(UUID userId) {
        return userRepository.findById(userId);
    }

    public User getOrCreateUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseGet(() -> {
                    User user = new User(userId);
                    userRepository.save(user);
                    return user;
                });
    }

    public void addLinkToUser(UUID userId, String shortCode) {
        User user = getOrCreateUser(userId);
        user.addLink(shortCode);
        userRepository.save(user);
    }

    public void removeLinkFromUser(UUID userId, String shortCode) {
        Optional<User> userOpt = userRepository.findById(userId);
        userOpt.ifPresent(user -> {
            user.removeLink(shortCode);
            userRepository.save(user);
        });
    }

    public boolean userOwnsLink(UUID userId, String shortCode) {
        return userRepository.findById(userId)
                .map(user -> user.hasLink(shortCode))
                .orElse(false);
    }
}
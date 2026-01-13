package com.linkshortener.repository;

import com.linkshortener.model.User;

import java.util.*;

public class UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    public void save(User user) {
        users.put(user.getId(), user);
    }

    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    public boolean existsById(UUID id) {
        return users.containsKey(id);
    }

    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public int count() {
        return users.size();
    }
}
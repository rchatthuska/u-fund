package com.ufund.api.ufundapi.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.User;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Repository
public class UserFileRepository implements UserRepository {
    private final Map<String, User> users;
    private final ObjectMapper objectMapper;
    private final Path path;

    public UserFileRepository(@Value("${ufund.users.file}") String filename,
            ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.users = load();
    }

    // Load JSON file into memory
    private Map<String, User> load() {
        if (!Files.exists(path)) {
            return new HashMap<>();
        }

        Map<String, User> loaded = objectMapper.readValue(path.toFile(),
                new TypeReference<Map<String, User>>() {
                });
        return new HashMap<>(loaded);
    }

    // save memory map back to JSON file
    private void save() {
        try {
            objectMapper.writerFor(Map.class).writeValue(path, users);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save user file", e);
        }
    }

    @Override
    public synchronized Optional<User> get(String username) {
        return Optional.ofNullable(users.get(username));
    }

    // never overwritten an existing account
    @Override
    public synchronized boolean create(User user) {
        if (users.containsKey(user.username())) {
            return false;
        }
        users.put(user.username(), user);
        save();
        return true;
    }

    @Override
    public synchronized boolean update(User user) {
        if (!users.containsKey(user.username())) {
            return false;
        }
        users.put(user.username(), user);
        save();
        return true;
    }
}

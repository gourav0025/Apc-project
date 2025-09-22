package com.skillstream.service;

import com.skillstream.models.User;
import com.skillstream.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final Map<String, String> sessions = new ConcurrentHashMap<>(); // token -> username

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean register(String username, String password) {
        if (userRepository.existsByUsername(username)) return false;
        User u = new User();
        u.setUsername(username);
        u.setPassword(password); // plain text (demo)
        userRepository.save(u);
        return true;
    }

    public Optional<String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password))
                .map(u -> {
                    String token = UUID.randomUUID().toString();
                    sessions.put(token, u.getUsername());
                    return token;
                });
    }

    public boolean isValid(String token) {
        return token != null && sessions.containsKey(token);
    }

    public Optional<String> usernameFor(String token) {
        return Optional.ofNullable(sessions.get(token));
    }

    public void logout(String token) {
        if (token != null) sessions.remove(token);
    }
}

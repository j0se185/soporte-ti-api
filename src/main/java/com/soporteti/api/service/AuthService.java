package com.soporteti.api.service;

import com.soporteti.api.model.User;
import com.soporteti.api.repo.UserRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

// servicio de autenticacion basica con token tipo bearer
@Service
public class AuthService {

    private final UserRepository userRepo;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // genera un token aleatorio en hexadecimal
    public String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    // extrae el token del header "authorization: bearer <token>"
    public String extractToken(String authorization) {
        if (authorization == null) return null;
        String lower = authorization.toLowerCase();
        if (!lower.startsWith("bearer ")) return null;
        return authorization.substring(7).trim();
    }

    // busca usuario por token
    public User getUserByToken(String token) {
        if (token == null || token.isEmpty()) return null;
        return userRepo.findByApiToken(token).orElse(null);
    }
}

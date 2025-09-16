package com.soporteti.api.controller;

import com.soporteti.api.dto.*;
import com.soporteti.api.model.User;
import com.soporteti.api.repo.UserRepository;
import com.soporteti.api.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

// controlador de autenticacion
@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthService authService;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder, AuthService authService) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.authService = authService;
    }

    // endpoint de login: recibe username y password, devuelve token y datos
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        LoginResponse res = new LoginResponse();
        // valida entrada basica
        if (req == null || req.username == null || req.password == null) {
            res.ok = false; return res;
        }
        User u = userRepo.findByUsername(req.username).orElse(null);
        if (u == null || !encoder.matches(req.password, u.passwordHash)) {
            res.ok = false; return res;
        }
        // genera token y guarda
        String token = authService.newToken();
        u.apiToken = token;
        userRepo.save(u);

        // arma respuesta
        res.ok = true;
        res.token = token;
        ApiUser au = new ApiUser();
        au.id = u.id;
        au.username = u.username;
        au.full_name = u.fullName;
        au.email = u.email;
        au.role = u.role.name();
        res.user = au;
        return res;
    }
}

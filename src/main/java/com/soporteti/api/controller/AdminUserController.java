package com.soporteti.api.controller;

import com.soporteti.api.dto.ApiUser;
import com.soporteti.api.dto.CreateUserRequest;
import com.soporteti.api.dto.UpdateUserRequest;
import com.soporteti.api.model.Role;
import com.soporteti.api.model.User;
import com.soporteti.api.repo.UserRepository;
import com.soporteti.api.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthService auth;

    public AdminUserController(UserRepository userRepo, PasswordEncoder encoder, AuthService auth) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.auth = auth;
    }

    // ===== helpers =====
    private void requireAdmin(String authorization) {
        User u = auth.getUserByToken(auth.extractToken(authorization));
        if (u == null || u.role != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "se requiere rol admin");
        }
    }

    private static ApiUser toApi(User u) {
        ApiUser au = new ApiUser();
        au.id = u.id;
        au.username = u.username;
        au.full_name = u.fullName;
        au.email = u.email;
        au.role = (u.role != null ? u.role.name() : null);
        return au;
    }

    private static Role parseRoleOrNull(String r) {
        if (r == null || r.isBlank()) return null;
        String v = r.trim().toUpperCase(Locale.ROOT);
        switch (v) {
            case "ADMIN": return Role.ADMIN;
            case "TECH":  return Role.TECH;
            case "USER":  return Role.USER;
            default: throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "rol invalido");
        }
    }

    // ===== crear usuario =====
    @PostMapping(value = "/users", consumes = "application/json", produces = "application/json")
    public ApiUser createUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody CreateUserRequest req
    ) {
        requireAdmin(authorization);

        if (req == null
                || req.username == null || req.username.isBlank()
                || req.password == null || req.password.isBlank()
                || req.full_name == null || req.full_name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "username, password y full_name son obligatorios");
        }

        String username = req.username.trim();
        if (userRepo.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username ya existe");
        }

        Role role = parseRoleOrNull(req.role);
        if (role == null) role = Role.USER;

        User u = new User();
        u.username = username;
        u.passwordHash = encoder.encode(req.password.trim());
        u.fullName = req.full_name.trim();
        u.email = (req.email == null || req.email.isBlank()) ? "" : req.email.trim();
        u.role = role;

        userRepo.save(u);
        return toApi(u);
    }

    // ===== listar todos =====
    @GetMapping("/users")
    public List<ApiUser> listUsers(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) String role
    ) {
        requireAdmin(authorization);

        List<User> fuente;
        if (role != null && !role.isBlank()) {
            fuente = userRepo.findByRole(parseRoleOrNull(role));
        } else {
            fuente = userRepo.findAll();
        }
        return fuente.stream().map(AdminUserController::toApi).collect(Collectors.toList());
    }

    // ===== listar solo técnicos =====
    @GetMapping("/techs")
    public List<ApiUser> listTechs(
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        requireAdmin(authorization);
        return userRepo.findByRole(Role.TECH).stream().map(AdminUserController::toApi).collect(Collectors.toList());
    }

    // ===== DETALLE (plural) =====
    @GetMapping("/users/{id}")
    public ApiUser getUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id
    ) {
        requireAdmin(authorization);
        User u = userRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return toApi(u);
    }

    // ===== DETALLE (alias singular) =====
    @GetMapping("/user/{id}")
    public ApiUser getUserAlt(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id
    ) {
        return getUser(authorization, id);
    }

    // ===== actualizar =====
    @PutMapping("/users/{id}")
    public ApiUser updateUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @RequestBody UpdateUserRequest body
    ) {
        requireAdmin(authorization);
        User u = userRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (body.username != null && !body.username.isBlank()) u.username = body.username.trim();
        if (body.full_name != null && !body.full_name.isBlank()) u.fullName = body.full_name.trim();
        if (body.email != null) u.email = body.email.trim();
        Role r = parseRoleOrNull(body.role);
        if (r != null) u.role = r;

        userRepo.save(u);
        return toApi(u);
    }

    // ===== cambiar contraseña =====
    // Acepta {"newPassword":"..."} o {"password":"..."}
    @PostMapping("/users/{id}/password")
    public ApiUser setPassword(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        requireAdmin(authorization);
        User u = userRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String np = null;
        if (body != null) {
            np = body.get("newPassword");
            if (np == null) np = body.get("password");
        }
        if (np == null || np.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing password");
        }
        u.passwordHash = encoder.encode(np.trim());
        userRepo.save(u);
        return toApi(u);
    }
}

package com.soporteti.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// entidad user mapeada a la tabla "users"
@Entity
@Table(name = "users")
public class User {

    // identificador primario autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // nombre de usuario unico
    @Column(nullable = false, unique = true, length = 50)
    public String username;

    // hash de la contraseña (bcrypt)
    @Column(nullable = false, length = 255)
    public String passwordHash;

    // nombre completo
    @Column(nullable = false, length = 100)
    public String fullName;

    // correo
    @Column(nullable = false, length = 120)
    public String email;

    // rol (admin o user)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Role role = Role.USER;

    // token de api para autenticacion tipo bearer
    @Column(length = 64)
    public String apiToken;

    // fecha de creacion
    @Column(nullable = false)
    public LocalDateTime createdAt;

    // constructor vacio requerido por jpa
    public User() {}

    // antes de insertar, coloca la fecha si es nula
    @PrePersist
    public void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}

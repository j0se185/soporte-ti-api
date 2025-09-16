package com.soporteti.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// entidad ticket para registrar requerimientos
@Entity
@Table(name = "tickets")
public class Ticket {

    // id autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // usuario que creo el ticket
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public User user;

    // tecnico asignado (opcional)
    @ManyToOne(optional = true)
    @JoinColumn(name = "assignee_id")
    public User assignee;

    // titulo del ticket
    @Column(nullable = false, length = 200)
    public String title;

    // descripcion detallada
    @Column(nullable = false, columnDefinition = "TEXT")
    public String description;

    // LUGAR / UBICACIÓN (opcional)
    @Column(name = "location", length = 120)
    public String location;

    // estado actual (por defecto new para evitar null)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status = Status.NEW;

    // prioridad
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Priority priority = Priority.MEDIUM;

    // fechas
    @Column(nullable = false)
    public LocalDateTime createdAt;

    @Column(nullable = false)
    public LocalDateTime updatedAt;

    // PAPELERA
    @Column(nullable = false)
    public boolean deleted = false;

    public LocalDateTime deletedAt;

    public Ticket() {}

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

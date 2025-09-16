package com.soporteti.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// entidad de comentarios de ticket
@Entity
@Table(name = "ticket_comments")
public class TicketComment {

    // id autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // referencia al ticket
    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id")
    public Ticket ticket;

    // autor del comentario
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public User user;

    // texto del comentario
    @Column(nullable = false, columnDefinition = "TEXT")
    public String message;

    // marca si este comentario es la solucion propuesta por el tecnico
    @Column(columnDefinition = "TINYINT(1) DEFAULT 0")
    public boolean isSolution = false;

    // marca si es un comentario de sistema (por ejemplo verificacion/aprobacion)
    @Column(columnDefinition = "TINYINT(1) DEFAULT 0")
    public boolean isSystem = false;

    // fecha de creacion
    @Column(nullable = false)
    public LocalDateTime createdAt;

    public TicketComment() {}

    @PrePersist
    public void onCreate() {
        // setea la fecha al crear
        createdAt = LocalDateTime.now();
    }
}

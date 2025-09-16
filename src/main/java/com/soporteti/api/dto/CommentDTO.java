package com.soporteti.api.dto;

// dto de comentario para respuestas
public class CommentDTO {
    public Long id;
    public String message;
    public String created_at;
    public ApiUser user;
    public boolean is_solution; // true si el tecnico marco este comentario como solucion
    public boolean is_system;   // true si fue generado por el flujo de verificacion/aprobacion
}


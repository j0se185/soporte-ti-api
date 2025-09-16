package com.soporteti.api.repo;

import com.soporteti.api.model.Ticket;
import com.soporteti.api.model.TicketComment; // importa el modelo correcto
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// repositorio jpa para comentarios
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    // devuelve comentarios de un ticket en orden cronologico
    List<TicketComment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
}

package com.soporteti.api.repo;

import com.soporteti.api.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// repositorio jpa para tickets
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // ====== MÉTODOS EXISTENTES (compatibilidad) ======
    List<Ticket> findAllByOrderByUpdatedAtDesc();
    List<Ticket> findAllByUserOrderByUpdatedAtDesc(User user);
    List<Ticket> findAllByAssigneeOrderByUpdatedAtDesc(User assignee);

    @Query("""
        select t from Ticket t
        where t.assignee = :assignee
          and (:status is null or t.status = :status)
          and (:priority is null or t.priority = :priority)
          and (
                :q is null or :q = '' or
                lower(t.title) like lower(concat('%', :q, '%')) or
                lower(t.description) like lower(concat('%', :q, '%'))
              )
        order by t.updatedAt desc
    """)
    List<Ticket> searchAssigned(@Param("assignee") User assignee,
                                @Param("status") Status status,
                                @Param("priority") Priority priority,
                                @Param("q") String q);

    // ====== NUEVOS MÉTODOS CON PAPELERA ======
    List<Ticket> findAllByDeletedOrderByUpdatedAtDesc(boolean deleted);
    List<Ticket> findAllByUserAndDeletedOrderByUpdatedAtDesc(User user, boolean deleted);
    List<Ticket> findAllByAssigneeAndDeletedOrderByUpdatedAtDesc(User assignee, boolean deleted);

    @Query("""
        select t from Ticket t
        where t.assignee = :assignee
          and t.deleted = :deleted
          and (:status is null or t.status = :status)
          and (:priority is null or t.priority = :priority)
          and (
                :term is null or :term = '' or
                lower(t.title) like lower(concat('%', :term, '%')) or
                lower(t.description) like lower(concat('%', :term, '%'))
              )
        order by t.updatedAt desc
    """)
    List<Ticket> searchAssigned(@Param("assignee") User assignee,
                                @Param("status") Status status,
                                @Param("priority") Priority priority,
                                @Param("term") String term,
                                @Param("deleted") boolean deleted);
}

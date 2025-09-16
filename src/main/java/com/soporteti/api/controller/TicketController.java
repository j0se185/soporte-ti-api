package com.soporteti.api.controller;

import com.soporteti.api.dto.*;
import com.soporteti.api.model.*;
import com.soporteti.api.repo.*;
import com.soporteti.api.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class TicketController {

    private final TicketRepository ticketRepo;
    private final TicketCommentRepository commentRepo;
    private final UserRepository userRepo;
    private final AuthService auth;

    public TicketController(TicketRepository ticketRepo,
                            TicketCommentRepository commentRepo,
                            UserRepository userRepo,
                            AuthService auth) {
        this.ticketRepo = ticketRepo;
        this.commentRepo = commentRepo;
        this.userRepo = userRepo;
        this.auth = auth;
    }

    // ===== helpers =====
    private User requireUser(String authorization) {
        String token = auth.extractToken(authorization);
        User u = auth.getUserByToken(token);
        if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "token invalido o faltante");
        return u;
    }

    private void requireAdmin(User u) {
        if (u.role != Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "se requiere rol admin");
    }

    private ApiUser toApiUser(User u) {
        if (u == null) return null;
        ApiUser au = new ApiUser();
        au.id = u.id;
        au.username = u.username;
        au.full_name = u.fullName;
        au.email = u.email;
        au.role = u.role.name();
        return au;
    }

    private TicketSummary toSummary(Ticket t) {
        TicketSummary s = new TicketSummary();
        s.id = t.id;
        s.title = t.title;
        s.status = t.status.name();
        s.priority = t.priority.name();
        s.updated_at = (t.updatedAt != null) ? t.updatedAt.toString() : null;

        // NUEVOS
        s.created_at = (t.createdAt != null) ? t.createdAt.toString() : null;
        s.user_name = (t.user != null) ? (t.user.fullName != null ? t.user.fullName : t.user.username) : null;
        s.assignee_name = (t.assignee != null) ? (t.assignee.fullName != null ? t.assignee.fullName : t.assignee.username) : null;
        s.location = t.location;
        return s;
    }

    private CommentDTO toCommentDTO(TicketComment c) {
        CommentDTO cd = new CommentDTO();
        cd.id = c.id;
        cd.message = c.message;
        cd.created_at = c.createdAt.toString();
        cd.user = toApiUser(c.user);
        cd.is_solution = c.isSolution;
        cd.is_system = c.isSystem;
        return cd;
    }

    private TicketDetail toDetail(Ticket t) {
        TicketDetail d = new TicketDetail();
        d.id = t.id;
        d.title = t.title;
        d.description = t.description;
        d.status = t.status.name();
        d.priority = t.priority.name();
        d.created_at = (t.createdAt != null) ? t.createdAt.toString() : null;
        d.updated_at = (t.updatedAt != null) ? t.updatedAt.toString() : null;
        d.location = t.location;          // <-- NUEVO
        d.user = toApiUser(t.user);
        d.assignee = toApiUser(t.assignee);
        // comentarios
        List<TicketComment> comments = commentRepo.findByTicketOrderByCreatedAtAsc(t);
        List<CommentDTO> out = new ArrayList<>();
        for (TicketComment c : comments) out.add(toCommentDTO(c));
        d.comments = out;
        return d;
    }

    // ===== endpoints =====

    // Lista (admin ve todos; usuario ve los suyos). Soporta ?trash=true|false
    @GetMapping("/tickets")
    public List<TicketSummary> listTickets(@RequestHeader(value="Authorization", required=false) String authorization,
                                           @RequestParam(value="trash", required=false, defaultValue="false") boolean trash) {
        User u = requireUser(authorization);
        List<Ticket> list = (u.role == Role.ADMIN)
                ? ticketRepo.findAllByDeletedOrderByUpdatedAtDesc(trash)
                : ticketRepo.findAllByUserAndDeletedOrderByUpdatedAtDesc(u, trash);
        List<TicketSummary> out = new ArrayList<>();
        for (Ticket t : list) out.add(toSummary(t));
        return out;
    }

    // Lista del técnico autenticado con filtros y papelera
    @GetMapping("/tech/tickets")
    public List<TicketSummary> myAssigned(@RequestHeader(value="Authorization", required=false) String authorization,
                                          @RequestParam(required=false) String status,
                                          @RequestParam(required=false) String priority,
                                          @RequestParam(required=false, name="q") String q,
                                          @RequestParam(value="trash", required=false, defaultValue="false") boolean trash) {
        User tech = requireUser(authorization);
        if (tech.role != Role.TECH) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "se requiere rol tech");

        Status s = null;
        Priority p = null;
        if (status != null && !status.isBlank()) try { s = Status.valueOf(status.trim().toUpperCase()); } catch (Exception ignored) {}
        if (priority != null && !priority.isBlank()) try { p = Priority.valueOf(priority.trim().toUpperCase()); } catch (Exception ignored) {}
        String term = (q != null && !q.isBlank()) ? q.trim() : null;

        List<Ticket> list = ticketRepo.searchAssigned(tech, s, p, term, trash);
        List<TicketSummary> out = new ArrayList<>();
        for (Ticket t : list) out.add(toSummary(t));
        return out;
    }

    // Crear
    @PostMapping("/tickets")
    public TicketDetail createTicket(@RequestHeader(value="Authorization", required=false) String authorization,
                                     @RequestBody CreateTicketRequest req) {
        User u = requireUser(authorization);
        if (req == null || req.title == null || req.title.isBlank()
                || req.description == null || req.description.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title y description son obligatorios");
        }
        Priority p = Priority.MEDIUM;
        if (req.priority != null) { try { p = Priority.valueOf(req.priority.trim().toUpperCase()); } catch (Exception ignored) {} }

        Ticket t = new Ticket();
        t.user = u;
        t.title = req.title.trim();
        t.description = req.description.trim();
        t.priority = p;
        t.location = (req.location == null || req.location.isBlank()) ? null : req.location.trim();

        if (req.assignee_id != null) {
            User tech = userRepo.findById(req.assignee_id).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "tecnico no encontrado"));
            if (tech.role != Role.TECH) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "el usuario no tiene rol TECH");
            t.assignee = tech;
            t.status = Status.IN_PROGRESS;
        } else {
            t.status = Status.NEW;
        }

        t.createdAt = LocalDateTime.now();
        t.updatedAt = t.createdAt;
        ticketRepo.save(t);
        return toDetail(t);
    }

    // Detalle (admin, dueño o técnico asignado)
    @GetMapping("/tickets/{id}")
    public TicketDetail getTicket(@RequestHeader(value = "Authorization", required = false) String authorization,
                                  @PathVariable Long id) {
        User u = requireUser(authorization);
        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));

        boolean isAdmin      = (u.role == Role.ADMIN);
        boolean isOwner      = (t.user != null && u.id.equals(t.user.id));
        boolean isAssignee   = (t.assignee != null && u.id.equals(t.assignee.id) && u.role == Role.TECH);

        if (!(isAdmin || isOwner || isAssignee)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "no tienes permiso para ver este ticket");
        }

        return toDetail(t);
    }

    // Comentar (dueño o admin)
    @PostMapping("/tickets/{id}/comments")
    public CommentDTO addComment(@RequestHeader(value="Authorization", required=false) String authorization,
                                 @PathVariable Long id,
                                 @RequestBody AddCommentRequest req) {
        User u = requireUser(authorization);
        if (req == null || req.message == null || req.message.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message es obligatorio");
        }
        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));

        boolean isOwner = (t.user != null && u.id.equals(t.user.id));
        if (!(u.role == Role.ADMIN || isOwner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "no tienes permiso para comentar");
        }

        TicketComment c = new TicketComment();
        c.ticket = t; c.user = u; c.message = req.message.trim();
        c.isSolution = false; c.isSystem = false;
        c.createdAt = LocalDateTime.now();
        commentRepo.save(c);

        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);

        return toCommentDTO(c);
    }

    // Actualizar datos básicos (owner/admin)
    @PutMapping("/tickets/{id}")
    public TicketDetail updateTicket(@RequestHeader(value="Authorization", required=false) String authorization,
                                     @PathVariable Long id,
                                     @RequestBody UpdateTicketRequest req) {
        User u = requireUser(authorization);
        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));

        boolean isOwner = (t.user != null && u.id.equals(t.user.id));
        if (!(u.role == Role.ADMIN || isOwner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "no tienes permiso para editar");
        }

        if (req != null) {
            if (req.title != null && !req.title.isBlank()) t.title = req.title.trim();
            if (req.description != null && !req.description.isBlank()) t.description = req.description.trim();
            if (req.priority != null) { try { t.priority = Priority.valueOf(req.priority.trim().toUpperCase()); } catch (Exception ignored) {} }
            if (req.location != null) t.location = req.location.isBlank() ? null : req.location.trim();
        }

        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);
        return toDetail(t);
    }

    // Resolver (técnico asignado o admin)
    @PostMapping("/tickets/{id}/resolve")
    public TicketDetail resolve(@RequestHeader(value="Authorization", required=false) String authorization,
                                @PathVariable Long id,
                                @RequestBody AddCommentRequest req) {
        User actor = requireUser(authorization);
        if (req == null || req.message == null || req.message.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message es obligatorio");
        }
        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));

        boolean isAssigneeTech = (t.assignee != null && actor.id.equals(t.assignee.id) && actor.role == Role.TECH);
        if (!(actor.role == Role.ADMIN || isAssigneeTech)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "solo el tecnico asignado o un admin puede resolver");
        }

        TicketComment c = new TicketComment();
        c.ticket = t; c.user = actor;
        c.message = req.message.trim();
        c.isSolution = true; c.isSystem = false;
        commentRepo.save(c);

        t.status = Status.RESOLVED;
        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);

        return toDetail(t);
    }

    // Verificar (admin)
    public static class VerifyRequest { public Boolean approve; public String message; }

    @PostMapping("/tickets/{id}/verify")
    public TicketDetail verify(@RequestHeader(value="Authorization", required=false) String authorization,
                               @PathVariable Long id,
                               @RequestBody VerifyRequest req) {
        User admin = requireUser(authorization);
        requireAdmin(admin);
        if (req == null || req.approve == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approve es obligatorio");

        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));

        TicketComment c = new TicketComment();
        c.ticket = t; c.user = admin;
        c.message = (req.message != null && !req.message.isBlank())
                ? req.message.trim()
                : (req.approve ? "aprobado por admin" : "no aprobado por admin");
        c.isSolution = false; c.isSystem = true;
        commentRepo.save(c);

        t.status = req.approve ? Status.CLOSED : Status.IN_PROGRESS;
        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);
        return toDetail(t);
    }

    // ===== Papelera =====

    @PutMapping("/tickets/{id}/trash")
    public TicketDetail moveToTrash(@RequestHeader(value="Authorization", required=false) String authorization,
                                    @PathVariable Long id) {
        User admin = requireUser(authorization);
        requireAdmin(admin);

        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));
        t.deleted = true;
        t.deletedAt = LocalDateTime.now();
        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);

        // comentario de sistema
        TicketComment c = new TicketComment();
        c.ticket = t; c.user = admin; c.message = "movido a papelera";
        c.isSystem = true; c.isSolution = false; c.createdAt = LocalDateTime.now();
        commentRepo.save(c);

        return toDetail(t);
    }

    @PutMapping("/tickets/{id}/restore")
    public TicketDetail restoreFromTrash(@RequestHeader(value="Authorization", required=false) String authorization,
                                         @PathVariable Long id) {
        User admin = requireUser(authorization);
        requireAdmin(admin);

        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));
        t.deleted = false;
        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);

        TicketComment c = new TicketComment();
        c.ticket = t; c.user = admin; c.message = "restaurado de papelera";
        c.isSystem = true; c.isSolution = false; c.createdAt = LocalDateTime.now();
        commentRepo.save(c);

        return toDetail(t);
    }

    // Asignar (admin)
    @PutMapping("/tickets/{id}/assign")
    public TicketDetail assign(@RequestHeader(value="Authorization", required=false) String authorization,
                               @PathVariable Long id, @RequestBody AssignRequest req) {
        User admin = requireUser(authorization);
        requireAdmin(admin);
        if (req == null || req.user_id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "user_id es obligatorio");

        Ticket t = ticketRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "ticket no encontrado"));
        User tech = userRepo.findById(req.user_id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "usuario no encontrado"));
        if (tech.role != Role.TECH) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "el usuario no tiene rol TECH");

        t.assignee = tech;
        if (t.status == Status.NEW) t.status = Status.IN_PROGRESS;
        t.updatedAt = LocalDateTime.now();
        ticketRepo.save(t);
        return toDetail(t);
    }
}

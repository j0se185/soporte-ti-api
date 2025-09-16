package com.soporteti.api.service;

import com.soporteti.api.model.Priority;
import com.soporteti.api.model.Role;
import com.soporteti.api.model.Status;
import com.soporteti.api.model.Ticket;
import com.soporteti.api.model.User;
import com.soporteti.api.repo.TicketRepository;
import com.soporteti.api.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final TicketRepository ticketRepo;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository userRepo, TicketRepository ticketRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.ticketRepo = ticketRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // 1) Asegura/actualiza el admin SIEMPRE
        ensureAdmin("admin", "admin123");

        // 2) Si la BD está vacía, crea datos demo (como ya lo tenías)
        if (userRepo.count() == 0) {
            // ya se creó admin arriba; lo recuperamos
            User admin = userRepo.findByUsername("admin").orElseThrow();

            User tech = new User();
            tech.username = "tecnico1";
            tech.passwordHash = encoder.encode("tec123");
            tech.fullName = "Tecnico Uno";
            tech.email = "tecnico1@soporte.ti";
            tech.role = Role.TECH;
            userRepo.save(tech);

            if (ticketRepo.count() == 0) {
                Ticket t = new Ticket();
                t.user = admin;
                t.title = "demo: impresora no imprime";
                t.description = "al enviar a imprimir sale error";
                t.priority = Priority.HIGH;
                t.assignee = tech;
                t.status = (t.assignee != null) ? Status.IN_PROGRESS : Status.NEW;
                ticketRepo.save(t);
            }
        }
    }

    private void ensureAdmin(String username, String plainPassword) {
        Optional<User> opt = userRepo.findByUsername(username);
        User u = opt.orElseGet(User::new);
        u.username = username;
        // si faltan datos, complétalos
        if (u.fullName == null || u.fullName.isBlank()) u.fullName = "Administrador";
        if (u.email == null || u.email.isBlank()) u.email = "admin@soporte.ti";
        u.role = Role.ADMIN;
        // resetea SIEMPRE la clave del admin al iniciar
        u.passwordHash = encoder.encode(plainPassword);
        userRepo.save(u);
    }
}

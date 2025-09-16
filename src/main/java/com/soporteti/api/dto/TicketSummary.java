package com.soporteti.api.dto;

public class TicketSummary {
    public Long id;
    public String title;

    // ya existían
    public String status;
    public String priority;
    public String updated_at;

    // NUEVOS para la tabla
    public String created_at;
    public String user_name;      // solicitante
    public String assignee_name;  // técnico
    public String location;       // lugar
}

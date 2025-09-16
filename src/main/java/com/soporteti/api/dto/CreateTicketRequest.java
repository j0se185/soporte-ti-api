package com.soporteti.api.dto;

public class CreateTicketRequest {
    public String title;        // obligatorio
    public String description;  // obligatorio
    public String priority;     // "LOW" | "MEDIUM" | "HIGH" (opcional)
    public Long assignee_id;    // id del técnico (opcional)
    public String location;     // lugar/ubicación (opcional)
}


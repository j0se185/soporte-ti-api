package com.soporteti.api.model;

// enum de estado del ticket segun flujo glpi
public enum Status {
    NEW,           // nuevo (sin tecnico asignado)
    IN_PROGRESS,   // en curso (con tecnico trabajando)
    RESOLVED,      // resuelto por el tecnico (pendiente de verificacion)
    CLOSED         // cerrado tras aprobar el admin
}

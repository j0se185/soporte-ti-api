package com.soporteti.api.dto;

public class UpdateUserRequest {
    public String username;   // opcional
    public String full_name;  // opcional
    public String email;      // opcional
    public String role;       // opcional: ADMIN | TECH | USER
}

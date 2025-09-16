package com.soporteti.api.dto;

public class ApiUser {
    public Long id;
    public String username;
    public String full_name; // mapeamos desde User.fullName
    public String email;
    public String role;      // ADMIN | TECH | USER
}

package com.soporteti.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateUserRequest {
    public String username;
    public String password;

    @JsonProperty("full_name")
    public String full_name;

    // opcionales
    public String email;
    public String role;   // "ADMIN" | "TECH" | "USER"
    public String phone;
    public Boolean active;
}

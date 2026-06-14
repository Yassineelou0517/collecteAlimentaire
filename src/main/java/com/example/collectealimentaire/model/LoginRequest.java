package com.example.collectealimentaire.model;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String motDePasse;
}

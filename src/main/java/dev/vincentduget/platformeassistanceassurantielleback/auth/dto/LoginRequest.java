package dev.vincentduget.platformeassistanceassurantielleback.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Corps de la requête POST /auth/login.
 */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {}

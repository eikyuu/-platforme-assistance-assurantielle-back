package dev.vincentduget.platformeassistanceassurantielleback.auth.controller;

import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.AuthResponse;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.LoginRequest;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.RegisterRequest;
import dev.vincentduget.platformeassistanceassurantielleback.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints publics d'authentification.
 * POST /auth/register — crée un compte et retourne un JWT
 * POST /auth/login    — vérifie les identifiants et retourne un JWT
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@RequestBody @Valid RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }
}

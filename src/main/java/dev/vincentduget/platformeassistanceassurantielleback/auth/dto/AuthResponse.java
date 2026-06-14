package dev.vincentduget.platformeassistanceassurantielleback.auth.dto;

/**
 * Réponse renvoyée après un login ou un register réussi.
 * Le token JWT doit être inclus dans chaque requête ultérieure
 * via le header : Authorization: Bearer {token}
 */
public record AuthResponse(String token) {}

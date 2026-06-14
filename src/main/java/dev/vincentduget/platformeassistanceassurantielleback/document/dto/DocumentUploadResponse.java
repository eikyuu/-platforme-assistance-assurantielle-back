package dev.vincentduget.platformeassistanceassurantielleback.document.dto;

import java.time.LocalDateTime;

/**
 * Réponse renvoyée après l'ingestion réussie d'un document.
 */
public record DocumentUploadResponse(Long id, String filename, LocalDateTime uploadedAt) {}

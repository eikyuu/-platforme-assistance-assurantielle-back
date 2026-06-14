package dev.vincentduget.platformeassistanceassurantielleback.rag.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corps de la requête POST /rag/ask.
 */
public record QuestionRequest(@NotBlank String question) {}

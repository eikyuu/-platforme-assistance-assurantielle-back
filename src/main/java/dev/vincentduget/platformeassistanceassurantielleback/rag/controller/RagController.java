package dev.vincentduget.platformeassistanceassurantielleback.rag.controller;

import dev.vincentduget.platformeassistanceassurantielleback.rag.dto.AnswerResponse;
import dev.vincentduget.platformeassistanceassurantielleback.rag.dto.QuestionRequest;
import dev.vincentduget.platformeassistanceassurantielleback.rag.service.RagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint de question-réponse RAG.
 * POST /rag/ask — pose une question, reçoit une réponse basée sur les documents ingérés
 */
@RestController
@RequestMapping("/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public AnswerResponse ask(@RequestBody @Valid QuestionRequest request) {
        return ragService.ask(request.question());
    }
}

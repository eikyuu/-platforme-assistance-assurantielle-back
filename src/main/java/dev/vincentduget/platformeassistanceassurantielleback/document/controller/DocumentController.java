package dev.vincentduget.platformeassistanceassurantielleback.document.controller;

import dev.vincentduget.platformeassistanceassurantielleback.document.dto.DocumentUploadResponse;
import dev.vincentduget.platformeassistanceassurantielleback.document.service.DocumentService;
import dev.vincentduget.platformeassistanceassurantielleback.user.entity.User;
import org.apache.tika.exception.TikaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Endpoints de gestion des documents.
 * POST /documents       — téléverse et ingère un fichier dans pgvector
 * GET  /documents       — liste les documents de l'utilisateur connecté
 */
@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentUploadResponse upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User owner) throws TikaException, IOException {
        return documentService.ingest(file, owner);
    }

    @GetMapping
    public List<DocumentUploadResponse> list(@AuthenticationPrincipal User owner) {
        return documentService.listForOwner(owner);
    }
}

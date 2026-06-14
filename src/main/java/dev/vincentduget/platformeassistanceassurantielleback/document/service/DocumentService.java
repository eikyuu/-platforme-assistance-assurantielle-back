package dev.vincentduget.platformeassistanceassurantielleback.document.service;

import dev.vincentduget.platformeassistanceassurantielleback.document.dto.DocumentUploadResponse;
import dev.vincentduget.platformeassistanceassurantielleback.document.entity.Document;
import dev.vincentduget.platformeassistanceassurantielleback.document.repository.DocumentRepository;
import dev.vincentduget.platformeassistanceassurantielleback.user.entity.User;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Orchestre l'ingestion d'un document dans le pipeline RAG :
 * 1. Apache Tika extrait le texte brut du fichier (PDF, Word, etc.)
 * 2. Spring AI crée un Document avec les métadonnées
 * 3. VectorStore l'embède via Ollama et le stocke dans pgvector
 * Les métadonnées (filename, owner) sont aussi persistées en base relationnelle.
 */
@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final VectorStore vectorStore;
    private final Tika tika;

    public DocumentService(DocumentRepository documentRepository, VectorStore vectorStore) {
        this.documentRepository = documentRepository;
        this.vectorStore = vectorStore;
        this.tika = new Tika();
    }

    @Transactional
    public DocumentUploadResponse ingest(MultipartFile file, User owner) throws TikaException, IOException {
        String text;
        try (var is = file.getInputStream()) {
            text = tika.parseToString(is);
        }

        Document doc = new Document();
        doc.setFilename(file.getOriginalFilename());
        doc.setContentType(file.getContentType());
        doc.setUploadedAt(LocalDateTime.now());
        doc.setOwner(owner);
        documentRepository.save(doc);

        // Nom qualifié complet pour éviter le conflit avec l'entité Document du même package
        org.springframework.ai.document.Document aiDoc = new org.springframework.ai.document.Document(
                text,
                Map.of(
                        "filename", String.valueOf(file.getOriginalFilename()),
                        "documentId", doc.getId().toString()
                )
        );
        vectorStore.add(List.of(aiDoc));

        log.info("Document ingéré : {} (id={})", doc.getFilename(), doc.getId());
        return new DocumentUploadResponse(doc.getId(), doc.getFilename(), doc.getUploadedAt());
    }

    public List<DocumentUploadResponse> listForOwner(User owner) {
        return documentRepository.findByOwner(owner).stream()
                .map(d -> new DocumentUploadResponse(d.getId(), d.getFilename(), d.getUploadedAt()))
                .toList();
    }
}

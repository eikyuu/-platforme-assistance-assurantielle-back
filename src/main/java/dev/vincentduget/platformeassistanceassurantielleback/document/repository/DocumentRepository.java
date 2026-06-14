package dev.vincentduget.platformeassistanceassurantielleback.document.repository;

import dev.vincentduget.platformeassistanceassurantielleback.document.entity.Document;
import dev.vincentduget.platformeassistanceassurantielleback.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Accès persistence pour les métadonnées de documents.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByOwner(User owner);
}

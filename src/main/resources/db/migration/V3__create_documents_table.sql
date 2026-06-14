-- V3 : Table des métadonnées de documents
-- Le contenu textuel et les embeddings sont dans pgvector (vector_store).
-- Cette table stocke uniquement les métadonnées (nom, type, date, propriétaire).

CREATE TABLE documents (
    id           BIGSERIAL    PRIMARY KEY,
    filename     VARCHAR(255) NOT NULL,
    content_type VARCHAR(127),
    uploaded_at  TIMESTAMP    NOT NULL,
    owner_id     BIGINT       NOT NULL REFERENCES users(id)
);

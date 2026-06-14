-- V2 : Activation de l'extension pgvector
-- Doit être exécutée AVANT que Spring AI tente de créer la table vector_store,
-- car CREATE TABLE ... USING vector requiert que l'extension soit déjà chargée.
-- La table vector_store elle-même est créée par Spring AI au démarrage
-- (spring.ai.vectorstore.pgvector.initialize-schema=true).

CREATE EXTENSION IF NOT EXISTS vector;

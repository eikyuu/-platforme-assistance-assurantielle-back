package dev.vincentduget.platformeassistanceassurantielleback.exception;

/**
 * Levée quand une ressource métier est introuvable (→ HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

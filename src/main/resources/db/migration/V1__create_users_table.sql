-- V1 : Table des utilisateurs
-- Le mot de passe est stocké haché (BCrypt) — jamais en clair.
-- Le rôle est stocké en VARCHAR pour rester lisible sans type PG custom.

CREATE TABLE users (
    id       BIGSERIAL    PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(50)  NOT NULL DEFAULT 'USER'
);

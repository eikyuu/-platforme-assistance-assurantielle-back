# Architecture du projet

Bienvenue sur la plateforme d'assistance assurantielle. Ce document explique comment le code est organisé, comment les grandes briques fonctionnent ensemble, et où chercher quand on veut ajouter ou modifier quelque chose.

---

## Stack technique

| Couche | Technologie |
|---|---|
| Langage | Java 26 |
| Framework | Spring Boot 4.1.0 |
| Sécurité | Spring Security + JWT (JJWT 0.12.6) |
| Persistance | PostgreSQL + JPA (Hibernate) |
| Migrations | Flyway |
| IA générative | Ollama (modèle local, ex. llama3.2) |
| Embeddings | Ollama (modèle nomic-embed-text) |
| Stockage vectoriel | pgvector via Spring AI 2.0.0-RC2 |
| Parsing de fichiers | Apache Tika 3.2.3 |

---

## Organisation des packages

Le code est structuré **par domaine métier** (feature-based), pas par couche technique. Chaque domaine regroupe son controller, son service, son repository, ses entités et ses DTOs.

```
src/main/java/dev/vincentduget/platformeassistanceassurantielleback/
│
├── config/                  ← Configuration globale Spring
│   ├── SecurityConfig       ← Règles HTTP Security (qui peut accéder à quoi)
│   ├── ApplicationConfig    ← Beans partagés (PasswordEncoder, AuthenticationManager)
│   └── AiConfig             ← Bean ChatClient Spring AI
│
├── auth/                    ← Authentification
│   ├── controller/          ← Endpoints publics : /auth/register, /auth/login
│   ├── service/             ← AuthService (logique métier), JwtService (tokens)
│   ├── filter/              ← JwtAuthFilter : intercepte chaque requête HTTP
│   └── dto/                 ← LoginRequest, RegisterRequest, AuthResponse
│
├── user/                    ← Gestion des utilisateurs
│   ├── entity/              ← User (entité JPA), Role (enum USER/ADMIN)
│   ├── repository/          ← Accès base de données
│   └── service/             ← UserService : pont avec Spring Security
│
├── document/                ← Upload et ingestion de documents
│   ├── controller/          ← POST /documents (upload), GET /documents (liste)
│   ├── service/             ← Tika parse le fichier → pgvector stocke les embeddings
│   ├── entity/              ← Document (métadonnées : nom, date, propriétaire)
│   ├── repository/          ← Accès base de données
│   └── dto/                 ← DocumentUploadResponse
│
├── rag/                     ← Question/Réponse basée sur les documents
│   ├── controller/          ← POST /rag/ask
│   ├── service/             ← Pipeline RAG : recherche vectorielle + génération Ollama
│   └── dto/                 ← QuestionRequest, AnswerResponse
│
└── exception/               ← Gestion centralisée des erreurs HTTP
    ├── GlobalExceptionHandler   ← @RestControllerAdvice, format ProblemDetail (RFC 7807)
    └── ResourceNotFoundException ← Exception métier → HTTP 404
```

---

## Les deux flux principaux

### 1. Ingestion d'un document

Quand un utilisateur envoie un fichier via `POST /documents` :

```
DocumentController
    └── DocumentService.ingest()
            ├── Apache Tika → extrait le texte brut (PDF, Word, etc.)
            ├── Sauvegarde les métadonnées dans la table `documents` (PostgreSQL)
            └── VectorStore.add() → Ollama embède le texte → stocké dans pgvector
```

Le contenu texte n'est **pas** dans la base relationnelle — il vit uniquement dans pgvector avec ses embeddings.

### 2. Question / Réponse (RAG)

Quand un utilisateur pose une question via `POST /rag/ask` :

```
RagController
    └── RagService.ask()
            └── ChatClient (Spring AI)
                    ├── QuestionAnswerAdvisor → cherche les chunks pertinents dans pgvector
                    ├── Injecte ces chunks comme contexte dans le prompt
                    └── Ollama génère la réponse → renvoyée en JSON
```

Le modèle ne "sait" pas les réponses d'avance — il répond en s'appuyant sur les documents ingérés.

---

## Sécurité et authentification

Toutes les requêtes (sauf `/auth/**` et `/actuator/health`) nécessitent un token JWT.

### Flux d'authentification

```
POST /auth/register  →  AuthService.register()
    ├── Vérifie que l'email n'existe pas déjà
    ├── Hash le mot de passe (BCrypt)
    ├── Crée l'utilisateur en base (rôle USER par défaut)
    └── Génère et retourne un JWT

POST /auth/login  →  AuthService.login()
    ├── Spring Security vérifie email + mot de passe
    └── Génère et retourne un JWT
```

### Utilisation du token

```
Authorization: Bearer <token>
```

À chaque requête, `JwtAuthFilter` :
1. Lit le header `Authorization`
2. Valide le token (signature + expiration) via `JwtService`
3. Charge l'utilisateur depuis la base (`UserService`)
4. Alimente le `SecurityContext` → Spring Security sait qui fait la requête

L'entité `User` implémente `UserDetails` directement : Spring Security peut l'utiliser sans couche d'adaptation supplémentaire. L'email joue le rôle de `username`.

---

## Base de données

### Migrations Flyway

Les migrations vivent dans `src/main/resources/db/migration/`. Elles s'exécutent **dans l'ordre** au démarrage.

| Fichier | Contenu |
|---|---|
| `V1__create_users_table.sql` | Table `users` (email, password haché, rôle) |
| `V2__enable_pgvector.sql` | `CREATE EXTENSION vector` — doit précéder Spring AI |
| `V3__create_documents_table.sql` | Table `documents` (métadonnées, référence vers users) |

> Hibernate est en mode `validate` : il vérifie que le schéma correspond aux entités mais ne le modifie jamais. Toute évolution de schéma passe par une nouvelle migration Flyway.

### Schéma simplifié

```
users
├── id (PK)
├── email (unique)
├── password (BCrypt)
└── role (USER | ADMIN)

documents
├── id (PK)
├── filename
├── content_type
├── uploaded_at
└── owner_id → users.id

[pgvector] vector_store    ← géré par Spring AI
├── id
├── content   (chunk de texte)
├── metadata  (JSON : filename, documentId)
└── embedding (vecteur 768 dimensions)
```

---

## Erreurs API

Toutes les erreurs suivent le format [RFC 7807 Problem Details](https://www.rfc-editor.org/rfc/rfc7807) géré par `GlobalExceptionHandler` :

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "email : doit être une adresse email valide"
}
```

| Situation | Code HTTP |
|---|---|
| Ressource introuvable (`ResourceNotFoundException`) | 404 |
| Données invalides (`@Valid` échoue) | 400 |
| Argument illégal (`IllegalArgumentException`) | 400 |
| Erreur inattendue | 500 |

---

## Conventions de code

- **Pas de Lombok** — constructeurs et getters/setters écrits explicitement
- **Injection par constructeur** — pas d'injection par champ (`@Autowired` sur champ)
- **Records pour les DTOs** — immutables, concis, validation Jakarta intégrée
- **Entités JPA jamais exposées** en réponse API — toujours passer par un DTO
- **Couche controller mince** — toute logique métier va dans le service
- **Pas de secret hardcodé** — tout passe par `application.properties` ou variables d'environnement

---

## Lancer le projet

### Prérequis

- Java 26
- Maven (ou utiliser `./mvnw`)
- PostgreSQL avec l'extension `pgvector` installée
- Ollama avec les modèles `llama3.2` et `nomic-embed-text`

### Démarrage

```bash
# Copier et adapter la configuration
cp application.properties application-local.properties  # ajuster les valeurs

# Compiler
./mvnw package -DskipTests

# Lancer
./mvnw spring-boot:run
```

### Tests

```bash
# Tous les tests (nécessite Docker pour Testcontainers)
./mvnw test

# Un seul test
./mvnw test -Dtest=AuthControllerTest
```

Les tests `@WebMvcTest` n'ont pas besoin de base de données. Les tests d'intégration utilisent Testcontainers (PostgreSQL dans Docker).

---

## Ajouter une nouvelle fonctionnalité

Exemple : ajouter un domaine `contrat/`.

1. Créer `contrat/entity/Contrat.java` — entité JPA
2. Créer `contrat/repository/ContratRepository.java` — `JpaRepository<Contrat, Long>`
3. Créer `contrat/dto/ContratResponse.java` — record, jamais exposer l'entité directement
4. Créer `contrat/service/ContratService.java` — logique métier, `@Transactional` si besoin
5. Créer `contrat/controller/ContratController.java` — endpoints `@RestController`
6. Ajouter une migration Flyway `V4__create_contrats_table.sql`
7. Écrire un test `contrat/ContratControllerTest.java` avec `@WebMvcTest`

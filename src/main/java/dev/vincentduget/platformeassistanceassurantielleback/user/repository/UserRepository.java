package dev.vincentduget.platformeassistanceassurantielleback.user.repository;

import dev.vincentduget.platformeassistanceassurantielleback.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Accès persistence pour les utilisateurs.
 * findByEmail est utilisé par UserDetailsService lors de l'authentification JWT.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}

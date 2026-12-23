package ma.ecole.dechets.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des utilisateurs. */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // SELECT * FROM utilisateur WHERE username = ?
    Optional<Utilisateur> findByUsername(String username);

    boolean existsByUsername(String username);
}

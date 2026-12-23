package ma.ecole.dechets.collectes;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès à la table des collectes.
 */
public interface CollecteRepository extends JpaRepository<Collecte, Long> {

    // Spring écrit la requête tout seul grâce au nom de la méthode :
    // SELECT * FROM collecte WHERE poubelle_id = ?
    List<Collecte> findByPoubelleId(Long poubelleId);
}

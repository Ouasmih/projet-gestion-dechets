package ma.ecole.dechets.ressources;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès à la table des poubelles.
 * En héritant de JpaRepository, on obtient sans rien écrire :
 * findAll(), findById(), save(), deleteById(), existsById()...
 */
public interface PoubelleRepository extends JpaRepository<Poubelle, Long> {
}

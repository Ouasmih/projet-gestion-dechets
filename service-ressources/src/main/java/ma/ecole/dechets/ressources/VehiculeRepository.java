package ma.ecole.dechets.ressources;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès à la table des véhicules (mêmes méthodes que PoubelleRepository).
 */
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
}

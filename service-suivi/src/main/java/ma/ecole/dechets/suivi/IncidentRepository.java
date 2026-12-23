package ma.ecole.dechets.suivi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des incidents. */
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    // SELECT * FROM incident WHERE statut = ?
    List<Incident> findByStatut(StatutIncident statut);

    // SELECT COUNT(*) FROM incident WHERE circuit_id = ? AND statut = ?
    long countByCircuitIdAndStatut(Long circuitId, StatutIncident statut);
}

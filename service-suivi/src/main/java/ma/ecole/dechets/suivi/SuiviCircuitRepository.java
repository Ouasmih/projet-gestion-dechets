package ma.ecole.dechets.suivi;

import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des états de circuits. */
public interface SuiviCircuitRepository extends JpaRepository<SuiviCircuit, Long> {
}

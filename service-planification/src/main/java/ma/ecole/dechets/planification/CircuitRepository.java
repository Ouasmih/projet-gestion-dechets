package ma.ecole.dechets.planification;

import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des circuits. */
public interface CircuitRepository extends JpaRepository<Circuit, Long> {
}

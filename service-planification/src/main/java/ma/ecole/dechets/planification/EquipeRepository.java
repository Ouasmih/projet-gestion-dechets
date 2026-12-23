package ma.ecole.dechets.planification;

import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des équipes. */
public interface EquipeRepository extends JpaRepository<Equipe, Long> {
}

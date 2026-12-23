package ma.ecole.dechets.suivi;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/**
 * L'état d'un circuit. Le circuit lui-même appartient au service Planification :
 * ici on garde seulement son id et son état.
 */
@Entity
public class SuiviCircuit {

    @Id
    private Long circuitId;   // pas de @GeneratedValue : on reprend l'id du circuit

    @Enumerated(EnumType.STRING)   // enregistre "EN_COURS" (texte) plutôt qu'un numéro
    private Etat etat;

    public SuiviCircuit() {
        // constructeur vide obligatoire pour Hibernate
    }

    public SuiviCircuit(Long circuitId, Etat etat) {
        this.circuitId = circuitId;
        this.etat = etat;
    }

    public Long getCircuitId() { return circuitId; }
    public void setCircuitId(Long circuitId) { this.circuitId = circuitId; }

    public Etat getEtat() { return etat; }
    public void setEtat(Etat etat) { this.etat = etat; }
}

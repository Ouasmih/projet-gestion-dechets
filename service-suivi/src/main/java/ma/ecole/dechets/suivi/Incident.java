package ma.ecole.dechets.suivi;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un incident sur un circuit (camion en panne, poubelle cassée, rue bloquée...).
 */
@Entity
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long circuitId;           // circuit concerné
    private String description;       // ex : "Poubelle renversée rue des Fleurs"

    @Enumerated(EnumType.STRING)
    private StatutIncident statut;    // OUVERT ou RESOLU

    private LocalDateTime dateDeclaration;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCircuitId() { return circuitId; }
    public void setCircuitId(Long circuitId) { this.circuitId = circuitId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public StatutIncident getStatut() { return statut; }
    public void setStatut(StatutIncident statut) { this.statut = statut; }

    public LocalDateTime getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDateTime dateDeclaration) { this.dateDeclaration = dateDeclaration; }
}

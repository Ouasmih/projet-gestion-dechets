package ma.ecole.dechets.collectes;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Une collecte : une poubelle vidée à une date, avec la quantité ramassée.
 */
@Entity
public class Collecte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long poubelleId;     // id d'une poubelle du service Ressources
    private LocalDate date;      // en JSON : "2026-12-17"
    private double quantiteKg;   // ex : 35.5

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPoubelleId() { return poubelleId; }
    public void setPoubelleId(Long poubelleId) { this.poubelleId = poubelleId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public double getQuantiteKg() { return quantiteKg; }
    public void setQuantiteKg(double quantiteKg) { this.quantiteKg = quantiteKg; }
}

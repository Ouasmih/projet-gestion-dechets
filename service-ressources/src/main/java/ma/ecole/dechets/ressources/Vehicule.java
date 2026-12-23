package ma.ecole.dechets.ressources;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un camion de collecte.
 */
@Entity
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String immatriculation;  // ex : "12345-A-1"
    private String modele;           // ex : "Renault D Wide"
    private int capaciteKg;          // charge maximale, ex : 8000

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getCapaciteKg() { return capaciteKg; }
    public void setCapaciteKg(int capaciteKg) { this.capaciteKg = capaciteKg; }
}

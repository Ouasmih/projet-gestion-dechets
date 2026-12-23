package ma.ecole.dechets.ressources;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Une poubelle (un bac) installée dans la rue.
 * @Entity : Hibernate crée automatiquement une table "poubelle" pour cette classe.
 */
@Entity
public class Poubelle {

    @Id                                                   // clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // numéro donné par la base (1, 2, 3...)
    private Long id;

    private String adresse;      // ex : "12 rue des Fleurs"
    private String type;         // ex : "ORDURES", "VERRE", "PLASTIQUE"
    private int capaciteLitres;  // ex : 240

    // Getters et setters (utilisés par Hibernate et pour convertir en JSON)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapaciteLitres() { return capaciteLitres; }
    public void setCapaciteLitres(int capaciteLitres) { this.capaciteLitres = capaciteLitres; }
}

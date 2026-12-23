package ma.ecole.dechets.planification;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un circuit de collecte : une liste de poubelles à vider avec un véhicule.
 *
 * Les poubelles et le véhicule appartiennent au service Ressources :
 * ici on garde seulement leurs numéros (id). Chaque microservice a sa propre base.
 */
@Entity
public class Circuit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;          // ex : "Centre-ville lundi"
    private Long vehiculeId;     // id d'un véhicule du service Ressources

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Long> poubelleIds = new ArrayList<>();  // ids des poubelles du service Ressources

    private Long equipeId;       // équipe affectée (null tant qu'aucune équipe n'est affectée)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }

    public List<Long> getPoubelleIds() { return poubelleIds; }
    public void setPoubelleIds(List<Long> poubelleIds) { this.poubelleIds = poubelleIds; }

    public Long getEquipeId() { return equipeId; }
    public void setEquipeId(Long equipeId) { this.equipeId = equipeId; }
}

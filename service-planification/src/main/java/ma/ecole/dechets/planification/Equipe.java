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
 * Une équipe d'agents de collecte (un chauffeur et des ripeurs).
 */
@Entity
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;   // ex : "Équipe A"

    // Liste des noms des membres. @ElementCollection range cette liste
    // dans une petite table à part (equipe_membres).
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> membres = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public List<String> getMembres() { return membres; }
    public void setMembres(List<String> membres) { this.membres = membres; }
}

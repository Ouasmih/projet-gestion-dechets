package ma.ecole.dechets.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un utilisateur de l'application (un agent ou un responsable).
 */
@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)        // deux utilisateurs ne peuvent pas avoir le même nom
    private String username;

    // On n'enregistre JAMAIS le mot de passe en clair : seulement son empreinte BCrypt
    private String motDePasseChiffre;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getMotDePasseChiffre() { return motDePasseChiffre; }
    public void setMotDePasseChiffre(String motDePasseChiffre) { this.motDePasseChiffre = motDePasseChiffre; }
}

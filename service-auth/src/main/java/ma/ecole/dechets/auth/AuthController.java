package ma.ecole.dechets.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST d'authentification (ces deux adresses sont ouvertes à tous).
 *
 *   POST /auth/inscription   créer un compte
 *   POST /auth/connexion     se connecter et recevoir un jeton JWT
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    /** Le corps JSON envoyé, ex : {"username": "jad", "motDePasse": "1234"} */
    public record Identifiants(String username, String motDePasse) {}

    /** Ce qu'on renvoie après l'inscription (sans le mot de passe !) */
    public record UtilisateurVue(Long id, String username) {}

    /** Ce qu'on renvoie après la connexion */
    public record Jeton(String token, String type, long expireDansMinutes) {}

    // BCrypt transforme un mot de passe en une empreinte impossible à inverser
    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    private final UtilisateurRepository repository;
    private final JwtService jwtService;

    public AuthController(UtilisateurRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurVue inscrire(@RequestBody Identifiants identifiants) {
        verifier(identifiants);
        if (repository.existsByUsername(identifiants.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur est déjà pris");
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(identifiants.username());
        utilisateur.setMotDePasseChiffre(encodeur.encode(identifiants.motDePasse()));
        utilisateur = repository.save(utilisateur);
        return new UtilisateurVue(utilisateur.getId(), utilisateur.getUsername());
    }

    @PostMapping("/connexion")
    public Jeton connecter(@RequestBody Identifiants identifiants) {
        verifier(identifiants);
        // On cherche l'utilisateur puis on compare le mot de passe avec l'empreinte enregistrée
        Utilisateur utilisateur = repository.findByUsername(identifiants.username()).orElse(null);
        if (utilisateur == null || !encodeur.matches(identifiants.motDePasse(), utilisateur.getMotDePasseChiffre())) {
            // Même message dans les deux cas : on ne dit pas si c'est le nom ou le mot de passe qui est faux
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nom d'utilisateur ou mot de passe incorrect");
        }
        return new Jeton(jwtService.creerJeton(utilisateur.getUsername()), "Bearer", jwtService.getDureeMinutes());
    }

    private void verifier(Identifiants identifiants) {
        if (identifiants.username() == null || identifiants.username().isBlank()
                || identifiants.motDePasse() == null || identifiants.motDePasse().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom d'utilisateur et le mot de passe sont obligatoires");
        }
    }
}

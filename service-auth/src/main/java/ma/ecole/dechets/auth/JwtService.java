package ma.ecole.dechets.auth;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Fabrique les jetons JWT.
 *
 * Un JWT est un texte en 3 parties séparées par des points : en-tête.contenu.signature
 * Le contenu dit qui est l'utilisateur et jusqu'à quand le jeton est valable.
 * La signature est calculée avec la clé secrète : sans la clé, impossible de
 * fabriquer un faux jeton. Les autres services ont la même clé pour vérifier.
 */
@Component
public class JwtService {

    private final SecretKey cle;
    private final long dureeMinutes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.duree-minutes}") long dureeMinutes) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeMinutes = dureeMinutes;
    }

    public String creerJeton(String username) {
        Date maintenant = new Date();
        Date expiration = new Date(maintenant.getTime() + dureeMinutes * 60 * 1000);
        return Jwts.builder()
                .subject(username)          // à qui appartient le jeton
                .issuedAt(maintenant)       // date de création
                .expiration(expiration)     // date de fin de validité
                .signWith(cle)              // signature avec la clé secrète
                .compact();
    }

    public long getDureeMinutes() {
        return dureeMinutes;
    }
}

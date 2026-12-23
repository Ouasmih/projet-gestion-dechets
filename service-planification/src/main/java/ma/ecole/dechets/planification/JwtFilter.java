package ma.ecole.dechets.planification;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtre exécuté AVANT chaque requête : il laisse passer seulement
 * les requêtes qui ont un jeton JWT valide dans l'en-tête
 *     Authorization: Bearer <jeton>
 * Le jeton est donné par le service Auth (port 8085). On le vérifie avec la
 * même clé secrète (jwt.secret dans application.properties).
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final SecretKey cle;

    public JwtFilter(@Value("${jwt.secret}") String secret) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain suite)
            throws ServletException, IOException {

        // La console H2 reste ouverte (outil de développement)
        if (requete.getRequestURI().startsWith("/h2-console")) {
            suite.doFilter(requete, reponse);
            return;
        }

        // 1. Lire l'en-tête Authorization
        String entete = requete.getHeader("Authorization");
        if (entete == null || !entete.startsWith("Bearer ")) {
            refuser(reponse, "Jeton manquant : ajoutez l'en-tête Authorization: Bearer <jeton>");
            return;
        }
        String jeton = entete.substring("Bearer ".length());

        // 2. Vérifier la signature et la date d'expiration
        try {
            String username = Jwts.parser().verifyWith(cle).build()
                    .parseSignedClaims(jeton)
                    .getPayload()
                    .getSubject();
            requete.setAttribute("username", username);  // utilisable plus tard si besoin
        } catch (JwtException | IllegalArgumentException e) {
            refuser(reponse, "Jeton invalide ou expiré : reconnectez-vous");
            return;
        }

        // 3. Tout va bien : la requête continue vers le contrôleur
        suite.doFilter(requete, reponse);
    }

    // Répond 401 (non authentifié) avec un petit message JSON
    private void refuser(HttpServletResponse reponse, String message) throws IOException {
        reponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        reponse.setContentType("application/json;charset=UTF-8");
        reponse.getWriter().write("{\"status\":401,\"message\":\"" + message + "\"}");
    }
}

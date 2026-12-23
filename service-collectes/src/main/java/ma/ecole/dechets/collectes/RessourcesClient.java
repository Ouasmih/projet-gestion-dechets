package ma.ecole.dechets.collectes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Petit client HTTP qui demande au service Ressources si une poubelle existe.
 */
@Component
public class RessourcesClient {

    private final RestClient restClient;

    public RessourcesClient(@Value("${ressources.url}") String url) {
        this.restClient = RestClient.create(url);
    }

    // GET /poubelles/{id} : réponse 200 => existe, réponse 404 => n'existe pas
    public boolean poubelleExiste(Long id) {
        try {
            restClient.get().uri("/poubelles/{id}", id)
                    .header("Authorization", jetonDeLaRequete())  // on transmet le jeton
                    .retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service Ressources ne répond pas (est-il lancé sur le port 8081 ?)");
        }
    }

    /**
     * Les autres services demandent aussi un jeton : on transmet celui
     * que l'utilisateur a envoyé dans sa requête (en-tête Authorization).
     */
    private String jetonDeLaRequete() {
        HttpServletRequest requete =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        return requete.getHeader("Authorization");
    }
}

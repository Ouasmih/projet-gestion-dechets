package ma.ecole.dechets.suivi;

import java.util.List;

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
 * Petit client HTTP qui lit les circuits dans le service Planification.
 */
@Component
public class PlanificationClient {

    /**
     * Ce qu'on garde d'un circuit renvoyé par Planification.
     * Un "record" est une petite classe qui ne fait que porter des données.
     * Les autres champs du JSON (poubelleIds...) sont simplement ignorés.
     */
    public record CircuitInfo(Long id, String nom, Long vehiculeId, Long equipeId) {}

    private final RestClient restClient;

    public PlanificationClient(@Value("${planification.url}") String url) {
        this.restClient = RestClient.create(url);
    }

    // GET /circuits sur le service Planification
    public List<CircuitInfo> listerCircuits() {
        try {
            CircuitInfo[] circuits = restClient.get().uri("/circuits")
                    .header("Authorization", jetonDeLaRequete())  // on transmet le jeton
                    .retrieve().body(CircuitInfo[].class);
            return List.of(circuits);
        } catch (ResourceAccessException e) {
            throw serviceIndisponible();
        }
    }

    // GET /circuits/{id} : réponse 200 => existe, réponse 404 => n'existe pas
    public boolean circuitExiste(Long id) {
        try {
            restClient.get().uri("/circuits/{id}", id)
                    .header("Authorization", jetonDeLaRequete())  // on transmet le jeton
                    .retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (ResourceAccessException e) {
            throw serviceIndisponible();
        }
    }

    private ResponseStatusException serviceIndisponible() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Le service Planification ne répond pas (est-il lancé sur le port 8082 ?)");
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

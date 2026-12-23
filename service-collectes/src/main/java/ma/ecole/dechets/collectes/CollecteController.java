package ma.ecole.dechets.collectes;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des collectes.
 *
 *   POST /collectes                  enregistrer une collecte
 *   GET  /collectes                  lister toutes les collectes
 *   GET  /collectes?poubelleId=1     lister les collectes d'une poubelle
 */
@RestController
@RequestMapping("/collectes")
public class CollecteController {

    private final CollecteRepository repository;
    private final RessourcesClient ressourcesClient;

    public CollecteController(CollecteRepository repository, RessourcesClient ressourcesClient) {
        this.repository = repository;
        this.ressourcesClient = ressourcesClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Collecte enregistrer(@RequestBody Collecte collecte) {
        if (collecte.getPoubelleId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La poubelle est obligatoire");
        }
        if (collecte.getQuantiteKg() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être positive");
        }
        if (!ressourcesClient.poubelleExiste(collecte.getPoubelleId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La poubelle " + collecte.getPoubelleId() + " n'existe pas");
        }
        // Si aucune date n'est donnée, on prend la date du jour
        if (collecte.getDate() == null) {
            collecte.setDate(LocalDate.now());
        }
        collecte.setId(null);
        return repository.save(collecte);
    }

    // required = false : le paramètre poubelleId est facultatif
    @GetMapping
    public List<Collecte> lister(@RequestParam(required = false) Long poubelleId) {
        if (poubelleId == null) {
            return repository.findAll();
        }
        return repository.findByPoubelleId(poubelleId);
    }
}

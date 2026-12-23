package ma.ecole.dechets.ressources;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des poubelles.
 *
 *   GET    /poubelles        lister toutes les poubelles
 *   GET    /poubelles/{id}   voir une poubelle
 *   POST   /poubelles        ajouter une poubelle
 *   PUT    /poubelles/{id}   modifier une poubelle
 *   DELETE /poubelles/{id}   supprimer une poubelle
 */
@RestController
@RequestMapping("/poubelles")
public class PoubelleController {

    private final PoubelleRepository repository;

    // Spring nous donne automatiquement le repository (injection de dépendances)
    public PoubelleController(PoubelleRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Poubelle> lister() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Poubelle trouver(@PathVariable Long id) {
        // Si la poubelle n'existe pas, on renvoie une erreur 404
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poubelle " + id + " introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)   // code 201 = ressource créée
    public Poubelle ajouter(@RequestBody Poubelle poubelle) {
        verifier(poubelle);
        poubelle.setId(null);             // l'id est toujours choisi par la base
        return repository.save(poubelle);
    }

    @PutMapping("/{id}")
    public Poubelle modifier(@PathVariable Long id, @RequestBody Poubelle nouvelle) {
        verifier(nouvelle);
        Poubelle poubelle = trouver(id);  // 404 si elle n'existe pas
        poubelle.setAdresse(nouvelle.getAdresse());
        poubelle.setType(nouvelle.getType());
        poubelle.setCapaciteLitres(nouvelle.getCapaciteLitres());
        return repository.save(poubelle);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // code 204 = supprimé, pas de contenu à renvoyer
    public void supprimer(@PathVariable Long id) {
        trouver(id);                       // 404 si elle n'existe pas
        repository.deleteById(id);
    }

    // Petite vérification des données envoyées (erreur 400 si elles sont incorrectes)
    private void verifier(Poubelle poubelle) {
        if (poubelle.getAdresse() == null || poubelle.getAdresse().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'adresse est obligatoire");
        }
        if (poubelle.getCapaciteLitres() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La capacité doit être positive");
        }
    }
}

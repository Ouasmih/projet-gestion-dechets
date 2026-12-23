package ma.ecole.dechets.ressources;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des véhicules (même principe que PoubelleController).
 *
 *   GET    /vehicules        lister tous les véhicules
 *   GET    /vehicules/{id}   voir un véhicule
 *   POST   /vehicules        ajouter un véhicule
 *   PUT    /vehicules/{id}   modifier un véhicule
 *   DELETE /vehicules/{id}   supprimer un véhicule
 */
@RestController
@RequestMapping("/vehicules")
public class VehiculeController {

    private final VehiculeRepository repository;

    public VehiculeController(VehiculeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Vehicule> lister() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Vehicule trouver(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Véhicule " + id + " introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule ajouter(@RequestBody Vehicule vehicule) {
        verifier(vehicule);
        vehicule.setId(null);
        return repository.save(vehicule);
    }

    @PutMapping("/{id}")
    public Vehicule modifier(@PathVariable Long id, @RequestBody Vehicule nouveau) {
        verifier(nouveau);
        Vehicule vehicule = trouver(id);
        vehicule.setImmatriculation(nouveau.getImmatriculation());
        vehicule.setModele(nouveau.getModele());
        vehicule.setCapaciteKg(nouveau.getCapaciteKg());
        return repository.save(vehicule);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    private void verifier(Vehicule vehicule) {
        if (vehicule.getImmatriculation() == null || vehicule.getImmatriculation().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'immatriculation est obligatoire");
        }
        if (vehicule.getCapaciteKg() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La capacité doit être positive");
        }
    }
}

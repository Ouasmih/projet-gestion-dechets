package ma.ecole.dechets.planification;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des équipes.
 *
 *   GET  /equipes   lister les équipes
 *   POST /equipes   créer une équipe
 */
@RestController
@RequestMapping("/equipes")
public class EquipeController {

    private final EquipeRepository repository;

    public EquipeController(EquipeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Equipe> lister() {
        return repository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipe creer(@RequestBody Equipe equipe) {
        if (equipe.getNom() == null || equipe.getNom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom de l'équipe est obligatoire");
        }
        equipe.setId(null);
        return repository.save(equipe);
    }
}

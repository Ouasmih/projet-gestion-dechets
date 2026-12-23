package ma.ecole.dechets.suivi;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des incidents.
 *
 *   POST /incidents                  déclarer un incident (il est OUVERT)
 *   GET  /incidents                  lister tous les incidents
 *   GET  /incidents?statut=OUVERT    lister seulement les incidents ouverts (ou RESOLU)
 *   PUT  /incidents/{id}/resoudre    marquer un incident comme RESOLU
 */
@RestController
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentRepository repository;
    private final PlanificationClient planificationClient;

    public IncidentController(IncidentRepository repository, PlanificationClient planificationClient) {
        this.repository = repository;
        this.planificationClient = planificationClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident declarer(@RequestBody Incident incident) {
        if (incident.getCircuitId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le circuit est obligatoire");
        }
        if (incident.getDescription() == null || incident.getDescription().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La description est obligatoire");
        }
        if (!planificationClient.circuitExiste(incident.getCircuitId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le circuit " + incident.getCircuitId() + " n'existe pas");
        }
        incident.setId(null);
        incident.setStatut(StatutIncident.OUVERT);          // un nouvel incident est toujours ouvert
        incident.setDateDeclaration(LocalDateTime.now());
        return repository.save(incident);
    }

    @GetMapping
    public List<Incident> lister(@RequestParam(required = false) StatutIncident statut) {
        if (statut == null) {
            return repository.findAll();
        }
        return repository.findByStatut(statut);
    }

    @PutMapping("/{id}/resoudre")
    public Incident resoudre(@PathVariable Long id) {
        Incident incident = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident " + id + " introuvable"));
        incident.setStatut(StatutIncident.RESOLU);
        return repository.save(incident);
    }
}

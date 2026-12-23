package ma.ecole.dechets.planification;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST des circuits.
 *
 *   GET /circuits                          lister les circuits
 *   GET /circuits/{id}                     voir un circuit
 *   POST /circuits                         créer un circuit (poubelles + véhicule)
 *   PUT /circuits/{id}/equipe/{equipeId}   affecter une équipe au circuit
 */
@RestController
@RequestMapping("/circuits")
public class CircuitController {

    private final CircuitRepository circuitRepository;
    private final EquipeRepository equipeRepository;
    private final RessourcesClient ressourcesClient;

    public CircuitController(CircuitRepository circuitRepository,
                             EquipeRepository equipeRepository,
                             RessourcesClient ressourcesClient) {
        this.circuitRepository = circuitRepository;
        this.equipeRepository = equipeRepository;
        this.ressourcesClient = ressourcesClient;
    }

    @GetMapping
    public List<Circuit> lister() {
        return circuitRepository.findAll();
    }

    @GetMapping("/{id}")
    public Circuit trouver(@PathVariable Long id) {
        return circuitRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Circuit " + id + " introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Circuit creer(@RequestBody Circuit circuit) {
        // 1. Vérifier les données reçues
        if (circuit.getVehiculeId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le véhicule est obligatoire");
        }
        if (circuit.getPoubelleIds() == null || circuit.getPoubelleIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le circuit doit contenir au moins une poubelle");
        }

        // 2. Demander au service Ressources si le véhicule et les poubelles existent
        if (!ressourcesClient.vehiculeExiste(circuit.getVehiculeId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le véhicule " + circuit.getVehiculeId() + " n'existe pas");
        }
        for (Long poubelleId : circuit.getPoubelleIds()) {
            if (!ressourcesClient.poubelleExiste(poubelleId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La poubelle " + poubelleId + " n'existe pas");
            }
        }

        // 3. Enregistrer le circuit (sans équipe pour l'instant)
        circuit.setId(null);
        circuit.setEquipeId(null);
        return circuitRepository.save(circuit);
    }

    @PutMapping("/{id}/equipe/{equipeId}")
    public Circuit affecterEquipe(@PathVariable Long id, @PathVariable Long equipeId) {
        Circuit circuit = trouver(id);
        if (!equipeRepository.existsById(equipeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipe " + equipeId + " introuvable");
        }
        circuit.setEquipeId(equipeId);
        return circuitRepository.save(circuit);
    }
}

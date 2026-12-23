package ma.ecole.dechets.suivi;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST pour voir et changer l'état des circuits.
 *
 *   GET /suivi/circuits             voir l'état de tous les circuits
 *   PUT /suivi/circuits/{id}/etat   changer l'état d'un circuit
 */
@RestController
@RequestMapping("/suivi/circuits")
public class SuiviController {

    /** Une ligne du tableau de suivi renvoyé en JSON. */
    public record EtatCircuitVue(Long circuitId, String nom, Long equipeId, Etat etat, long incidentsOuverts) {}

    /** Le corps JSON attendu pour changer l'état, ex : {"etat": "EN_COURS"} */
    public record ChangementEtat(Etat etat) {}

    private final SuiviCircuitRepository suiviRepository;
    private final IncidentRepository incidentRepository;
    private final PlanificationClient planificationClient;

    public SuiviController(SuiviCircuitRepository suiviRepository,
                           IncidentRepository incidentRepository,
                           PlanificationClient planificationClient) {
        this.suiviRepository = suiviRepository;
        this.incidentRepository = incidentRepository;
        this.planificationClient = planificationClient;
    }

    @GetMapping
    public List<EtatCircuitVue> voirEtats() {
        List<EtatCircuitVue> resultat = new ArrayList<>();
        // 1. On demande la liste des circuits au service Planification
        for (PlanificationClient.CircuitInfo circuit : planificationClient.listerCircuits()) {
            // 2. On cherche son état ici (PLANIFIE par défaut si personne ne l'a encore changé)
            Etat etat = suiviRepository.findById(circuit.id())
                    .map(SuiviCircuit::getEtat)
                    .orElse(Etat.PLANIFIE);
            // 3. On compte ses incidents encore ouverts
            long ouverts = incidentRepository.countByCircuitIdAndStatut(circuit.id(), StatutIncident.OUVERT);
            resultat.add(new EtatCircuitVue(circuit.id(), circuit.nom(), circuit.equipeId(), etat, ouverts));
        }
        return resultat;
    }

    @PutMapping("/{id}/etat")
    public SuiviCircuit changerEtat(@PathVariable Long id, @RequestBody ChangementEtat changement) {
        if (changement.etat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'état est obligatoire (PLANIFIE, EN_COURS ou TERMINE)");
        }
        if (!planificationClient.circuitExiste(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Circuit " + id + " introuvable");
        }
        // save() crée la ligne si elle n'existe pas encore, sinon la met à jour
        return suiviRepository.save(new SuiviCircuit(id, changement.etat()));
    }
}

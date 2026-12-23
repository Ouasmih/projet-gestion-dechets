package ma.ecole.dechets.planification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Planification (circuits et équipes).
 * Lancer cette classe démarre un petit serveur web avec l'API REST du service.
 */
@SpringBootApplication
public class PlanificationApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlanificationApplication.class, args);
    }
}

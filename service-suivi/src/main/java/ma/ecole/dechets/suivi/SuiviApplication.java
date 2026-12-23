package ma.ecole.dechets.suivi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Suivi (état des circuits et incidents).
 * Lancer cette classe démarre un petit serveur web avec l'API REST du service.
 */
@SpringBootApplication
public class SuiviApplication {

    public static void main(String[] args) {
        SpringApplication.run(SuiviApplication.class, args);
    }
}

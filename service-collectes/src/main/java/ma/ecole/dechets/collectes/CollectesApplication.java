package ma.ecole.dechets.collectes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Collectes (collectes des poubelles).
 * Lancer cette classe démarre un petit serveur web avec l'API REST du service.
 */
@SpringBootApplication
public class CollectesApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollectesApplication.class, args);
    }
}

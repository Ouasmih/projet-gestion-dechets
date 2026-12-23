package ma.ecole.dechets.ressources;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Ressources (poubelles et véhicules).
 * Lancer cette classe démarre un petit serveur web avec l'API REST du service.
 */
@SpringBootApplication
public class RessourcesApplication {

    public static void main(String[] args) {
        SpringApplication.run(RessourcesApplication.class, args);
    }
}

package ma.ecole.dechets.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Auth (inscription, connexion et jetons JWT).
 * Lancer cette classe démarre un petit serveur web avec l'API REST du service.
 */
@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}

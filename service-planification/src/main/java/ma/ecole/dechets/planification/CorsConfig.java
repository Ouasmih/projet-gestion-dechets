package ma.ecole.dechets.planification;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * CORS : autorise la page web (dossier frontend/) à appeler ce service.
 *
 * Par sécurité, un navigateur bloque les appels d'une page vers un autre
 * "site" (ici un autre port). Ce filtre ajoute les en-têtes qui disent
 * au navigateur que c'est permis. Il passe AVANT le filtre JWT, pour que
 * même les réponses 401 soient lisibles par la page.
 */
@Configuration
public class CorsConfig {

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");   // projet d'école : toutes les origines sont acceptées
        config.addAllowedHeader("*");   // dont l'en-tête Authorization
        config.addAllowedMethod("*");   // GET, POST, PUT, DELETE...

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<CorsFilter> filtre = new FilterRegistrationBean<>(new CorsFilter(source));
        filtre.setOrder(Ordered.HIGHEST_PRECEDENCE);   // exécuté en premier
        return filtre;
    }
}

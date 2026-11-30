package pe.edu.utp.citasmedicas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Origenes permitidos para consumir la API. Se configuran con la variable
 * de entorno CORS_ORIGENES (lista separada por comas), de modo que el mismo
 * binario sirve en local (http://localhost:4200) y en la nube (dominio de Vercel).
 * Spring Security toma esta configuracion para responder las peticiones
 * previas (OPTIONS) antes de exigir el token.
 */
@Configuration
public class CorsConfig {

    private final List<String> origenes;

    public CorsConfig(@Value("${app.cors.origenes}") String origenes) {
        this.origenes = List.of(origenes.split("\\s*,\\s*"));
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origenes);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", cors);
        fuente.registerCorsConfiguration("/actuator/**", cors);
        return fuente;
    }
}

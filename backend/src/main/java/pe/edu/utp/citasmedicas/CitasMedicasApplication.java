package pe.edu.utp.citasmedicas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada de la API REST de gestion de citas medicas
 * de la Clinica Vitalis.
 */
@SpringBootApplication
@EnableScheduling
public class CitasMedicasApplication {

    public static void main(String[] args) {
        SpringApplication.run(CitasMedicasApplication.class, args);
    }
}

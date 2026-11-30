package pe.edu.utp.citasmedicas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pe.edu.utp.citasmedicas.repository.UsuarioRepository;
import pe.edu.utp.citasmedicas.security.FiltroJwt;

import java.io.IOException;
import java.util.Map;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

/**
 * Seguridad de la API: sin sesion de servidor (cada peticion trae su token
 * JWT), CORS habilitado para el portal, y rutas publicas solo para iniciar
 * sesion, registrarse, consultar el catalogo y el estado del servicio.
 * El detalle por rol se declara en cada controlador con @PreAuthorize.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class ConfiguracionSeguridad {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Los usuarios viven en la tabla "usuario"; no se usa el usuario generado por Spring Boot. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return nombre -> usuarios.findByUsuario(nombre)
                .map(u -> User.withUsername(u.getUsuario())
                        .password(u.getClave())
                        .roles(u.getRol().name())
                        .disabled(!u.isActivo())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + nombre));
    }

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http, FiltroJwt filtroJwt, ObjectMapper mapper)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))   // consola H2 del perfil dev
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(antMatcher(HttpMethod.OPTIONS, "/**")).permitAll()
                .requestMatchers(antMatcher("/api/auth/login"), antMatcher("/api/auth/registro")).permitAll()
                .requestMatchers(antMatcher("/actuator/health"), antMatcher("/h2/**")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/especialidades"),
                                 antMatcher(HttpMethod.GET, "/api/medicos")).permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        responder(res, HttpServletResponse.SC_UNAUTHORIZED, "Debe iniciar sesión.", mapper))
                .accessDeniedHandler((req, res, ex) ->
                        responder(res, HttpServletResponse.SC_FORBIDDEN, "No tiene permiso para esta operación.", mapper)))
            .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void responder(HttpServletResponse res, int estado, String mensaje, ObjectMapper mapper)
            throws IOException {
        res.setStatus(estado);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), Map.of("mensaje", mensaje));
    }
}

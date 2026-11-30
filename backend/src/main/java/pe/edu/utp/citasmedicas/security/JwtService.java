package pe.edu.utp.citasmedicas.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.edu.utp.citasmedicas.model.Rol;
import pe.edu.utp.citasmedicas.model.Usuario;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Emite y verifica los tokens JWT firmados con HMAC-SHA256.
 * La clave de firma y la vigencia se configuran en application.properties
 * (variables JWT_SECRETO y JWT_HORAS en produccion).
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long horasDeVigencia;

    public JwtService(@Value("${app.jwt.secreto}") String secreto,
                      @Value("${app.jwt.horas}") long horasDeVigencia) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.horasDeVigencia = horasDeVigencia;
    }

    public String generar(Usuario u) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("id", u.getId());
        datos.put("rol", u.getRol().name());
        datos.put("nombre", u.getNombre());
        if (u.getPaciente() != null) {
            datos.put("pacienteId", u.getPaciente().getId());
            datos.put("dni", u.getPaciente().getDni());
        }
        if (u.getMedico() != null) {
            datos.put("medicoId", u.getMedico().getId());
        }
        Date ahora = new Date();
        return Jwts.builder()
                .subject(u.getUsuario())
                .claims(datos)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + horasDeVigencia * 3_600_000L))
                .signWith(clave)
                .compact();
    }

    /** Devuelve el usuario contenido en el token, o vacio si el token es invalido o vencio. */
    public Optional<UsuarioAutenticado> leer(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
            return Optional.of(new UsuarioAutenticado(
                    c.get("id", Long.class),
                    c.getSubject(),
                    c.get("nombre", String.class),
                    Rol.valueOf(c.get("rol", String.class)),
                    c.get("pacienteId", Long.class),
                    c.get("dni", String.class),
                    c.get("medicoId", Long.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}

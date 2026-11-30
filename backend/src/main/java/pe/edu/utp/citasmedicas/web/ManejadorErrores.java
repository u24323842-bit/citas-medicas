package pe.edu.utp.citasmedicas.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Convierte las excepciones de la aplicacion en respuestas JSON con un
 * campo "mensaje" que el portal muestra al usuario.
 *
 *  - IllegalStateException    -> 409 Conflict     (horario ocupado, DNI repetido)
 *  - NoSuchElementException   -> 404 Not Found    (cita, paciente o medico inexistente)
 *  - IllegalArgumentException -> 400 Bad Request  (regla de negocio incumplida)
 *  - Validacion de campos     -> 400 Bad Request
 *  - BadCredentialsException  -> 401 Unauthorized (usuario o contrasena incorrectos)
 *  - AccessDeniedException    -> 403 Forbidden    (rol sin permiso para la operacion)
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflicto(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> peticionInvalida(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
        String detalle = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getDefaultMessage())
                .collect(Collectors.joining(" "));
        return ResponseEntity.badRequest().body(Map.of("mensaje", detalle));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> credenciales(BadCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", e.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> accesoDenegado(AccessDeniedException e) {
        String mensaje = e.getMessage() == null || e.getMessage().startsWith("Access Denied")
                ? "No tiene permiso para esta operación." : e.getMessage();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("mensaje", mensaje));
    }
}

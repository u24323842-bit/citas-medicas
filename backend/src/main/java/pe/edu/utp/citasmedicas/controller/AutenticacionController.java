package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.LoginRequest;
import pe.edu.utp.citasmedicas.dto.RegistroRequest;
import pe.edu.utp.citasmedicas.dto.SesionResponse;
import pe.edu.utp.citasmedicas.security.SesionActual;
import pe.edu.utp.citasmedicas.service.AutenticacionService;

/**
 * Inicio de sesion y registro de pacientes (CU-01).
 *
 *  POST /api/auth/login     -> token JWT y datos del usuario
 *  POST /api/auth/registro  -> crea la cuenta del paciente y la inicia
 *  GET  /api/auth/yo        -> sesion vigente (requiere token)
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;
    private final SesionActual sesionActual;

    public AutenticacionController(AutenticacionService autenticacionService, SesionActual sesionActual) {
        this.autenticacionService = autenticacionService;
        this.sesionActual = sesionActual;
    }

    @PostMapping("/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest datos) {
        return autenticacionService.login(datos);
    }

    @PostMapping("/registro")
    public ResponseEntity<SesionResponse> registro(@Valid @RequestBody RegistroRequest datos) {
        return new ResponseEntity<>(autenticacionService.registrarPaciente(datos), HttpStatus.CREATED);
    }

    @GetMapping("/yo")
    public SesionResponse yo() {
        return autenticacionService.sesionDe(sesionActual.actual());
    }
}

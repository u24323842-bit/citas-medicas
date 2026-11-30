package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.security.SesionActual;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Consulta y registro de pacientes para el personal de la clinica.
 * El paciente crea su propia cuenta en /api/auth/registro y solo puede
 * consultar su propia ficha.
 */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteRepository pacienteRepository;
    private final SesionActual sesionActual;

    public PacienteController(PacienteRepository pacienteRepository, SesionActual sesionActual) {
        this.pacienteRepository = pacienteRepository;
        this.sesionActual = sesionActual;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN')")
    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    @GetMapping("/{dni}")
    public Paciente buscarPorDni(@PathVariable String dni) {
        sesionActual.exigirPacienteConDni(dni);
        return pacienteRepository.findByDni(dni)
                .orElseThrow(() -> new NoSuchElementException("No existe un paciente con DNI " + dni + "."));
    }

    /** Registro en ventanilla (recepcion): crea la ficha sin cuenta de acceso. */
    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN')")
    public ResponseEntity<Paciente> registrar(@Valid @RequestBody Paciente paciente) {
        if (pacienteRepository.findByDni(paciente.getDni()).isPresent()) {
            throw new IllegalStateException("El DNI " + paciente.getDni() + " ya está registrado.");
        }
        paciente.setId(null);
        return new ResponseEntity<>(pacienteRepository.save(paciente), HttpStatus.CREATED);
    }
}

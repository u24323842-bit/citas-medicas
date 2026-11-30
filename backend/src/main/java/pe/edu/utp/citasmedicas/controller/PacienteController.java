package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Registro y consulta de pacientes. El portal identifica al paciente
 * por su DNI antes de reservar.
 */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteRepository pacienteRepository;

    public PacienteController(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @GetMapping
    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    @GetMapping("/{dni}")
    public Paciente buscarPorDni(@PathVariable String dni) {
        return pacienteRepository.findByDni(dni)
                .orElseThrow(() -> new NoSuchElementException("No existe un paciente con DNI " + dni + "."));
    }

    @PostMapping
    public ResponseEntity<Paciente> registrar(@Valid @RequestBody Paciente paciente) {
        if (pacienteRepository.findByDni(paciente.getDni()).isPresent()) {
            throw new IllegalStateException("El DNI " + paciente.getDni() + " ya esta registrado.");
        }
        paciente.setId(null);
        return new ResponseEntity<>(pacienteRepository.save(paciente), HttpStatus.CREATED);
    }
}

package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.service.CitaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicios REST de agendamiento de citas consumidos
 * por el portal del paciente y por el panel de recepcion.
 */
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    /**
     * Lista citas. Con ?dni= devuelve las del paciente; con ?fecha= la agenda
     * del dia (panel de recepcion); sin parametros, todas.
     */
    @GetMapping
    public List<CitaResponse> listar(
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        if (dni != null) {
            return citaService.citasDelPaciente(dni);
        }
        if (fecha != null) {
            return citaService.agendaDelDia(fecha);
        }
        return citaService.listar();
    }

    @GetMapping("/disponibilidad")
    public List<LocalDateTime> disponibilidad(
            @RequestParam Long medicoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return citaService.disponibilidad(medicoId, fecha);
    }

    @PostMapping
    public ResponseEntity<CitaResponse> reservar(@Valid @RequestBody CitaRequest datos) {
        return new ResponseEntity<>(citaService.reservar(datos), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public CitaResponse reprogramar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHora) {
        return citaService.reprogramar(id, fechaHora);
    }

    @PutMapping("/{id}/estado")
    public CitaResponse cambiarEstado(@PathVariable Long id, @RequestParam EstadoCita valor) {
        return citaService.cambiarEstado(id, valor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        citaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}

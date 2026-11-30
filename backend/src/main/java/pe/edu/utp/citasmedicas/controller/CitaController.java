package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.security.SesionActual;
import pe.edu.utp.citasmedicas.service.CitaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicios REST de agendamiento de citas consumidos por el portal del
 * paciente y por el panel de recepcion. Todas las rutas exigen sesion;
 * un paciente solo puede ver y modificar sus propias citas.
 */
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;
    private final SesionActual sesionActual;

    public CitaController(CitaService citaService, SesionActual sesionActual) {
        this.citaService = citaService;
        this.sesionActual = sesionActual;
    }

    /**
     * Lista citas. Con ?dni= devuelve las del paciente; con ?fecha= la agenda
     * del dia (personal de la clinica), filtrable por ?medicoId= y ?estado=;
     * sin parametros, todas (personal).
     */
    @GetMapping
    public List<CitaResponse> listar(
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long medicoId,
            @RequestParam(required = false) EstadoCita estado) {
        if (dni != null) {
            sesionActual.exigirPacienteConDni(dni);
            return citaService.citasDelPaciente(dni);
        }
        sesionActual.exigirPersonal();
        if (fecha != null) {
            return citaService.agendaDelDia(fecha, medicoId, estado);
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
        sesionActual.exigirPaciente(datos.getPacienteId());
        return new ResponseEntity<>(citaService.reservar(datos), HttpStatus.CREATED);
    }

    /** Comprobante de la cita: el paciente ve solo las suyas; el personal, cualquiera. */
    @GetMapping("/{id}")
    public CitaResponse obtener(@PathVariable Long id) {
        CitaResponse cita = citaService.obtener(id);
        sesionActual.exigirPaciente(cita.getPacienteId());
        return cita;
    }

    @PutMapping("/{id}")
    public CitaResponse reprogramar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHora) {
        sesionActual.exigirPaciente(citaService.obtener(id).getPacienteId());
        return citaService.reprogramar(id, fechaHora, sesionActual.esPaciente());
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN', 'MEDICO')")
    public CitaResponse cambiarEstado(@PathVariable Long id, @RequestParam EstadoCita valor) {
        return citaService.cambiarEstado(id, valor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        sesionActual.exigirPaciente(citaService.obtener(id).getPacienteId());
        citaService.cancelar(id, sesionActual.esPaciente());
        return ResponseEntity.noContent().build();
    }
}

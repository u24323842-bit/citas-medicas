package pe.edu.utp.citasmedicas.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.NotificacionResponse;
import pe.edu.utp.citasmedicas.security.SesionActual;
import pe.edu.utp.citasmedicas.service.CitaService;
import pe.edu.utp.citasmedicas.service.NotificacionService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Registro de correos emitidos (CU-07). El personal consulta el registro y
 * puede disparar los recordatorios a mano; el paciente ve los de su cita.
 */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;
    private final CitaService citaService;
    private final SesionActual sesionActual;

    public NotificacionController(NotificacionService notificacionService, CitaService citaService,
                                  SesionActual sesionActual) {
        this.notificacionService = notificacionService;
        this.citaService = citaService;
        this.sesionActual = sesionActual;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN')")
    public List<NotificacionResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return notificacionService.listar(desde, hasta);
    }

    @GetMapping("/cita/{citaId}")
    public List<NotificacionResponse> deLaCita(@PathVariable Long citaId) {
        sesionActual.exigirPaciente(citaService.obtener(citaId).getPacienteId());
        return notificacionService.deLaCita(citaId);
    }

    @GetMapping("/estado")
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN')")
    public Map<String, Object> estado() {
        return Map.of("servidorDeCorreo", notificacionService.hayServidorDeCorreo());
    }

    /** Dispara el recordatorio de 24 h a mano (el sistema lo hace solo cada 15 minutos). */
    @PostMapping("/recordatorios")
    @PreAuthorize("hasAnyRole('RECEPCIONISTA', 'ADMIN')")
    public Map<String, Integer> ejecutarRecordatorios() {
        return Map.of("emitidos", notificacionService.enviarRecordatoriosPendientes());
    }
}

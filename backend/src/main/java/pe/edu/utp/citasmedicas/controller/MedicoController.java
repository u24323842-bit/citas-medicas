package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.HorarioRequest;
import pe.edu.utp.citasmedicas.dto.HorarioResumen;
import pe.edu.utp.citasmedicas.dto.MedicoRequest;
import pe.edu.utp.citasmedicas.model.HorarioAtencion;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.service.AdministracionService;

import java.util.List;

/**
 * Medicos de la clinica. La consulta por especialidad es publica (la usa
 * el portal para reservar); el alta, edicion, baja y los horarios de
 * atencion son del administrador (CU-08).
 */
@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final MedicoRepository medicoRepository;
    private final AdministracionService administracion;

    public MedicoController(MedicoRepository medicoRepository, AdministracionService administracion) {
        this.medicoRepository = medicoRepository;
        this.administracion = administracion;
    }

    @GetMapping
    public List<Medico> listar(@RequestParam(required = false) Long especialidadId) {
        if (especialidadId != null) {
            return medicoRepository.findByEspecialidadIdOrderByApellidos(especialidadId);
        }
        return medicoRepository.findAllByOrderByApellidos();
    }

    @GetMapping("/{id}")
    public Medico obtener(@PathVariable Long id) {
        return administracion.medico(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Medico> crear(@Valid @RequestBody MedicoRequest datos) {
        return new ResponseEntity<>(administracion.crearMedico(datos), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Medico editar(@PathVariable Long id, @Valid @RequestBody MedicoRequest datos) {
        return administracion.editarMedico(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        administracion.eliminarMedico(id);
        return ResponseEntity.noContent().build();
    }

    /** Bloques de atención de todos los médicos, con el id de cada uno. */
    @GetMapping("/horarios")
    public List<HorarioResumen> todosLosHorarios() {
        return administracion.todosLosHorarios();
    }

    /** Bloques de atencion del medico (dia de la semana y rango de horas). */
    @GetMapping("/{id}/horarios")
    public List<HorarioAtencion> horarios(@PathVariable Long id) {
        return administracion.horariosDe(id);
    }

    /** Reemplaza los bloques de atencion del medico. */
    @PutMapping("/{id}/horarios")
    @PreAuthorize("hasRole('ADMIN')")
    public List<HorarioAtencion> definirHorarios(@PathVariable Long id,
                                                 @RequestBody List<@Valid HorarioRequest> bloques) {
        return administracion.definirHorarios(id, bloques);
    }
}

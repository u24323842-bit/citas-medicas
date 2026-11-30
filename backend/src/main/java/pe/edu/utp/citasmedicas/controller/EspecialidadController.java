package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.EspecialidadRequest;
import pe.edu.utp.citasmedicas.model.Especialidad;
import pe.edu.utp.citasmedicas.repository.EspecialidadRepository;
import pe.edu.utp.citasmedicas.service.AdministracionService;

import java.util.List;

/**
 * Catalogo de especialidades. La consulta es publica; el mantenimiento
 * es del administrador (CU-08).
 */
@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    private final EspecialidadRepository especialidadRepository;
    private final AdministracionService administracion;

    public EspecialidadController(EspecialidadRepository especialidadRepository, AdministracionService administracion) {
        this.especialidadRepository = especialidadRepository;
        this.administracion = administracion;
    }

    @GetMapping
    public List<Especialidad> listar() {
        return especialidadRepository.findAllByOrderByNombre();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Especialidad> crear(@Valid @RequestBody EspecialidadRequest datos) {
        return new ResponseEntity<>(administracion.crearEspecialidad(datos), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Especialidad editar(@PathVariable Long id, @Valid @RequestBody EspecialidadRequest datos) {
        return administracion.editarEspecialidad(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        administracion.eliminarEspecialidad(id);
        return ResponseEntity.noContent().build();
    }
}

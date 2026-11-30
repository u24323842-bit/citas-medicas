package pe.edu.utp.citasmedicas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.citasmedicas.model.Especialidad;
import pe.edu.utp.citasmedicas.repository.EspecialidadRepository;

import java.util.List;

/**
 * Catalogo de especialidades que atiende la clinica.
 */
@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    private final EspecialidadRepository especialidadRepository;

    public EspecialidadController(EspecialidadRepository especialidadRepository) {
        this.especialidadRepository = especialidadRepository;
    }

    @GetMapping
    public List<Especialidad> listar() {
        return especialidadRepository.findAllByOrderByNombre();
    }
}

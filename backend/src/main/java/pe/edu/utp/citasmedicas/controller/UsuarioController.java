package pe.edu.utp.citasmedicas.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.citasmedicas.dto.UsuarioRequest;
import pe.edu.utp.citasmedicas.dto.UsuarioResponse;
import pe.edu.utp.citasmedicas.service.AdministracionService;

import java.util.List;

/**
 * Cuentas de acceso, solo para el administrador: lista todas las cuentas,
 * crea las del personal (recepcion y administracion) y permite activar,
 * desactivar o cambiar la contrasena de cualquiera.
 */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final AdministracionService administracion;

    public UsuarioController(AdministracionService administracion) {
        this.administracion = administracion;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return administracion.usuarios();
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest datos) {
        return new ResponseEntity<>(administracion.crearUsuario(datos), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public UsuarioResponse editar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest datos) {
        return administracion.editarUsuario(id, datos);
    }
}

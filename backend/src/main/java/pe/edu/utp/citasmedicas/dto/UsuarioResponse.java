package pe.edu.utp.citasmedicas.dto;

import pe.edu.utp.citasmedicas.model.Rol;
import pe.edu.utp.citasmedicas.model.Usuario;

/** Cuenta de acceso tal como la ve el administrador (sin la contrasena). */
public record UsuarioResponse(Long id,
                              String usuario,
                              String nombre,
                              Rol rol,
                              boolean activo,
                              Long pacienteId,
                              Long medicoId) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsuario(), u.getNombre(), u.getRol(), u.isActivo(),
                u.getPaciente() != null ? u.getPaciente().getId() : null,
                u.getMedico() != null ? u.getMedico().getId() : null);
    }
}

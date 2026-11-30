package pe.edu.utp.citasmedicas.security;

import pe.edu.utp.citasmedicas.model.Rol;

/**
 * Datos del usuario que viajan dentro del token JWT y que la API lee en
 * cada peticion sin consultar la base de datos.
 */
public record UsuarioAutenticado(Long id,
                                 String usuario,
                                 String nombre,
                                 Rol rol,
                                 Long pacienteId,
                                 String dni,
                                 Long medicoId) {
}

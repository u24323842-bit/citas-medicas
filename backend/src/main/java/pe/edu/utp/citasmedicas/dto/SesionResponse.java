package pe.edu.utp.citasmedicas.dto;

import pe.edu.utp.citasmedicas.model.Rol;

/**
 * Respuesta del inicio de sesion: el token que el portal enviara en cada
 * peticion y los datos del usuario para armar el menu segun su rol.
 */
public record SesionResponse(String token,
                             String usuario,
                             String nombre,
                             Rol rol,
                             Long pacienteId,
                             String dni,
                             Long medicoId) {
}

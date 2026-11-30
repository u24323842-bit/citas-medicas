package pe.edu.utp.citasmedicas.model;

/**
 * Roles del sistema, uno por cada actor del diagrama de casos de uso:
 * el paciente usa el portal de autoservicio, el recepcionista gestiona la
 * agenda en ventanilla, el medico consulta sus turnos y el administrador
 * de TI mantiene el catalogo de medicos, especialidades y horarios.
 */
public enum Rol {
    PACIENTE,
    RECEPCIONISTA,
    MEDICO,
    ADMIN
}

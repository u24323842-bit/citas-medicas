package pe.edu.utp.citasmedicas.dto;

import pe.edu.utp.citasmedicas.model.HorarioAtencion;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Bloque de atención con el id de su médico, para listar los horarios de todos los médicos de una vez. */
public record HorarioResumen(Long medicoId, DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFin) {

    public static HorarioResumen de(HorarioAtencion h) {
        return new HorarioResumen(h.getMedico().getId(), h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin());
    }
}

package pe.edu.utp.citasmedicas.dto;

import java.time.LocalDate;
import java.util.List;

/** Reporte de citas de un periodo (modulo de reportes). */
public record ReporteResponse(LocalDate desde,
                              LocalDate hasta,
                              long totalCitas,
                              long reservadas,
                              long confirmadas,
                              long atendidas,
                              long canceladas,
                              double tasaCancelacion,
                              double tasaAtencion,
                              long pacientesNuevos,
                              List<Fila> porEspecialidad,
                              List<Fila> porMedico,
                              List<FilaDia> porDia) {

    /** Fila de agregado: nombre (especialidad o medico), detalle (especialidad del medico) y conteos. */
    public record Fila(String nombre, String detalle, long total, long atendidas, long canceladas) {
    }

    public record FilaDia(LocalDate fecha, long total, long canceladas) {
    }
}

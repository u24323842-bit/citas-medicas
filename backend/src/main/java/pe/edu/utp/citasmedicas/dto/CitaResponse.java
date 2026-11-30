package pe.edu.utp.citasmedicas.dto;

import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;

import java.time.LocalDateTime;

/**
 * Vista de una cita tal como la consume el portal: incluye los nombres
 * del paciente, del medico y de la especialidad para mostrarlos sin
 * consultas adicionales.
 */
public class CitaResponse {

    private Long id;
    private LocalDateTime fechaHora;
    private EstadoCita estado;
    private String motivo;
    private Long pacienteId;
    private String pacienteDni;
    private String pacienteNombre;
    private Long medicoId;
    private String medicoNombre;
    private String especialidad;

    public static CitaResponse de(Cita cita) {
        CitaResponse r = new CitaResponse();
        r.id = cita.getId();
        r.fechaHora = cita.getFechaHora();
        r.estado = cita.getEstado();
        r.motivo = cita.getMotivo();
        r.pacienteId = cita.getPaciente().getId();
        r.pacienteDni = cita.getPaciente().getDni();
        r.pacienteNombre = cita.getPaciente().getNombres() + " " + cita.getPaciente().getApellidos();
        r.medicoId = cita.getMedico().getId();
        r.medicoNombre = cita.getMedico().getNombres() + " " + cita.getMedico().getApellidos();
        r.especialidad = cita.getMedico().getEspecialidad().getNombre();
        return r;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public String getPacienteDni() {
        return pacienteDni;
    }

    public String getPacienteNombre() {
        return pacienteNombre;
    }

    public Long getMedicoId() {
        return medicoId;
    }

    public String getMedicoNombre() {
        return medicoNombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }
}

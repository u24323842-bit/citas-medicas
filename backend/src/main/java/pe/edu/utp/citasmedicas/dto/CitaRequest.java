package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Datos que envia el portal para reservar una cita.
 * El paciente y el medico se identifican por su id.
 */
public class CitaRequest {

    @NotNull(message = "El paciente es obligatorio.")
    private Long pacienteId;

    @NotNull(message = "El médico es obligatorio.")
    private Long medicoId;

    @NotNull(message = "La fecha y hora son obligatorias.")
    private LocalDateTime fechaHora;

    @Size(max = 250, message = "El motivo no puede superar 250 caracteres.")
    private String motivo;

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Long getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(Long medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}

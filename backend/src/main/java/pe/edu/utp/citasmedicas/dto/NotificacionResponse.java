package pe.edu.utp.citasmedicas.dto;

import pe.edu.utp.citasmedicas.model.Notificacion;

import java.time.LocalDateTime;

/** Notificacion tal como la ve el personal en el registro de correos. */
public record NotificacionResponse(Long id,
                                   Long citaId,
                                   String pacienteNombre,
                                   Notificacion.Tipo tipo,
                                   String destinatario,
                                   String asunto,
                                   String cuerpo,
                                   Notificacion.Estado estado,
                                   LocalDateTime creadaEn,
                                   LocalDateTime enviadaEn,
                                   String error) {

    public static NotificacionResponse de(Notificacion n) {
        return new NotificacionResponse(n.getId(), n.getCita().getId(),
                n.getCita().getPaciente().getNombres() + " " + n.getCita().getPaciente().getApellidos(),
                n.getTipo(), n.getDestinatario(), n.getAsunto(), n.getCuerpo(), n.getEstado(),
                n.getCreadaEn(), n.getEnviadaEn(), n.getError());
    }
}

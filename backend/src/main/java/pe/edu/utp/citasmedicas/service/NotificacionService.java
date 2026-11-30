package pe.edu.utp.citasmedicas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.NotificacionResponse;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.model.Notificacion;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.NotificacionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CU-07 Emitir notificacion por correo. Cada correo se registra en la tabla
 * notificacion y, si hay un servidor SMTP configurado (SPRING_MAIL_HOST),
 * se envia; si no, queda como REGISTRADA y se escribe en el log. El
 * recordatorio automatico corre cada app.recordatorios.intervalo-ms y
 * cubre las citas de las proximas app.recordatorios.horas-antes horas.
 */
@Service
@Transactional
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final NotificacionRepository notificaciones;
    private final CitaRepository citas;
    private final ObjectProvider<JavaMailSender> correo;
    private final String servidorSmtp;
    private final String remitente;
    private final long horasAntes;

    public NotificacionService(NotificacionRepository notificaciones, CitaRepository citas,
                               ObjectProvider<JavaMailSender> correo,
                               @Value("${spring.mail.host:}") String servidorSmtp,
                               @Value("${app.correo.remitente}") String remitente,
                               @Value("${app.recordatorios.horas-antes:24}") long horasAntes) {
        this.notificaciones = notificaciones;
        this.citas = citas;
        this.correo = correo;
        this.servidorSmtp = servidorSmtp == null ? "" : servidorSmtp.trim();
        this.remitente = remitente;
        this.horasAntes = horasAntes;
    }

    /** Hay servidor de correo solo si SPRING_MAIL_HOST tiene valor (una variable vacia cuenta como ausente). */
    public boolean hayServidorDeCorreo() {
        return !servidorSmtp.isEmpty() && correo.getIfAvailable() != null;
    }

    public Notificacion confirmacion(Cita cita) {
        return emitir(cita, Notificacion.Tipo.CONFIRMACION,
                "Cita reservada - Clínica Vitalis",
                "Su cita quedo reservada.\n\n" + detalle(cita)
                        + "\nPresentese 10 minutos antes con su DNI. Puede reprogramar o cancelar desde el portal con al menos 4 horas de anticipación.");
    }

    public Notificacion reprogramacion(Cita cita) {
        return emitir(cita, Notificacion.Tipo.REPROGRAMACION,
                "Cita reprogramada - Clínica Vitalis",
                "Su cita fue reprogramada.\n\n" + detalle(cita));
    }

    public Notificacion cancelacion(Cita cita) {
        return emitir(cita, Notificacion.Tipo.CANCELACION,
                "Cita cancelada - Clínica Vitalis",
                "Su cita fue cancelada y el turno quedo liberado.\n\n" + detalle(cita)
                        + "\nSi lo desea, reserve un nuevo turno desde el portal.");
    }

    public Notificacion recordatorio(Cita cita) {
        return emitir(cita, Notificacion.Tipo.RECORDATORIO,
                "Recordatorio: su cita es mañana - Clínica Vitalis",
                "Le recordamos su cita de mañana.\n\n" + detalle(cita)
                        + "\nSi no podra asistir, cancele desde el portal para liberar el turno.");
    }

    /**
     * Recordatorios automaticos: citas reservadas o confirmadas dentro de las
     * proximas horasAntes horas que aun no tienen recordatorio.
     */
    @Scheduled(fixedDelayString = "${app.recordatorios.intervalo-ms:900000}", initialDelay = 60_000)
    public int enviarRecordatoriosPendientes() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Cita> proximas = citas.findByEstadoInAndFechaHoraBetween(
                List.of(EstadoCita.RESERVADA, EstadoCita.CONFIRMADA), ahora, ahora.plusHours(horasAntes));
        int enviados = 0;
        for (Cita c : proximas) {
            if (!notificaciones.existsByCitaIdAndTipo(c.getId(), Notificacion.Tipo.RECORDATORIO)) {
                recordatorio(c);
                enviados++;
            }
        }
        if (enviados > 0) {
            log.info("Recordatorios emitidos: {}", enviados);
        }
        return enviados;
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar(LocalDate desde, LocalDate hasta) {
        List<Notificacion> lista = desde == null || hasta == null
                ? notificaciones.findTop100ByOrderByCreadaEnDesc()
                : notificaciones.findByCreadaEnBetweenOrderByCreadaEnDesc(desde.atStartOfDay(), hasta.atTime(23, 59, 59));
        return lista.stream().map(NotificacionResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> deLaCita(Long citaId) {
        return notificaciones.findByCitaIdOrderByCreadaEnDesc(citaId).stream().map(NotificacionResponse::de).toList();
    }

    private Notificacion emitir(Cita cita, Notificacion.Tipo tipo, String asunto, String cuerpo) {
        Notificacion n = new Notificacion();
        n.setCita(cita);
        n.setTipo(tipo);
        n.setDestinatario(cita.getPaciente().getCorreo());
        n.setAsunto(asunto);
        n.setCuerpo("Estimado(a) " + cita.getPaciente().getNombres() + " " + cita.getPaciente().getApellidos() + ":\n\n"
                + cuerpo + "\n\nClinica Vitalis");
        JavaMailSender enviador = hayServidorDeCorreo() ? correo.getIfAvailable() : null;
        if (enviador == null) {
            n.setEstado(Notificacion.Estado.REGISTRADA);
            log.info("Correo registrado (sin servidor SMTP) para {}: {}", n.getDestinatario(), asunto);
        } else {
            try {
                SimpleMailMessage mensaje = new SimpleMailMessage();
                mensaje.setFrom(remitente);
                mensaje.setTo(n.getDestinatario());
                mensaje.setSubject(asunto);
                mensaje.setText(n.getCuerpo());
                enviador.send(mensaje);
                n.setEstado(Notificacion.Estado.ENVIADA);
                n.setEnviadaEn(LocalDateTime.now());
            } catch (Exception e) {
                n.setEstado(Notificacion.Estado.FALLIDA);
                n.setError(e.getMessage() == null ? e.getClass().getSimpleName()
                        : e.getMessage().substring(0, Math.min(250, e.getMessage().length())));
                log.warn("No se pudo enviar el correo a {}: {}", n.getDestinatario(), n.getError());
            }
        }
        return notificaciones.save(n);
    }

    private String detalle(Cita c) {
        return "Código de cita: " + String.format("%06d", c.getId())
                + "\nEspecialidad: " + c.getMedico().getEspecialidad().getNombre()
                + "\nMedico: " + c.getMedico().getNombres() + " " + c.getMedico().getApellidos()
                + "\nFecha: " + c.getFechaHora().format(FECHA)
                + "\nHora: " + c.getFechaHora().format(HORA) + "\n";
    }
}

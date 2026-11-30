package pe.edu.utp.citasmedicas.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.model.HorarioAtencion;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.HorarioAtencionRepository;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Logica de agendamiento de citas. Concentra la validacion de
 * disponibilidad que en el sistema heredado se hacia de forma manual
 * en recepcion, que es el origen de la duplicidad de citas.
 *
 * Los turnos duran 30 minutos y solo se ofrecen dentro de los bloques de
 * atencion que el administrador define para cada medico (HorarioAtencion).
 */
@Service
@Transactional
public class CitaService {

    private static final int MINUTOS_POR_CITA = 30;

    /** Horas minimas de anticipacion con las que el paciente puede cancelar o reprogramar (CU-04). */
    private final long anticipacionHoras;

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final HorarioAtencionRepository horarioRepository;
    private final NotificacionService notificacionService;

    public CitaService(CitaRepository citaRepository,
                       PacienteRepository pacienteRepository,
                       MedicoRepository medicoRepository,
                       HorarioAtencionRepository horarioRepository,
                       NotificacionService notificacionService,
                       @Value("${app.citas.anticipacion-horas:4}") long anticipacionHoras) {
        this.anticipacionHoras = anticipacionHoras;
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.horarioRepository = horarioRepository;
        this.notificacionService = notificacionService;
    }

    /**
     * Registra una cita siempre que el horario del medico este libre.
     * La tabla cita tiene la restriccion unica (medico_id, fecha_hora); si en
     * ese horario existe una cita CANCELADA se reutiliza la fila para que el
     * turno vuelva a estar disponible.
     */
    public CitaResponse reservar(CitaRequest datos) {
        Paciente paciente = pacienteRepository.findById(datos.getPacienteId())
                .orElseThrow(() -> new NoSuchElementException("El paciente no existe."));
        Medico medico = medicoRepository.findById(datos.getMedicoId())
                .orElseThrow(() -> new NoSuchElementException("El medico no existe."));
        LocalDateTime fechaHora = datos.getFechaHora();

        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede reservar en una fecha pasada.");
        }
        validarHorarioDeAtencion(medico.getId(), fechaHora);

        Optional<Cita> existente = citaRepository.findByMedicoIdAndFechaHora(medico.getId(), fechaHora);
        Cita cita;
        if (existente.isPresent()) {
            cita = existente.get();
            if (cita.getEstado() != EstadoCita.CANCELADA) {
                throw new IllegalStateException("El medico ya tiene una cita registrada en ese horario.");
            }
        } else {
            cita = new Cita();
            cita.setMedico(medico);
            cita.setFechaHora(fechaHora);
        }
        cita.setPaciente(paciente);
        cita.setMotivo(datos.getMotivo());
        cita.setEstado(EstadoCita.RESERVADA);
        cita = citaRepository.save(cita);
        notificacionService.confirmacion(cita);   // CU-07
        return CitaResponse.de(cita);
    }

    /**
     * Devuelve los horarios libres de un medico en una fecha dada: turnos de
     * 30 minutos dentro de sus bloques de atencion de ese dia de la semana,
     * sin contar las citas vigentes ni los turnos ya pasados.
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> disponibilidad(Long medicoId, LocalDate fecha) {
        if (!medicoRepository.existsById(medicoId)) {
            throw new NoSuchElementException("El medico no existe.");
        }
        List<HorarioAtencion> bloques =
                horarioRepository.findByMedicoIdAndDiaSemanaOrderByHoraInicio(medicoId, fecha.getDayOfWeek());
        if (bloques.isEmpty()) {
            return List.of();
        }
        List<Cita> ocupadas = citaRepository.findByMedicoIdAndFechaHoraBetween(
                medicoId, fecha.atStartOfDay(), fecha.atTime(LocalTime.MAX));
        LocalDateTime ahora = LocalDateTime.now();

        List<LocalDateTime> libres = new ArrayList<>();
        for (HorarioAtencion bloque : bloques) {
            LocalDateTime desde = fecha.atTime(bloque.getHoraInicio());
            LocalDateTime hasta = fecha.atTime(bloque.getHoraFin());
            for (LocalDateTime h = desde; h.isBefore(hasta); h = h.plusMinutes(MINUTOS_POR_CITA)) {
                final LocalDateTime horario = h;
                boolean ocupado = ocupadas.stream()
                        .anyMatch(c -> c.getFechaHora().equals(horario)
                                && c.getEstado() != EstadoCita.CANCELADA);
                if (!ocupado && horario.isAfter(ahora)) {
                    libres.add(horario);
                }
            }
        }
        return libres;
    }

    /** Reprogramacion desde recepcion: sin exigir anticipacion. */
    public CitaResponse reprogramar(Long id, LocalDateTime nuevaFechaHora) {
        return reprogramar(id, nuevaFechaHora, false);
    }

    /**
     * Reprograma la cita a otro turno libre del mismo medico. Si la pide el
     * paciente (exigirAnticipacion), debe faltar al menos app.citas.anticipacion-horas.
     */
    public CitaResponse reprogramar(Long id, LocalDateTime nuevaFechaHora, boolean exigirAnticipacion) {
        Cita cita = buscar(id);
        if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("Solo se reprograman citas reservadas o confirmadas.");
        }
        if (exigirAnticipacion) {
            validarAnticipacion(cita, "reprogramar");
        }
        if (nuevaFechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El nuevo horario ya paso.");
        }
        validarHorarioDeAtencion(cita.getMedico().getId(), nuevaFechaHora);
        Optional<Cita> ocupada = citaRepository.findByMedicoIdAndFechaHora(
                cita.getMedico().getId(), nuevaFechaHora);
        if (ocupada.isPresent() && ocupada.get().getEstado() != EstadoCita.CANCELADA) {
            throw new IllegalStateException("El nuevo horario ya esta ocupado.");
        }
        ocupada.ifPresent(citaRepository::delete);
        cita.setFechaHora(nuevaFechaHora);
        cita.setEstado(EstadoCita.RESERVADA);
        cita = citaRepository.save(cita);
        notificacionService.reprogramacion(cita);   // CU-07
        return CitaResponse.de(cita);
    }

    /** Cancelacion desde recepcion: sin exigir anticipacion. */
    public void cancelar(Long id) {
        cancelar(id, false);
    }

    /** Cancela la cita; si la pide el paciente (exigirAnticipacion), aplica la regla de anticipacion. */
    public void cancelar(Long id, boolean exigirAnticipacion) {
        Cita cita = buscar(id);
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("Una cita atendida no se puede cancelar.");
        }
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalStateException("La cita ya esta cancelada.");
        }
        if (exigirAnticipacion) {
            validarAnticipacion(cita, "cancelar");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        notificacionService.cancelacion(citaRepository.save(cita));   // CU-07
    }

    /**
     * Cambio de estado desde recepcion: CONFIRMADA cuando el paciente llega,
     * ATENDIDA cuando termina la consulta.
     */
    public CitaResponse cambiarEstado(Long id, EstadoCita nuevoEstado) {
        Cita cita = buscar(id);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalStateException("La cita esta cancelada.");
        }
        if (nuevoEstado != EstadoCita.CONFIRMADA && nuevoEstado != EstadoCita.ATENDIDA) {
            throw new IllegalArgumentException("Desde recepcion solo se confirma o se marca como atendida.");
        }
        cita.setEstado(nuevoEstado);
        return CitaResponse.de(citaRepository.save(cita));
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> citasDelPaciente(String dni) {
        return citaRepository.findByPacienteDniOrderByFechaHoraDesc(dni)
                .stream().map(CitaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> agendaDelDia(LocalDate fecha) {
        return agendaDelDia(fecha, null, null);
    }

    /** Agenda del dia con filtros opcionales por medico y estado (panel de recepcion y agenda del medico). */
    @Transactional(readOnly = true)
    public List<CitaResponse> agendaDelDia(LocalDate fecha, Long medicoId, EstadoCita estado) {
        return agenda(fecha, fecha, medicoId, estado);
    }

    /** Agenda entre dos fechas (inclusive), p. ej. la semana del medico, con filtros opcionales. */
    @Transactional(readOnly = true)
    public List<CitaResponse> agenda(LocalDate desde, LocalDate hasta, Long medicoId, EstadoCita estado) {
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha final debe ser igual o posterior a la inicial.");
        }
        if (hasta.isAfter(desde.plusDays(31))) {
            throw new IllegalArgumentException("El rango maximo de la agenda es de 31 dias.");
        }
        return citaRepository.findByFechaHoraBetweenOrderByFechaHora(
                        desde.atStartOfDay(), hasta.atTime(LocalTime.MAX))
                .stream()
                .filter(c -> medicoId == null || c.getMedico().getId().equals(medicoId))
                .filter(c -> estado == null || c.getEstado() == estado)
                .map(CitaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CitaResponse obtener(Long id) {
        return CitaResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        return citaRepository.findAll().stream().map(CitaResponse::de).toList();
    }

    public long getAnticipacionHoras() {
        return anticipacionHoras;
    }

    /** CU-04: el paciente solo cancela o reprograma con la anticipacion minima; recepcion atiende los casos especiales. */
    private void validarAnticipacion(Cita cita, String accion) {
        if (cita.getFechaHora().isBefore(LocalDateTime.now().plusHours(anticipacionHoras))) {
            throw new IllegalStateException("Solo puede " + accion + " con al menos " + anticipacionHoras
                    + " horas de anticipacion. Para casos especiales comuniquese con recepcion.");
        }
    }

    private Cita buscar(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("La cita no existe."));
    }

    /** El turno debe caer en la grilla de 30 minutos y dentro de un bloque de atencion del medico. */
    private void validarHorarioDeAtencion(Long medicoId, LocalDateTime fechaHora) {
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.getMinute() % MINUTOS_POR_CITA != 0 || hora.getSecond() != 0) {
            throw new IllegalArgumentException("Los turnos son de 30 minutos (en punto o y media).");
        }
        List<HorarioAtencion> bloques =
                horarioRepository.findByMedicoIdAndDiaSemanaOrderByHoraInicio(medicoId, fechaHora.getDayOfWeek());
        boolean atiende = bloques.stream().anyMatch(b -> b.contiene(hora));
        if (!atiende) {
            throw new IllegalArgumentException("El medico no atiende en ese dia y horario.");
        }
    }
}

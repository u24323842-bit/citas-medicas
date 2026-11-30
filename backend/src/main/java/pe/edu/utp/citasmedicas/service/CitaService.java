package pe.edu.utp.citasmedicas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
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
 */
@Service
@Transactional
public class CitaService {

    private static final LocalTime HORA_INICIO = LocalTime.of(8, 0);
    private static final LocalTime HORA_FIN = LocalTime.of(20, 0);
    private static final int MINUTOS_POR_CITA = 30;

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public CitaService(CitaRepository citaRepository,
                       PacienteRepository pacienteRepository,
                       MedicoRepository medicoRepository) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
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
        if (!esHorarioDeAtencion(fechaHora)) {
            throw new IllegalArgumentException(
                    "El horario de atencion es de 08:00 a 20:00 en turnos de 30 minutos.");
        }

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
        return CitaResponse.de(citaRepository.save(cita));
    }

    /**
     * Devuelve los horarios libres de un medico en una fecha dada
     * (turnos de 30 minutos entre 08:00 y 20:00, sin contar las citas canceladas).
     */
    @Transactional(readOnly = true)
    public List<LocalDateTime> disponibilidad(Long medicoId, LocalDate fecha) {
        if (!medicoRepository.existsById(medicoId)) {
            throw new NoSuchElementException("El medico no existe.");
        }
        LocalDateTime desde = fecha.atTime(HORA_INICIO);
        LocalDateTime hasta = fecha.atTime(HORA_FIN);

        List<Cita> ocupadas =
                citaRepository.findByMedicoIdAndFechaHoraBetween(medicoId, desde, hasta);

        List<LocalDateTime> libres = new ArrayList<>();
        for (LocalDateTime h = desde; h.isBefore(hasta); h = h.plusMinutes(MINUTOS_POR_CITA)) {
            final LocalDateTime horario = h;
            boolean ocupado = ocupadas.stream()
                    .anyMatch(c -> c.getFechaHora().equals(horario)
                            && c.getEstado() != EstadoCita.CANCELADA);
            if (!ocupado && horario.isAfter(LocalDateTime.now())) {
                libres.add(horario);
            }
        }
        return libres;
    }

    public CitaResponse reprogramar(Long id, LocalDateTime nuevaFechaHora) {
        Cita cita = buscar(id);
        if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("Solo se reprograman citas reservadas o confirmadas.");
        }
        if (!esHorarioDeAtencion(nuevaFechaHora) || nuevaFechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El nuevo horario no es valido.");
        }
        Optional<Cita> ocupada = citaRepository.findByMedicoIdAndFechaHora(
                cita.getMedico().getId(), nuevaFechaHora);
        if (ocupada.isPresent() && ocupada.get().getEstado() != EstadoCita.CANCELADA) {
            throw new IllegalStateException("El nuevo horario ya esta ocupado.");
        }
        ocupada.ifPresent(citaRepository::delete);
        cita.setFechaHora(nuevaFechaHora);
        cita.setEstado(EstadoCita.RESERVADA);
        return CitaResponse.de(citaRepository.save(cita));
    }

    public void cancelar(Long id) {
        Cita cita = buscar(id);
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalStateException("Una cita atendida no se puede cancelar.");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        citaRepository.save(cita);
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
        return citaRepository.findByFechaHoraBetweenOrderByFechaHora(
                        fecha.atStartOfDay(), fecha.atTime(LocalTime.MAX))
                .stream().map(CitaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CitaResponse obtener(Long id) {
        return CitaResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        return citaRepository.findAll().stream().map(CitaResponse::de).toList();
    }

    private Cita buscar(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("La cita no existe."));
    }

    private boolean esHorarioDeAtencion(LocalDateTime fechaHora) {
        LocalTime hora = fechaHora.toLocalTime();
        boolean enTurno = hora.getMinute() % MINUTOS_POR_CITA == 0 && hora.getSecond() == 0;
        return enTurno && !hora.isBefore(HORA_INICIO) && hora.isBefore(HORA_FIN);
    }
}

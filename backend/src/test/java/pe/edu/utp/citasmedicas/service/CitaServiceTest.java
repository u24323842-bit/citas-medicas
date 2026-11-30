package pe.edu.utp.citasmedicas.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.HorarioAtencionRepository;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la regla de negocio central: un medico no puede tener
 * dos citas en el mismo horario. Corren sobre H2 (perfil dev) con los
 * datos iniciales de data.sql, sin necesidad de un servidor PostgreSQL.
 */
@SpringBootTest
@ActiveProfiles("dev")
class CitaServiceTest {

    @Autowired
    private CitaService citaService;
    @Autowired
    private PacienteRepository pacienteRepository;
    @Autowired
    private MedicoRepository medicoRepository;
    @Autowired
    private CitaRepository citaRepository;
    @Autowired
    private HorarioAtencionRepository horarioRepository;
    @Autowired
    private NotificacionService notificacionService;

    private CitaRequest peticion(LocalDateTime fechaHora) {
        CitaRequest r = new CitaRequest();
        r.setPacienteId(pacienteRepository.findByDni("12345678").orElseThrow().getId());
        r.setMedicoId(medicoRepository.findAll().get(0).getId());
        r.setFechaHora(fechaHora);
        r.setMotivo("Control");
        return r;
    }

    /** Primer dia habil (lunes a viernes) a partir de dentro de 7 dias: el medico 1 atiende L-V de 08:00 a 14:00. */
    private static LocalDate proximoDiaHabil() {
        LocalDate d = LocalDate.now().plusDays(7);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d;
    }

    private LocalDateTime proximoTurno(int horas) {
        return proximoDiaHabil().atTime(LocalTime.of(horas, 0));
    }

    @Test
    void reservaUnaCitaYLaDevuelveConNombres() {
        CitaResponse cita = citaService.reservar(peticion(proximoTurno(9)));

        assertNotNull(cita.getId());
        assertEquals(EstadoCita.RESERVADA, cita.getEstado());
        assertEquals("Juan Perez Gomez", cita.getPacienteNombre());
        assertFalse(cita.getMedicoNombre().isBlank());
        assertFalse(cita.getEspecialidad().isBlank());
    }

    @Test
    void rechazaDosCitasDelMismoMedicoALaMismaHora() {
        citaService.reservar(peticion(proximoTurno(10)));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> citaService.reservar(peticion(proximoTurno(10))));
        assertTrue(e.getMessage().contains("ya tiene una cita"));
    }

    @Test
    void elTurnoReservadoDesapareceDeLaDisponibilidad() {
        CitaRequest r = peticion(proximoTurno(11));
        LocalDate fecha = r.getFechaHora().toLocalDate();

        List<LocalDateTime> antes = citaService.disponibilidad(r.getMedicoId(), fecha);
        citaService.reservar(r);
        List<LocalDateTime> despues = citaService.disponibilidad(r.getMedicoId(), fecha);

        assertTrue(antes.contains(r.getFechaHora()));
        assertFalse(despues.contains(r.getFechaHora()));
        assertEquals(antes.size() - 1, despues.size());
    }

    @Test
    void unTurnoCanceladoSePuedeVolverAReservar() {
        CitaRequest r = peticion(proximoTurno(12));
        CitaResponse primera = citaService.reservar(r);
        citaService.cancelar(primera.getId());

        CitaResponse segunda = citaService.reservar(r);

        assertEquals(EstadoCita.RESERVADA, segunda.getEstado());
        assertEquals(primera.getId(), segunda.getId(), "reutiliza la fila cancelada");
    }

    @Test
    void rechazaHorariosFueraDeAtencionYFechasPasadas() {
        LocalDate habil = proximoDiaHabil();
        // fuera del bloque de atencion (08:00-14:00): la tarde y la noche
        assertThrows(IllegalArgumentException.class, () -> citaService.reservar(peticion(habil.atTime(14, 0))));
        assertThrows(IllegalArgumentException.class, () -> citaService.reservar(peticion(habil.atTime(21, 0))));
        // fuera de la grilla de 30 minutos
        assertThrows(IllegalArgumentException.class, () -> citaService.reservar(peticion(habil.atTime(9, 15))));
        // fecha pasada
        assertThrows(IllegalArgumentException.class,
                () -> citaService.reservar(peticion(LocalDate.now().minusDays(1).atTime(9, 0))));
        // un domingo el medico no atiende: sin turnos y sin reserva posible
        LocalDate domingo = habil.with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.SUNDAY));
        assertTrue(citaService.disponibilidad(peticion(habil.atTime(9, 0)).getMedicoId(), domingo).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> citaService.reservar(peticion(domingo.atTime(9, 0))));
    }

    @Test
    void elPacienteSoloCancelaOReprogramaConLaAnticipacionMinima() {
        // servicio con una anticipacion imposible de cumplir (un anio) para probar la regla sin depender de la hora actual
        CitaService estricto = new CitaService(citaRepository, pacienteRepository, medicoRepository,
                horarioRepository, notificacionService, 24L * 365);
        CitaResponse cita = estricto.reservar(peticion(proximoTurno(8)));
        LocalDateTime otroTurno = proximoDiaHabil().plusWeeks(1).atTime(8, 30);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> estricto.cancelar(cita.getId(), true));
        assertTrue(e.getMessage().contains("anticipacion"));
        assertThrows(IllegalStateException.class, () -> estricto.reprogramar(cita.getId(), otroTurno, true));

        // recepcion (sin exigir anticipacion) si puede
        assertEquals(otroTurno, estricto.reprogramar(cita.getId(), otroTurno, false).getFechaHora());
        estricto.cancelar(cita.getId(), false);
        assertEquals(EstadoCita.CANCELADA, citaRepository.findById(cita.getId()).orElseThrow().getEstado());

        // con 4 horas de anticipacion (configuracion normal) el paciente puede, porque la cita es dentro de una semana
        CitaResponse otra = citaService.reservar(peticion(proximoTurno(9).plusMinutes(30)));
        citaService.cancelar(otra.getId(), true);
        assertEquals(4, citaService.getAnticipacionHoras());
    }

    @Test
    void recepcionConfirmaYMarcaComoAtendida() {
        CitaResponse cita = citaService.reservar(peticion(proximoTurno(13)));

        assertEquals(EstadoCita.CONFIRMADA,
                citaService.cambiarEstado(cita.getId(), EstadoCita.CONFIRMADA).getEstado());
        assertEquals(EstadoCita.ATENDIDA,
                citaService.cambiarEstado(cita.getId(), EstadoCita.ATENDIDA).getEstado());
        assertThrows(IllegalStateException.class, () -> citaService.cancelar(cita.getId()));
    }
}

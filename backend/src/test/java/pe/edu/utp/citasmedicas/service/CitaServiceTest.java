package pe.edu.utp.citasmedicas.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.utp.citasmedicas.dto.CitaRequest;
import pe.edu.utp.citasmedicas.dto.CitaResponse;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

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

    private CitaRequest peticion(LocalDateTime fechaHora) {
        CitaRequest r = new CitaRequest();
        r.setPacienteId(pacienteRepository.findByDni("12345678").orElseThrow().getId());
        r.setMedicoId(medicoRepository.findAll().get(0).getId());
        r.setFechaHora(fechaHora);
        r.setMotivo("Control");
        return r;
    }

    private LocalDateTime proximoTurno(int horas) {
        return LocalDate.now().plusDays(7).atTime(LocalTime.of(horas, 0));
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
        assertThrows(IllegalArgumentException.class,
                () -> citaService.reservar(peticion(LocalDate.now().plusDays(7).atTime(21, 0))));
        assertThrows(IllegalArgumentException.class,
                () -> citaService.reservar(peticion(LocalDate.now().plusDays(7).atTime(9, 15))));
        assertThrows(IllegalArgumentException.class,
                () -> citaService.reservar(peticion(LocalDate.now().minusDays(1).atTime(9, 0))));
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

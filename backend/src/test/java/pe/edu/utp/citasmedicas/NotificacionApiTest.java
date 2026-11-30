package pe.edu.utp.citasmedicas;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.service.NotificacionService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CU-07 Emitir notificacion por correo: cada reserva, reprogramacion y
 * cancelacion deja un correo registrado para el paciente; el recordatorio
 * de 24 h se emite una sola vez por cita; el registro es del personal.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class NotificacionApiTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private NotificacionService notificacionService;
    @Autowired
    private CitaRepository citaRepository;
    @Autowired
    private PacienteRepository pacienteRepository;
    @Autowired
    private MedicoRepository medicoRepository;

    private String login(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void cadaMovimientoDeLaCitaDejaUnCorreoRegistradoParaElPaciente() throws Exception {
        String paciente = login("12345678", "paciente123");
        String recepcion = login("recepcion", "recepcion123");
        LocalDate dia = LocalDate.now().plusDays(35);
        while (dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1);
        }
        String reserva = "{\"pacienteId\":1,\"medicoId\":1,\"fechaHora\":\"" + dia + "T12:00:00\",\"motivo\":\"Notificaciones\"}";
        int id = JsonPath.read(mvc.perform(post("/api/citas").header("Authorization", paciente).contentType(JSON).content(reserva))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(put("/api/citas/" + id).header("Authorization", paciente).param("fechaHora", dia + "T12:30:00"))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/citas/" + id).header("Authorization", paciente))
                .andExpect(status().isNoContent());

        // el paciente ve los tres correos de su cita, registrados (sin servidor SMTP en pruebas)
        mvc.perform(get("/api/notificaciones/cita/" + id).header("Authorization", paciente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].tipo", containsInAnyOrder("CONFIRMACION", "REPROGRAMACION", "CANCELACION")))
                .andExpect(jsonPath("$[*].destinatario", everyItem(is("juan.perez@example.com"))))
                .andExpect(jsonPath("$[*].estado", everyItem(is("REGISTRADA"))))
                .andExpect(jsonPath("$[?(@.tipo=='CONFIRMACION')].cuerpo", hasItem(containsString("Hora: 12:00"))));

        // el registro general es del personal; un paciente no entra
        mvc.perform(get("/api/notificaciones").header("Authorization", paciente)).andExpect(status().isForbidden());
        mvc.perform(get("/api/notificaciones").header("Authorization", recepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].citaId", hasItem(id)));
        mvc.perform(get("/api/notificaciones/estado").header("Authorization", recepcion))
                .andExpect(jsonPath("$.servidorDeCorreo", is(false)));
    }

    @Test
    void elRecordatorioSeEmiteUnaSolaVezParaLasCitasDeLasProximas24Horas() throws Exception {
        // una cita dentro de 2 horas se inserta directo (fuera de horario de atencion no importa para el recordatorio)
        Cita cita = new Cita();
        cita.setPaciente(pacienteRepository.findByDni("12345678").orElseThrow());
        cita.setMedico(medicoRepository.findAll().get(0));
        cita.setFechaHora(LocalDateTime.now().plusHours(2).withSecond(0).withNano(0));
        cita.setEstado(EstadoCita.CONFIRMADA);
        cita = citaRepository.save(cita);
        // y otra dentro de 3 dias, que todavia no corresponde
        Cita lejana = new Cita();
        lejana.setPaciente(cita.getPaciente());
        lejana.setMedico(cita.getMedico());
        lejana.setFechaHora(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0));
        lejana.setEstado(EstadoCita.RESERVADA);
        lejana = citaRepository.save(lejana);

        int primera = notificacionService.enviarRecordatoriosPendientes();
        int segunda = notificacionService.enviarRecordatoriosPendientes();
        assertEquals(0, segunda, "no se repite el recordatorio");

        String recepcion = login("recepcion", "recepcion123");
        mvc.perform(get("/api/notificaciones/cita/" + cita.getId()).header("Authorization", recepcion))
                .andExpect(jsonPath("$[?(@.tipo=='RECORDATORIO')]", hasSize(1)))
                .andExpect(jsonPath("$[0].asunto", containsString("Recordatorio")));
        mvc.perform(get("/api/notificaciones/cita/" + lejana.getId()).header("Authorization", recepcion))
                .andExpect(jsonPath("$[?(@.tipo=='RECORDATORIO')]", hasSize(0)));
        org.junit.jupiter.api.Assertions.assertTrue(primera >= 1);

        // el personal tambien puede dispararlo a mano
        mvc.perform(post("/api/notificaciones/recordatorios").header("Authorization", recepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emitidos", is(0)));
    }
}

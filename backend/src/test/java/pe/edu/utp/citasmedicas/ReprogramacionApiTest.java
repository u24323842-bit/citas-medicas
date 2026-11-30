package pe.edu.utp.citasmedicas;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CU-04 Reprogramar o cancelar cita desde el portal: el paciente mueve su
 * cita a otro turno libre del mismo medico, consulta su comprobante y no
 * puede tocar las citas de otro paciente.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ReprogramacionApiTest {

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mvc;

    private String login(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void elPacienteReprogramaSuCitaYConsultaElComprobante() throws Exception {
        String paciente = login("12345678", "paciente123");
        LocalDate dia = LocalDate.now().plusDays(14);
        while (dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1);
        }
        String sesion = mvc.perform(get("/api/auth/yo").header("Authorization", paciente))
                .andReturn().getResponse().getContentAsString();
        int pacienteId = JsonPath.read(sesion, "$.pacienteId");

        // a las 10:00 el medico 2 (Torres Vega, 14:00-20:00) no atiende -> 400
        String manana = "{\"pacienteId\":" + pacienteId + ",\"medicoId\":2,\"fechaHora\":\"" + dia + "T10:00:00\"}";
        mvc.perform(post("/api/citas").header("Authorization", paciente).contentType(JSON).content(manana))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("no atiende")));

        String tarde = "{\"pacienteId\":" + pacienteId + ",\"medicoId\":2,\"fechaHora\":\"" + dia + "T16:00:00\",\"motivo\":\"Control\"}";
        String cuerpo = mvc.perform(post("/api/citas").header("Authorization", paciente).contentType(JSON).content(tarde))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(cuerpo, "$.id");

        // comprobante
        mvc.perform(get("/api/citas/" + id).header("Authorization", paciente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pacienteNombre", is("Juan Pérez Gómez")))
                .andExpect(jsonPath("$.medicoNombre", is("María Torres Vega")))
                .andExpect(jsonPath("$.motivo", is("Control")));

        // reprograma a las 17:30 del mismo dia
        mvc.perform(put("/api/citas/" + id).header("Authorization", paciente).param("fechaHora", dia + "T17:30:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaHora", startsWith(dia + "T17:30")))
                .andExpect(jsonPath("$.estado", is("RESERVADA")));

        // el turno de las 16:00 vuelve a estar libre y el de 17:30 no
        String libres = mvc.perform(get("/api/citas/disponibilidad").header("Authorization", paciente)
                        .param("medicoId", "2").param("fecha", dia.toString()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(libres.contains(dia + "T16:00"));
        assertFalse(libres.contains(dia + "T17:30"));

        // otro paciente no ve ni mueve esta cita
        String registro = "{\"dni\":\"70000002\",\"nombres\":\"Luis\",\"apellidos\":\"Rojas\",\"correo\":\"luis@example.com\",\"clave\":\"secreta2\"}";
        String otro = "Bearer " + JsonPath.read(
                mvc.perform(post("/api/auth/registro").contentType(JSON).content(registro))
                        .andReturn().getResponse().getContentAsString(), "$.token");
        mvc.perform(get("/api/citas/" + id).header("Authorization", otro)).andExpect(status().isForbidden());
        mvc.perform(put("/api/citas/" + id).header("Authorization", otro).param("fechaHora", dia + "T18:00:00"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/citas/" + id).header("Authorization", otro)).andExpect(status().isForbidden());

        // recepcion si puede cancelarla
        mvc.perform(delete("/api/citas/" + id).header("Authorization", login("recepcion", "recepcion123")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/citas/" + id).header("Authorization", paciente))
                .andExpect(jsonPath("$.estado", is("CANCELADA")));
    }
}

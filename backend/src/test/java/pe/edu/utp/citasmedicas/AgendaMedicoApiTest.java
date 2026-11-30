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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CU-05 para el Medico: ve solo su agenda (del dia o de un rango), aunque
 * pida la de otro medico, y solo marca como atendidas sus propias citas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AgendaMedicoApiTest {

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
    void elMedicoSoloVeYAtiendeSusPropiasCitas() throws Exception {
        String recepcion = login("recepcion", "recepcion123");
        LocalDate lunes = LocalDate.now().plusDays(28);
        while (lunes.getDayOfWeek() != DayOfWeek.MONDAY) {
            lunes = lunes.plusDays(1);
        }
        // recepcion reserva para el paciente 1 con Ramos Diaz (medico 1, manana) y con Torres Vega (medico 2, tarde)
        String c1 = "{\"pacienteId\":1,\"medicoId\":1,\"fechaHora\":\"" + lunes + "T11:00:00\"}";
        String c2 = "{\"pacienteId\":1,\"medicoId\":2,\"fechaHora\":\"" + lunes.plusDays(2) + "T18:00:00\"}";
        int idRamos = JsonPath.read(mvc.perform(post("/api/citas").header("Authorization", recepcion).contentType(JSON).content(c1))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        int idTorres = JsonPath.read(mvc.perform(post("/api/citas").header("Authorization", recepcion).contentType(JSON).content(c2))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");

        String ramos = login("40123456", "medico123");
        // agenda del dia: solo la suya, aunque pida la de otro medico
        mvc.perform(get("/api/citas").header("Authorization", ramos).param("fecha", lunes.toString()).param("medicoId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].medicoId", everyItem(is(1))))
                .andExpect(jsonPath("$[*].id", hasItem(idRamos)));
        // agenda de la semana
        mvc.perform(get("/api/citas").header("Authorization", ramos)
                        .param("fecha", lunes.toString()).param("hasta", lunes.plusDays(6).toString()))
                .andExpect(jsonPath("$[*].id", hasItem(idRamos)))
                .andExpect(jsonPath("$[*].id", not(hasItem(idTorres))));
        // rango invalido
        mvc.perform(get("/api/citas").header("Authorization", ramos)
                        .param("fecha", lunes.toString()).param("hasta", lunes.minusDays(1).toString()))
                .andExpect(status().isBadRequest());

        // atiende la suya; la de otro medico no
        mvc.perform(put("/api/citas/" + idRamos + "/estado").header("Authorization", ramos).param("valor", "ATENDIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("ATENDIDA")));
        mvc.perform(put("/api/citas/" + idTorres + "/estado").header("Authorization", ramos).param("valor", "ATENDIDA"))
                .andExpect(status().isForbidden());

        // el medico no entra a ventanilla ni cancela citas
        mvc.perform(get("/api/pacientes").header("Authorization", ramos)).andExpect(status().isForbidden());
    }
}

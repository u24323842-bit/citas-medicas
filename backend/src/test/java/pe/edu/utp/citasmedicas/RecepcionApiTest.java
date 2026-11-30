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
 * Panel de recepcion (CU-01 a CU-05 para el Recepcionista): registra la
 * ficha de un paciente en ventanilla, reserva a su nombre, filtra la agenda
 * del dia por medico y estado, y el paciente luego crea su cuenta sobre esa
 * misma ficha y ve su cita.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class RecepcionApiTest {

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
    void recepcionAtiendeEnVentanillaYElPacienteLuegoCreaSuCuenta() throws Exception {
        String recepcion = login("recepcion", "recepcion123");
        LocalDate dia = LocalDate.now().plusDays(21);
        while (dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1);
        }

        // ficha en ventanilla (sin cuenta)
        String ficha = "{\"dni\":\"71000001\",\"nombres\":\"Pedro\",\"apellidos\":\"Salas Vera\",\"telefono\":\"955555555\",\"correo\":\"pedro@example.com\"}";
        String cuerpo = mvc.perform(post("/api/pacientes").header("Authorization", recepcion).contentType(JSON).content(ficha))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int pacienteId = JsonPath.read(cuerpo, "$.id");

        // reserva a su nombre con el medico 3 (Paredes Soto, 08:00-13:00) y otra con el 4 (Mendoza Rios, 15:00-20:00)
        String c1 = "{\"pacienteId\":" + pacienteId + ",\"medicoId\":3,\"fechaHora\":\"" + dia + "T09:00:00\",\"motivo\":\"Ventanilla\"}";
        String c2 = "{\"pacienteId\":" + pacienteId + ",\"medicoId\":4,\"fechaHora\":\"" + dia + "T16:00:00\"}";
        int id1 = JsonPath.read(mvc.perform(post("/api/citas").header("Authorization", recepcion).contentType(JSON).content(c1))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/citas").header("Authorization", recepcion).contentType(JSON).content(c2))
                .andExpect(status().isCreated());

        // agenda del dia completa y filtrada
        mvc.perform(get("/api/citas").header("Authorization", recepcion).param("fecha", dia.toString()))
                .andExpect(jsonPath("$[*].pacienteDni", hasItems("71000001")));
        mvc.perform(get("/api/citas").header("Authorization", recepcion).param("fecha", dia.toString()).param("medicoId", "3"))
                .andExpect(jsonPath("$[*].medicoId", everyItem(is(3))))
                .andExpect(jsonPath("$[*].pacienteDni", hasItem("71000001")));
        mvc.perform(put("/api/citas/" + id1 + "/estado").header("Authorization", recepcion).param("valor", "CONFIRMADA"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/citas").header("Authorization", recepcion).param("fecha", dia.toString()).param("estado", "CONFIRMADA"))
                .andExpect(jsonPath("$[*].id", hasItem(id1)))
                .andExpect(jsonPath("$[*].estado", everyItem(is("CONFIRMADA"))));

        // el paciente crea su cuenta sobre la ficha ya existente y ve sus citas
        String registro = "{\"dni\":\"71000001\",\"nombres\":\"Pedro\",\"apellidos\":\"Salas Vera\",\"correo\":\"pedro@example.com\",\"clave\":\"secreta3\"}";
        String sesion = mvc.perform(post("/api/auth/registro").contentType(JSON).content(registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pacienteId", is(pacienteId)))
                .andReturn().getResponse().getContentAsString();
        String paciente = "Bearer " + JsonPath.read(sesion, "$.token");
        mvc.perform(get("/api/citas").header("Authorization", paciente).param("dni", "71000001"))
                .andExpect(jsonPath("$", hasSize(2)));

        // una segunda cuenta para el mismo DNI no se permite
        mvc.perform(post("/api/auth/registro").contentType(JSON).content(registro))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("ya tiene una cuenta")));
    }
}

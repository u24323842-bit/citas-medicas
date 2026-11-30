package pe.edu.utp.citasmedicas;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de la API REST de punta a punta (sin servidor externo):
 * catalogo, registro de paciente, validaciones y respuesta de salud.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class CitasMedicasApiTest {

    @Autowired
    private MockMvc mvc;

    private String token(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void elCatalogoEsPublicoYTraeLasCuatroEspecialidadesConSusMedicos() throws Exception {
        mvc.perform(get("/api/especialidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].nombre", hasItems("Medicina general", "Pediatria", "Ginecologia", "Odontologia")));

        mvc.perform(get("/api/medicos").param("especialidadId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void recepcionRegistraUnPacienteEnVentanillaYRechazaElDniRepetido() throws Exception {
        String recepcion = token("recepcion", "recepcion123");
        String nuevo = """
                {"dni":"87654321","nombres":"Ana","apellidos":"Lopez","telefono":"912345678","correo":"ana@example.com"}
                """;
        mvc.perform(post("/api/pacientes").header("Authorization", recepcion)
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()));

        mvc.perform(post("/api/pacientes").header("Authorization", recepcion)
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("ya esta registrado")));

        mvc.perform(get("/api/pacientes/87654321").header("Authorization", recepcion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres", is("Ana")));

        mvc.perform(get("/api/pacientes/00000000").header("Authorization", recepcion))
                .andExpect(status().isNotFound());
    }

    @Test
    void validaLosCamposDeLaReserva() throws Exception {
        mvc.perform(post("/api/citas").header("Authorization", token("12345678", "paciente123"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("obligatori")));
    }

    @Test
    void laDisponibilidadDevuelveTurnosDeTreintaMinutos() throws Exception {
        String fecha = java.time.LocalDate.now().plusDays(10).toString();
        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", token("12345678", "paciente123"))
                        .param("medicoId", "1").param("fecha", fecha))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(24)))
                .andExpect(jsonPath("$[0]", startsWith(fecha + "T08:00")));
    }

    @Test
    void elEndpointDeSaludResponde() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }
}

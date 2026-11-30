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
    void elCatalogoEsPublicoYTraeLasEspecialidadesConSusMedicos() throws Exception {
        mvc.perform(get("/api/especialidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(12)))
                .andExpect(jsonPath("$[*].nombre", hasItems("Medicina general", "Pediatría", "Ginecología", "Odontología",
                        "Cardiología", "Dermatología", "Traumatología", "Psicología")));

        mvc.perform(get("/api/medicos").param("especialidadId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].especialidad.nombre", everyItem(is("Medicina general"))));

        mvc.perform(get("/api/medicos"))
                .andExpect(jsonPath("$", hasSize(26)));
    }

    @Test
    void recepcionRegistraUnPacienteEnVentanillaYRechazaElDniRepetido() throws Exception {
        String recepcion = token("recepcion", "recepcion123");
        String nuevo = """
                {"dni":"87654321","nombres":"Ana","apellidos":"López","teléfono":"912345678","correo":"ana@example.com"}
                """;
        mvc.perform(post("/api/pacientes").header("Authorization", recepcion)
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()));

        mvc.perform(post("/api/pacientes").header("Authorization", recepcion)
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("ya está registrado")));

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
    void laDisponibilidadDevuelveTurnosDeTreintaMinutosSegunElHorarioDelMedico() throws Exception {
        // el medico 1 atiende de lunes a viernes de 08:00 a 14:00: 12 turnos de 30 minutos
        java.time.LocalDate habil = java.time.LocalDate.now().plusDays(10);
        while (habil.getDayOfWeek().getValue() > 5) {
            habil = habil.plusDays(1);
        }
        String fecha = habil.toString();
        String paciente = token("12345678", "paciente123");
        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", paciente)
                        .param("medicoId", "1").param("fecha", fecha))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(12)))
                .andExpect(jsonPath("$[0]", startsWith(fecha + "T08:00")))
                .andExpect(jsonPath("$[11]", startsWith(fecha + "T13:30")));

        String domingo = habil.with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.SUNDAY)).toString();
        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", paciente)
                        .param("medicoId", "1").param("fecha", domingo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void elEndpointDeSaludResponde() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }
}

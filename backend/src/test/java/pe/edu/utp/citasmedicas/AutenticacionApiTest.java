package pe.edu.utp.citasmedicas;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CU-01 Registrarse e iniciar sesion, y control de acceso por roles:
 * sin token no se entra, cada rol solo llega a lo suyo y un paciente
 * no puede ver ni tocar las citas de otro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AutenticacionApiTest {

    @Autowired
    private MockMvc mvc;

    private String login(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"" + usuario + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void sinTokenLaApiRespondeNoAutorizado() throws Exception {
        mvc.perform(get("/api/citas").param("fecha", LocalDate.now().toString()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsString("iniciar sesión")));

        mvc.perform(get("/api/pacientes").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elLoginDevuelveElTokenYLosDatosDelRol() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"12345678\",\"clave\":\"paciente123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.rol", is("PACIENTE")))
                .andExpect(jsonPath("$.dni", is("12345678")))
                .andExpect(jsonPath("$.pacienteId", notNullValue()))
                .andExpect(jsonPath("$.nombre", is("Juan Pérez Gómez")));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"12345678\",\"clave\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsString("incorrectos")));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"40123456\",\"clave\":\"medico123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("MEDICO")))
                .andExpect(jsonPath("$.medicoId", is(1)));
    }

    @Test
    void unPacienteSeRegistraYQuedaConSesionIniciada() throws Exception {
        String registro = """
                {"dni":"70000001","nombres":"Rosa","apellidos":"Quispe Mamani","teléfono":"999888777",
                 "correo":"rosa@example.com","clave":"secreta1"}
                """;
        String cuerpo = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol", is("PACIENTE")))
                .andExpect(jsonPath("$.usuario", is("70000001")))
                .andReturn().getResponse().getContentAsString();

        String token = "Bearer " + JsonPath.read(cuerpo, "$.token");
        mvc.perform(get("/api/auth/yo").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Rosa Quispe Mamani")));

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"123\",\"nombres\":\"\",\"apellidos\":\"X\",\"correo\":\"no\",\"clave\":\"1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("DNI")));
    }

    @Test
    void cadaRolSoloAccedeALoSuyo() throws Exception {
        String paciente = login("12345678", "paciente123");
        String recepcion = login("recepcion", "recepcion123");
        String fecha = LocalDate.now().toString();

        // la agenda del dia y el padron de pacientes son del personal
        mvc.perform(get("/api/citas").param("fecha", fecha).header("Authorization", paciente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/pacientes").header("Authorization", paciente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/citas").param("fecha", fecha).header("Authorization", recepcion))
                .andExpect(status().isOk());

        // un paciente no consulta las citas ni la ficha de otro paciente
        mvc.perform(get("/api/citas").param("dni", "99999999").header("Authorization", paciente))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje", containsString("propios")));
        mvc.perform(get("/api/pacientes/99999999").header("Authorization", paciente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/citas").param("dni", "12345678").header("Authorization", paciente))
                .andExpect(status().isOk());

        // ni reserva a nombre de otro
        String ajena = "{\"pacienteId\":999,\"medicoId\":1,\"fechaHora\":\""
                + LocalDate.now().plusDays(5) + "T09:00:00\"}";
        mvc.perform(post("/api/citas").contentType(MediaType.APPLICATION_JSON).content(ajena)
                        .header("Authorization", paciente))
                .andExpect(status().isForbidden());

        // y solo el personal cambia el estado de una cita
        mvc.perform(put("/api/citas/1/estado").param("valor", "CONFIRMADA").header("Authorization", paciente))
                .andExpect(status().isForbidden());
    }
}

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
import java.time.temporal.TemporalAdjusters;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CU-08 Gestionar medicos y horarios (Administrador de TI): catalogo de
 * especialidades, medicos con su cuenta de acceso, bloques de atencion que
 * gobiernan la disponibilidad, y cuentas del personal.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AdministracionApiTest {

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
    void soloElAdministradorMantieneElCatalogo() throws Exception {
        String recepcion = login("recepcion", "recepcion123");
        String especialidad = "{\"nombre\":\"Traumatologia\"}";
        mvc.perform(post("/api/especialidades").header("Authorization", recepcion).contentType(JSON).content(especialidad))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("Authorization", recepcion))
                .andExpect(status().isForbidden());
    }

    @Test
    void elAdministradorCreaEditaYEliminaEspecialidades() throws Exception {
        String admin = login("admin", "admin123");
        String cuerpo = mvc.perform(post("/api/especialidades").header("Authorization", admin).contentType(JSON)
                        .content("{\"nombre\":\"Reumatologia\",\"descripcion\":\"Articulaciones\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Reumatologia")))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(cuerpo, "$.id");

        mvc.perform(post("/api/especialidades").header("Authorization", admin).contentType(JSON)
                        .content("{\"nombre\":\"reumatologia\"}"))
                .andExpect(status().isConflict());

        mvc.perform(put("/api/especialidades/" + id).header("Authorization", admin).contentType(JSON)
                        .content("{\"nombre\":\"Reumatologia clinica\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Reumatologia clinica")));

        // una especialidad con medicos no se elimina
        mvc.perform(delete("/api/especialidades/1").header("Authorization", admin))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("medicos asignados")));

        mvc.perform(delete("/api/especialidades/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
    }

    @Test
    void elAdministradorCreaUnMedicoConSuCuentaYSusHorariosGobiernanLaDisponibilidad() throws Exception {
        String admin = login("admin", "admin123");
        String medico = """
                {"dni":"50000001","nombres":"Tania","apellidos":"Ochoa Lima","colegiatura":"CMP 099001",
                 "especialidadId":1,"clave":"clave123"}
                """;
        String cuerpo = mvc.perform(post("/api/medicos").header("Authorization", admin).contentType(JSON).content(medico))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.especialidad.id", is(1)))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(cuerpo, "$.id");

        // la cuenta del medico queda creada con su DNI
        String cuentaMedico = login("50000001", "clave123");
        mvc.perform(get("/api/auth/yo").header("Authorization", cuentaMedico))
                .andExpect(jsonPath("$.rol", is("MEDICO")))
                .andExpect(jsonPath("$.medicoId", is(id)));

        // sin horarios no hay turnos
        LocalDate miercoles = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).plusWeeks(1);
        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", admin)
                        .param("medicoId", String.valueOf(id)).param("fecha", miercoles.toString()))
                .andExpect(jsonPath("$", hasSize(0)));

        // el administrador define miercoles de 10:00 a 12:00
        mvc.perform(put("/api/medicos/" + id + "/horarios").header("Authorization", admin).contentType(JSON)
                        .content("[{\"diaSemana\":\"WEDNESDAY\",\"horaInicio\":\"10:00\",\"horaFin\":\"12:00\"}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/medicos/" + id + "/horarios").header("Authorization", cuentaMedico))
                .andExpect(jsonPath("$[0].diaSemana", is("WEDNESDAY")))
                .andExpect(jsonPath("$[0].horaInicio", is("10:00:00")));

        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", admin)
                        .param("medicoId", String.valueOf(id)).param("fecha", miercoles.toString()))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0]", startsWith(miercoles + "T10:00")));
        mvc.perform(get("/api/citas/disponibilidad").header("Authorization", admin)
                        .param("medicoId", String.valueOf(id)).param("fecha", miercoles.plusDays(1).toString()))
                .andExpect(jsonPath("$", hasSize(0)));

        // bloques superpuestos o mal formados se rechazan
        mvc.perform(put("/api/medicos/" + id + "/horarios").header("Authorization", admin).contentType(JSON)
                        .content("[{\"diaSemana\":\"MONDAY\",\"horaInicio\":\"08:00\",\"horaFin\":\"12:00\"},"
                                + "{\"diaSemana\":\"MONDAY\",\"horaInicio\":\"11:00\",\"horaFin\":\"14:00\"}]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("superponen")));
        mvc.perform(put("/api/medicos/" + id + "/horarios").header("Authorization", admin).contentType(JSON)
                        .content("[{\"diaSemana\":\"MONDAY\",\"horaInicio\":\"08:10\",\"horaFin\":\"12:00\"}]"))
                .andExpect(status().isBadRequest());

        // baja del medico sin citas: desaparece con su cuenta
        mvc.perform(delete("/api/medicos/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"usuario\":\"50000001\",\"clave\":\"clave123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elAdministradorGestionaLasCuentasDelPersonal() throws Exception {
        String admin = login("admin", "admin123");
        mvc.perform(get("/api/usuarios").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].usuario", hasItems("admin", "recepcion", "12345678")))
                .andExpect(jsonPath("$[*].clave").doesNotExist());

        String cuerpo = mvc.perform(post("/api/usuarios").header("Authorization", admin).contentType(JSON)
                        .content("{\"usuario\":\"caja\",\"nombre\":\"Caja Vitalis\",\"rol\":\"RECEPCIONISTA\",\"clave\":\"caja123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activo", is(true)))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(cuerpo, "$.id");
        login("caja", "caja123");

        // no se crean medicos ni pacientes por aqui
        mvc.perform(post("/api/usuarios").header("Authorization", admin).contentType(JSON)
                        .content("{\"usuario\":\"otro\",\"nombre\":\"Otro\",\"rol\":\"MEDICO\",\"clave\":\"otro123\"}"))
                .andExpect(status().isBadRequest());

        // desactivar la cuenta impide el ingreso
        mvc.perform(put("/api/usuarios/" + id).header("Authorization", admin).contentType(JSON)
                        .content("{\"usuario\":\"caja\",\"nombre\":\"Caja Vitalis\",\"activo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo", is(false)));
        mvc.perform(post("/api/auth/login").contentType(JSON).content("{\"usuario\":\"caja\",\"clave\":\"caja123\"}"))
                .andExpect(status().isUnauthorized());

        // el administrador no se desactiva a si mismo
        String lista = mvc.perform(get("/api/usuarios").header("Authorization", admin))
                .andReturn().getResponse().getContentAsString();
        java.util.List<Integer> ids = JsonPath.read(lista, "$[?(@.usuario=='admin')].id");
        mvc.perform(put("/api/usuarios/" + ids.get(0)).header("Authorization", admin).contentType(JSON)
                        .content("{\"usuario\":\"admin\",\"nombre\":\"Administrador TI\",\"activo\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("propia cuenta")));
    }
}

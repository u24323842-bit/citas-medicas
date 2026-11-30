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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Modulo de reportes: totales por estado, por especialidad, por medico y
 * por dia en un periodo, tasa de cancelacion, pacientes nuevos y CSV.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ReporteApiTest {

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
    void elReporteResumeLasCitasDelPeriodoYExportaElDetalle() throws Exception {
        String recepcion = login("recepcion", "recepcion123");
        // un periodo lejano y vacio: tres citas con medicos distintos, una atendida y una cancelada
        LocalDate dia = LocalDate.now().plusDays(60);
        while (dia.getDayOfWeek() != DayOfWeek.TUESDAY) {
            dia = dia.plusDays(1);
        }
        LocalDate desde = dia.minusDays(1);
        LocalDate hasta = dia.plusDays(1);
        int id1 = reservar(recepcion, 1, dia + "T09:00:00");          // Medicina general, Ramos
        int id2 = reservar(recepcion, 3, dia + "T10:00:00");          // Pediatria, Paredes
        reservar(recepcion, 4, dia.plusDays(1) + "T16:00:00");        // Pediatria, Mendoza
        mvc.perform(put("/api/citas/" + id1 + "/estado").header("Authorization", recepcion).param("valor", "CONFIRMADA"));
        mvc.perform(put("/api/citas/" + id1 + "/estado").header("Authorization", recepcion).param("valor", "ATENDIDA"))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/citas/" + id2).header("Authorization", recepcion)).andExpect(status().isNoContent());

        // paciente nuevo registrado hoy: no cuenta en el periodo lejano, si en el de hoy
        mvc.perform(post("/api/auth/registro").contentType(JSON)
                .content("{\"dni\":\"72000001\",\"nombres\":\"Nuevo\",\"apellidos\":\"Paciente\",\"correo\":\"nuevo@example.com\",\"clave\":\"secreta4\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/reportes").header("Authorization", recepcion)
                        .param("desde", desde.toString()).param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCitas", is(3)))
                .andExpect(jsonPath("$.atendidas", is(1)))
                .andExpect(jsonPath("$.canceladas", is(1)))
                .andExpect(jsonPath("$.reservadas", is(1)))
                .andExpect(jsonPath("$.tasaCancelacion", is(33.3)))
                .andExpect(jsonPath("$.tasaAtencion", is(33.3)))
                .andExpect(jsonPath("$.pacientesNuevos", is(0)))
                .andExpect(jsonPath("$.porEspecialidad[0].nombre", is("Pediatría")))
                .andExpect(jsonPath("$.porEspecialidad[0].total", is(2)))
                .andExpect(jsonPath("$.porEspecialidad[0].canceladas", is(1)))
                .andExpect(jsonPath("$.porMedico[*].nombre", hasItems("Carlos Ramos Díaz", "Lucía Paredes Soto", "Jorge Mendoza Ríos")))
                .andExpect(jsonPath("$.porMedico[?(@.nombre=='Carlos Ramos Díaz')].atendidas", contains(1)))
                .andExpect(jsonPath("$.porDia", hasSize(2)))
                .andExpect(jsonPath("$.porDia[0].fecha", is(dia.toString())))
                .andExpect(jsonPath("$.porDia[0].total", is(2)));

        mvc.perform(get("/api/reportes").header("Authorization", recepcion)
                        .param("desde", LocalDate.now().toString()).param("hasta", LocalDate.now().toString()))
                .andExpect(jsonPath("$.pacientesNuevos", greaterThanOrEqualTo(1)));

        // rango invalido y acceso
        mvc.perform(get("/api/reportes").header("Authorization", recepcion)
                        .param("desde", hasta.toString()).param("hasta", desde.toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/reportes").header("Authorization", login("12345678", "paciente123"))
                        .param("desde", desde.toString()).param("hasta", hasta.toString()))
                .andExpect(status().isForbidden());

        // CSV con cabecera y una linea por cita
        String csv = mvc.perform(get("/api/reportes/citas.csv").header("Authorization", recepcion)
                        .param("desde", desde.toString()).param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("citas_" + desde)))
                .andReturn().getResponse().getContentAsString();
        assertTrue(csv.contains("Código;Fecha;Hora;Paciente;DNI;Especialidad;Médico;Estado;Motivo"));
        assertTrue(csv.lines().count() == 4, "cabecera + 3 citas");
        assertTrue(csv.contains("ATENDIDA") && csv.contains("CANCELADA"));
    }

    private int reservar(String token, int medicoId, String fechaHora) throws Exception {
        String cuerpo = "{\"pacienteId\":1,\"medicoId\":" + medicoId + ",\"fechaHora\":\"" + fechaHora + "\",\"motivo\":\"Reporte\"}";
        return JsonPath.read(mvc.perform(post("/api/citas").header("Authorization", token).contentType(JSON).content(cuerpo))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}

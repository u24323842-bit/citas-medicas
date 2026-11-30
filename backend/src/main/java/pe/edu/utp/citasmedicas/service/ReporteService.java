package pe.edu.utp.citasmedicas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.ReporteResponse;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

/**
 * Modulo de reportes (Tabla 3 del APF2): citas por especialidad, por medico,
 * por estado y por dia en un periodo, tasa de cancelacion y pacientes
 * nuevos, mas la exportacion del detalle a CSV.
 */
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private static final int MAX_DIAS = 366;

    private final CitaRepository citas;
    private final PacienteRepository pacientes;

    public ReporteService(CitaRepository citas, PacienteRepository pacientes) {
        this.citas = citas;
        this.pacientes = pacientes;
    }

    public ReporteResponse generar(LocalDate desde, LocalDate hasta) {
        validar(desde, hasta);
        List<Cita> lista = citasDelPeriodo(desde, hasta);
        long total = lista.size();
        long reservadas = contar(lista, EstadoCita.RESERVADA);
        long confirmadas = contar(lista, EstadoCita.CONFIRMADA);
        long atendidas = contar(lista, EstadoCita.ATENDIDA);
        long canceladas = contar(lista, EstadoCita.CANCELADA);
        long nuevos = pacientes.countByRegistradoEnBetween(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));

        return new ReporteResponse(desde, hasta, total, reservadas, confirmadas, atendidas, canceladas,
                porcentaje(canceladas, total), porcentaje(atendidas, total), nuevos,
                agrupar(lista, c -> c.getMedico().getEspecialidad().getNombre(), c -> ""),
                agrupar(lista, c -> c.getMedico().getNombres() + " " + c.getMedico().getApellidos(),
                        c -> c.getMedico().getEspecialidad().getNombre()),
                porDia(lista));
    }

    /** Detalle de las citas del periodo en CSV (separador ";", apto para Excel en espanol). */
    public String csv(LocalDate desde, LocalDate hasta) {
        validar(desde, hasta);
        DateTimeFormatter fecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter hora = DateTimeFormatter.ofPattern("HH:mm");
        StringBuilder sb = new StringBuilder("﻿");
        sb.append("Código;Fecha;Hora;Paciente;DNI;Especialidad;Médico;Estado;Motivo\n");
        for (Cita c : citasDelPeriodo(desde, hasta)) {
            sb.append(String.format("%06d", c.getId())).append(';')
              .append(c.getFechaHora().format(fecha)).append(';')
              .append(c.getFechaHora().format(hora)).append(';')
              .append(limpiar(c.getPaciente().getNombres() + " " + c.getPaciente().getApellidos())).append(';')
              .append(c.getPaciente().getDni()).append(';')
              .append(limpiar(c.getMedico().getEspecialidad().getNombre())).append(';')
              .append(limpiar(c.getMedico().getNombres() + " " + c.getMedico().getApellidos())).append(';')
              .append(c.getEstado()).append(';')
              .append(limpiar(c.getMotivo() == null ? "" : c.getMotivo())).append('\n');
        }
        return sb.toString();
    }

    private List<Cita> citasDelPeriodo(LocalDate desde, LocalDate hasta) {
        return citas.findByFechaHoraBetweenOrderByFechaHora(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
    }

    private void validar(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha final debe ser igual o posterior a la inicial.");
        }
        if (hasta.isAfter(desde.plusDays(MAX_DIAS))) {
            throw new IllegalArgumentException("El período máximo del reporte es de un año.");
        }
    }

    private static long contar(List<Cita> lista, EstadoCita estado) {
        return lista.stream().filter(c -> c.getEstado() == estado).count();
    }

    private static double porcentaje(long parte, long total) {
        return total == 0 ? 0 : Math.round(parte * 1000.0 / total) / 10.0;
    }

    private static List<ReporteResponse.Fila> agrupar(List<Cita> lista, Function<Cita, String> clave,
                                                      Function<Cita, String> detalle) {
        Map<String, List<Cita>> grupos = new TreeMap<>();
        for (Cita c : lista) {
            grupos.computeIfAbsent(clave.apply(c), k -> new ArrayList<>()).add(c);
        }
        List<ReporteResponse.Fila> filas = new ArrayList<>();
        for (Map.Entry<String, List<Cita>> e : grupos.entrySet()) {
            filas.add(new ReporteResponse.Fila(e.getKey(), detalle.apply(e.getValue().get(0)),
                    e.getValue().size(), contar(e.getValue(), EstadoCita.ATENDIDA), contar(e.getValue(), EstadoCita.CANCELADA)));
        }
        filas.sort(Comparator.comparingLong(ReporteResponse.Fila::total).reversed().thenComparing(ReporteResponse.Fila::nombre));
        return filas;
    }

    private static List<ReporteResponse.FilaDia> porDia(List<Cita> lista) {
        Map<LocalDate, List<Cita>> grupos = new TreeMap<>();
        for (Cita c : lista) {
            grupos.computeIfAbsent(c.getFechaHora().toLocalDate(), k -> new ArrayList<>()).add(c);
        }
        List<ReporteResponse.FilaDia> filas = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Cita>> e : grupos.entrySet()) {
            filas.add(new ReporteResponse.FilaDia(e.getKey(), e.getValue().size(), contar(e.getValue(), EstadoCita.CANCELADA)));
        }
        return filas;
    }

    private static String limpiar(String texto) {
        return texto.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
    }
}

package pe.edu.utp.citasmedicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    Optional<Cita> findByMedicoIdAndFechaHora(Long medicoId, LocalDateTime fechaHora);

    List<Cita> findByMedicoIdAndFechaHoraBetween(Long medicoId,
                                                 LocalDateTime desde,
                                                 LocalDateTime hasta);

    List<Cita> findByPacienteDniOrderByFechaHoraDesc(String dni);

    List<Cita> findByFechaHoraBetweenOrderByFechaHora(LocalDateTime desde, LocalDateTime hasta);

    boolean existsByMedicoId(Long medicoId);

    List<Cita> findByEstadoInAndFechaHoraBetween(java.util.Collection<EstadoCita> estados,
                                                 LocalDateTime desde,
                                                 LocalDateTime hasta);
}

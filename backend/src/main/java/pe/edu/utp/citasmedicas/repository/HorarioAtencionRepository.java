package pe.edu.utp.citasmedicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.citasmedicas.model.HorarioAtencion;

import java.time.DayOfWeek;
import java.util.List;

public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencion, Long> {

    List<HorarioAtencion> findByMedicoIdOrderByDiaSemanaAscHoraInicioAsc(Long medicoId);

    List<HorarioAtencion> findByMedicoIdAndDiaSemanaOrderByHoraInicio(Long medicoId, DayOfWeek diaSemana);

    void deleteByMedicoId(Long medicoId);

    List<HorarioAtencion> findAllByOrderByMedicoIdAscDiaSemanaAscHoraInicioAsc();
}

package pe.edu.utp.citasmedicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.citasmedicas.model.Notificacion;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    boolean existsByCitaIdAndTipo(Long citaId, Notificacion.Tipo tipo);

    List<Notificacion> findByCreadaEnBetweenOrderByCreadaEnDesc(LocalDateTime desde, LocalDateTime hasta);

    List<Notificacion> findByCitaIdOrderByCreadaEnDesc(Long citaId);

    List<Notificacion> findTop100ByOrderByCreadaEnDesc();
}

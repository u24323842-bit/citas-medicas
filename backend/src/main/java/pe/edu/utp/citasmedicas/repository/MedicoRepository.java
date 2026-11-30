package pe.edu.utp.citasmedicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.citasmedicas.model.Medico;

import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findByEspecialidadIdOrderByApellidos(Long especialidadId);

    List<Medico> findAllByOrderByApellidos();

    Optional<Medico> findByDni(String dni);

    Optional<Medico> findByColegiatura(String colegiatura);

    boolean existsByEspecialidadId(Long especialidadId);
}

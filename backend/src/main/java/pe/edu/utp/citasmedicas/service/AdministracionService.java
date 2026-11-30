package pe.edu.utp.citasmedicas.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.*;
import pe.edu.utp.citasmedicas.model.*;
import pe.edu.utp.citasmedicas.repository.*;
import pe.edu.utp.citasmedicas.security.SesionActual;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Caso de uso CU-08 (Administrador de TI): mantenimiento del catalogo de
 * especialidades y medicos, de los horarios de atencion de cada medico y
 * de las cuentas del personal.
 */
@Service
@Transactional
public class AdministracionService {

    public static final String CLAVE_INICIAL_MEDICO = "medico123";
    private static final int MINUTOS_POR_CITA = 30;

    private final EspecialidadRepository especialidades;
    private final MedicoRepository medicos;
    private final HorarioAtencionRepository horarios;
    private final CitaRepository citas;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final SesionActual sesionActual;

    public AdministracionService(EspecialidadRepository especialidades, MedicoRepository medicos,
                                 HorarioAtencionRepository horarios, CitaRepository citas,
                                 UsuarioRepository usuarios, PasswordEncoder encoder, SesionActual sesionActual) {
        this.especialidades = especialidades;
        this.medicos = medicos;
        this.horarios = horarios;
        this.citas = citas;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.sesionActual = sesionActual;
    }

    // ---------- Especialidades ----------

    public Especialidad crearEspecialidad(EspecialidadRequest datos) {
        especialidades.findByNombreIgnoreCase(datos.getNombre().trim()).ifPresent(e -> {
            throw new IllegalStateException("Ya existe la especialidad " + e.getNombre() + ".");
        });
        Especialidad e = new Especialidad();
        return especialidades.save(copiar(datos, e));
    }

    public Especialidad editarEspecialidad(Long id, EspecialidadRequest datos) {
        Especialidad e = buscarEspecialidad(id);
        especialidades.findByNombreIgnoreCase(datos.getNombre().trim())
                .filter(otra -> !Objects.equals(otra.getId(), id))
                .ifPresent(otra -> {
                    throw new IllegalStateException("Ya existe la especialidad " + otra.getNombre() + ".");
                });
        return especialidades.save(copiar(datos, e));
    }

    public void eliminarEspecialidad(Long id) {
        Especialidad e = buscarEspecialidad(id);
        if (medicos.existsByEspecialidadId(id)) {
            throw new IllegalStateException("La especialidad tiene médicos asignados; reasignelos antes de eliminarla.");
        }
        especialidades.delete(e);
    }

    private Especialidad copiar(EspecialidadRequest datos, Especialidad e) {
        e.setNombre(datos.getNombre().trim());
        e.setDescripcion(datos.getDescripcion() == null || datos.getDescripcion().isBlank()
                ? null : datos.getDescripcion().trim());
        return e;
    }

    private Especialidad buscarEspecialidad(Long id) {
        return especialidades.findById(id)
                .orElseThrow(() -> new NoSuchElementException("La especialidad no existe."));
    }

    // ---------- Medicos ----------

    @Transactional(readOnly = true)
    public Medico medico(Long id) {
        return medicos.findById(id).orElseThrow(() -> new NoSuchElementException("El médico no existe."));
    }

    /** Crea el medico y su cuenta de acceso (usuario = DNI). */
    public Medico crearMedico(MedicoRequest datos) {
        medicos.findByDni(datos.getDni()).ifPresent(m -> {
            throw new IllegalStateException("Ya existe un médico con DNI " + m.getDni() + ".");
        });
        medicos.findByColegiatura(datos.getColegiatura().trim()).ifPresent(m -> {
            throw new IllegalStateException("La colegiatura " + m.getColegiatura() + " ya está registrada.");
        });
        if (usuarios.findByUsuario(datos.getDni()).isPresent()) {
            throw new IllegalStateException("Ya existe una cuenta con el usuario " + datos.getDni() + ".");
        }
        Medico m = medicos.save(copiar(datos, new Medico()));

        Usuario u = new Usuario();
        u.setUsuario(m.getDni());
        u.setClave(encoder.encode(datos.getClave() == null || datos.getClave().isBlank()
                ? CLAVE_INICIAL_MEDICO : datos.getClave()));
        u.setRol(Rol.MEDICO);
        u.setNombre(m.getNombres() + " " + m.getApellidos());
        u.setMedico(m);
        usuarios.save(u);
        return m;
    }

    public Medico editarMedico(Long id, MedicoRequest datos) {
        Medico m = medico(id);
        medicos.findByDni(datos.getDni()).filter(otro -> !Objects.equals(otro.getId(), id)).ifPresent(otro -> {
            throw new IllegalStateException("Ya existe un médico con DNI " + otro.getDni() + ".");
        });
        medicos.findByColegiatura(datos.getColegiatura().trim())
                .filter(otro -> !Objects.equals(otro.getId(), id)).ifPresent(otro -> {
                    throw new IllegalStateException("La colegiatura " + otro.getColegiatura() + " ya está registrada.");
                });
        m = medicos.save(copiar(datos, m));
        // la cuenta sigue al medico: mismo usuario (DNI) y nombre actualizado
        for (Usuario u : usuarios.findAll()) {
            if (u.getMedico() != null && Objects.equals(u.getMedico().getId(), id)) {
                u.setUsuario(m.getDni());
                u.setNombre(m.getNombres() + " " + m.getApellidos());
                if (datos.getClave() != null && !datos.getClave().isBlank()) {
                    u.setClave(encoder.encode(datos.getClave()));
                }
                usuarios.save(u);
            }
        }
        return m;
    }

    public void eliminarMedico(Long id) {
        Medico m = medico(id);
        if (citas.existsByMedicoId(id)) {
            throw new IllegalStateException("El médico tiene citas registradas; no se puede eliminar.");
        }
        usuarios.findAll().stream()
                .filter(u -> u.getMedico() != null && Objects.equals(u.getMedico().getId(), id))
                .forEach(usuarios::delete);
        horarios.deleteByMedicoId(id);
        medicos.delete(m);
    }

    private Medico copiar(MedicoRequest datos, Medico m) {
        m.setDni(datos.getDni());
        m.setNombres(datos.getNombres().trim());
        m.setApellidos(datos.getApellidos().trim());
        m.setColegiatura(datos.getColegiatura().trim());
        m.setEspecialidad(buscarEspecialidad(datos.getEspecialidadId()));
        return m;
    }

    // ---------- Horarios de atencion ----------

    @Transactional(readOnly = true)
    public List<HorarioAtencion> horariosDe(Long medicoId) {
        medico(medicoId);
        return horarios.findByMedicoIdOrderByDiaSemanaAscHoraInicioAsc(medicoId);
    }

    /** Bloques de atención de todos los médicos (panel de médicos). */
    @Transactional(readOnly = true)
    public List<HorarioResumen> todosLosHorarios() {
        return horarios.findAllByOrderByMedicoIdAscDiaSemanaAscHoraInicioAsc().stream().map(HorarioResumen::de).toList();
    }

    /** Reemplaza todos los bloques de atencion del medico por los enviados. */
    public List<HorarioAtencion> definirHorarios(Long medicoId, List<HorarioRequest> bloques) {
        Medico m = medico(medicoId);
        List<HorarioAtencion> nuevos = new ArrayList<>();
        for (HorarioRequest b : bloques) {
            if (!b.getHoraInicio().isBefore(b.getHoraFin())) {
                throw new IllegalArgumentException("La hora de inicio debe ser menor que la de fin.");
            }
            if (b.getHoraInicio().getMinute() % MINUTOS_POR_CITA != 0 || b.getHoraFin().getMinute() % MINUTOS_POR_CITA != 0) {
                throw new IllegalArgumentException("Las horas deben estar en punto o y media (turnos de 30 minutos).");
            }
            for (HorarioAtencion otro : nuevos) {
                if (otro.getDiaSemana() == b.getDiaSemana()
                        && b.getHoraInicio().isBefore(otro.getHoraFin())
                        && otro.getHoraInicio().isBefore(b.getHoraFin())) {
                    throw new IllegalArgumentException("Hay bloques que se superponen el mismo día.");
                }
            }
            HorarioAtencion h = new HorarioAtencion();
            h.setMedico(m);
            h.setDiaSemana(b.getDiaSemana());
            h.setHoraInicio(b.getHoraInicio());
            h.setHoraFin(b.getHoraFin());
            nuevos.add(h);
        }
        horarios.deleteByMedicoId(medicoId);
        horarios.flush();
        return horarios.saveAll(nuevos);
    }

    // ---------- Cuentas del personal ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> usuarios() {
        return usuarios.findAll().stream()
                .sorted((a, b) -> a.getRol() != b.getRol()
                        ? a.getRol().compareTo(b.getRol())
                        : a.getUsuario().compareTo(b.getUsuario()))
                .map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse crearUsuario(UsuarioRequest datos) {
        if (datos.getRol() != Rol.RECEPCIONISTA && datos.getRol() != Rol.ADMIN) {
            throw new IllegalArgumentException(
                    "Desde aquí solo se crean cuentas de recepción o administración; los médicos se crean en Médicos y los pacientes se registran solos.");
        }
        if (datos.getClave() == null || datos.getClave().isBlank()) {
            throw new IllegalArgumentException("La contraseña inicial es obligatoria.");
        }
        if (usuarios.findByUsuario(datos.getUsuario()).isPresent()) {
            throw new IllegalStateException("Ya existe el usuario " + datos.getUsuario() + ".");
        }
        Usuario u = new Usuario();
        u.setUsuario(datos.getUsuario());
        u.setNombre(datos.getNombre().trim());
        u.setRol(datos.getRol());
        u.setClave(encoder.encode(datos.getClave()));
        u.setActivo(datos.getActivo() == null || datos.getActivo());
        return UsuarioResponse.de(usuarios.save(u));
    }

    /** Edita nombre, estado y, si se envia, la contrasena. El usuario y el rol no cambian. */
    public UsuarioResponse editarUsuario(Long id, UsuarioRequest datos) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoSuchElementException("El usuario no existe."));
        boolean esElMismo = sesionActual.actual() != null && Objects.equals(sesionActual.actual().id(), id);
        if (datos.getActivo() != null && !datos.getActivo() && esElMismo) {
            throw new IllegalArgumentException("No puede desactivar su propia cuenta.");
        }
        u.setNombre(datos.getNombre().trim());
        if (datos.getActivo() != null) {
            u.setActivo(datos.getActivo());
        }
        if (datos.getClave() != null && !datos.getClave().isBlank()) {
            u.setClave(encoder.encode(datos.getClave()));
        }
        return UsuarioResponse.de(usuarios.save(u));
    }
}

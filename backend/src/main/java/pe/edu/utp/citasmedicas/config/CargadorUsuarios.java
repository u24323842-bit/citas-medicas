package pe.edu.utp.citasmedicas.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.model.Rol;
import pe.edu.utp.citasmedicas.model.Usuario;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.repository.UsuarioRepository;

/**
 * Crea las cuentas iniciales si no existen (se ejecuta despues de data.sql):
 *
 *   admin / [ADMIN_PASSWORD, por defecto admin123]   rol ADMIN
 *   recepcion, recepcion2, recepcion3 / recepcion123  rol RECEPCIONISTA (tres cuentas de ventanilla)
 *   DNI del medico / medico123                       rol MEDICO (uno por medico del catalogo)
 *   12345678 / paciente123                           rol PACIENTE (paciente de prueba)
 *
 * Las contrasenas se guardan cifradas con BCrypt. En produccion el
 * administrador debe cambiarlas desde el modulo de usuarios.
 */
@Component
public class CargadorUsuarios implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CargadorUsuarios.class);

    private final UsuarioRepository usuarios;
    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final PasswordEncoder encoder;
    private final String claveAdmin;

    public CargadorUsuarios(UsuarioRepository usuarios, PacienteRepository pacientes,
                            MedicoRepository medicos, PasswordEncoder encoder,
                            @Value("${app.admin.clave-inicial}") String claveAdmin) {
        this.usuarios = usuarios;
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.encoder = encoder;
        this.claveAdmin = claveAdmin;
    }

    @Override
    public void run(ApplicationArguments args) {
        crearSiFalta("admin", claveAdmin, Rol.ADMIN, "Administrador TI", null, null);
        crearSiFalta("recepcion", "recepcion123", Rol.RECEPCIONISTA, "Recepción Ventanilla 1", null, null);
        crearSiFalta("recepcion2", "recepcion123", Rol.RECEPCIONISTA, "Recepción Ventanilla 2", null, null);
        crearSiFalta("recepcion3", "recepcion123", Rol.RECEPCIONISTA, "Recepción Turno Tarde", null, null);

        pacientes.findByDni("12345678").ifPresent(p ->
                crearSiFalta(p.getDni(), "paciente123", Rol.PACIENTE,
                        p.getNombres() + " " + p.getApellidos(), p, null));

        for (Medico m : medicos.findAll()) {
            if (!usuarios.existsByMedicoId(m.getId())) {
                crearSiFalta(m.getDni(), "medico123", Rol.MEDICO,
                        m.getNombres() + " " + m.getApellidos(), null, m);
            }
        }
    }

    private void crearSiFalta(String usuario, String clave, Rol rol, String nombre,
                              Paciente paciente, Medico medico) {
        if (usuarios.findByUsuario(usuario).isPresent()) {
            return;
        }
        Usuario u = new Usuario();
        u.setUsuario(usuario);
        u.setClave(encoder.encode(clave));
        u.setRol(rol);
        u.setNombre(nombre);
        u.setPaciente(paciente);
        u.setMedico(medico);
        usuarios.save(u);
        log.info("Usuario inicial creado: {} ({})", usuario, rol);
    }
}

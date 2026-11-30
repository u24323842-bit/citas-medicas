package pe.edu.utp.citasmedicas.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.citasmedicas.dto.LoginRequest;
import pe.edu.utp.citasmedicas.dto.RegistroRequest;
import pe.edu.utp.citasmedicas.dto.SesionResponse;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.model.Rol;
import pe.edu.utp.citasmedicas.model.Usuario;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.repository.UsuarioRepository;
import pe.edu.utp.citasmedicas.security.JwtService;
import pe.edu.utp.citasmedicas.security.UsuarioAutenticado;

/**
 * Caso de uso CU-01: registro e inicio de sesion. El paciente crea su cuenta
 * desde el portal usando su DNI como nombre de usuario; el personal de la
 * clinica recibe su cuenta del administrador.
 */
@Service
@Transactional
public class AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AutenticacionService(UsuarioRepository usuarioRepository,
                                PacienteRepository pacienteRepository,
                                PasswordEncoder passwordEncoder,
                                JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public SesionResponse login(LoginRequest datos) {
        Usuario u = usuarioRepository.findByUsuario(datos.getUsuario().trim())
                .filter(Usuario::isActivo)
                .filter(x -> passwordEncoder.matches(datos.getClave(), x.getClave()))
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos."));
        return sesion(u);
    }

    /**
     * Crea la cuenta del paciente. Si recepcion ya registro su ficha en
     * ventanilla (sin cuenta), la cuenta se enlaza a esa ficha y se
     * actualizan sus datos de contacto.
     */
    public SesionResponse registrarPaciente(RegistroRequest datos) {
        if (usuarioRepository.findByUsuario(datos.getDni()).isPresent()) {
            throw new IllegalStateException("El DNI " + datos.getDni() + " ya tiene una cuenta. Inicie sesión.");
        }
        Paciente p = pacienteRepository.findByDni(datos.getDni()).orElseGet(Paciente::new);
        p.setDni(datos.getDni());
        p.setNombres(datos.getNombres().trim());
        p.setApellidos(datos.getApellidos().trim());
        p.setTelefono(datos.getTelefono());
        p.setCorreo(datos.getCorreo().trim());
        p = pacienteRepository.save(p);

        Usuario u = new Usuario();
        u.setUsuario(p.getDni());
        u.setClave(passwordEncoder.encode(datos.getClave()));
        u.setRol(Rol.PACIENTE);
        u.setNombre(p.getNombres() + " " + p.getApellidos());
        u.setPaciente(p);
        return sesion(usuarioRepository.save(u));
    }

    /** Datos de la sesion vigente, para que el portal los refresque al recargar. */
    @Transactional(readOnly = true)
    public SesionResponse sesionDe(UsuarioAutenticado actual) {
        Usuario u = usuarioRepository.findById(actual.id())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new BadCredentialsException("La sesión ya no es válida."));
        return sesion(u);
    }

    private SesionResponse sesion(Usuario u) {
        return new SesionResponse(
                jwtService.generar(u),
                u.getUsuario(),
                u.getNombre(),
                u.getRol(),
                u.getPaciente() != null ? u.getPaciente().getId() : null,
                u.getPaciente() != null ? u.getPaciente().getDni() : null,
                u.getMedico() != null ? u.getMedico().getId() : null);
    }
}

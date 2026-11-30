package pe.edu.utp.citasmedicas.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pe.edu.utp.citasmedicas.model.Rol;

import java.util.Objects;

/**
 * Acceso al usuario autenticado y reglas de propiedad: un paciente solo
 * puede ver y operar sus propios datos; el personal de la clinica puede
 * operar sobre cualquier paciente.
 */
@Component
public class SesionActual {

    public UsuarioAutenticado actual() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.getPrincipal() instanceof UsuarioAutenticado u ? u : null;
    }

    public boolean esMedico() {
        UsuarioAutenticado u = actual();
        return u != null && u.rol() == Rol.MEDICO;
    }

    public boolean esPaciente() {
        UsuarioAutenticado u = actual();
        return u != null && u.rol() == Rol.PACIENTE;
    }

    /** Un PACIENTE solo puede operar sobre su propia ficha; los demas roles, sobre cualquiera. */
    public void exigirPaciente(Long pacienteId) {
        UsuarioAutenticado u = actual();
        if (u != null && u.rol() == Rol.PACIENTE && !Objects.equals(u.pacienteId(), pacienteId)) {
            throw new AccessDeniedException("Solo puede operar sobre sus propias citas.");
        }
    }

    public void exigirPacienteConDni(String dni) {
        UsuarioAutenticado u = actual();
        if (u != null && u.rol() == Rol.PACIENTE && !Objects.equals(u.dni(), dni)) {
            throw new AccessDeniedException("Solo puede consultar sus propios datos.");
        }
    }

    /** Operaciones reservadas al personal de la clinica (recepcion, medicos y administracion). */
    public void exigirPersonal() {
        if (esPaciente()) {
            throw new AccessDeniedException("Operacion reservada al personal de la clinica.");
        }
    }
}

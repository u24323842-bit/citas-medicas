package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciales de inicio de sesion: usuario (o DNI para pacientes y medicos) y contrasena. */
public class LoginRequest {

    @NotBlank(message = "El usuario es obligatorio.")
    private String usuario;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String clave;

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}

package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.utp.citasmedicas.model.Rol;

/**
 * Alta o edicion de una cuenta del personal (recepcionista o administrador).
 * En la edicion, "clave" es opcional: solo se cambia si se envia.
 */
public class UsuarioRequest {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Pattern(regexp = "[a-z0-9._-]{3,60}", message = "El usuario solo admite minúsculas, numeros, punto, guión y guión bajo (3 a 60).")
    private String usuario;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 160)
    private String nombre;

    private Rol rol;

    @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres.")
    private String clave;

    private Boolean activo;

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}

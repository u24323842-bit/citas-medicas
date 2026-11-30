package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos con los que un paciente crea su propia cuenta desde el portal (CU-01). */
public class RegistroRequest {

    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 digitos.")
    private String dni;

    @NotBlank(message = "Los nombres son obligatorios.")
    @Size(max = 80)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(max = 80)
    private String apellidos;

    @Pattern(regexp = "\\d{9}", message = "El telefono debe tener 9 digitos.")
    private String telefono;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no es valido.")
    @Size(max = 120)
    private String correo;

    @NotBlank(message = "La contrasena es obligatoria.")
    @Size(min = 6, max = 60, message = "La contrasena debe tener entre 6 y 60 caracteres.")
    private String clave;

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}

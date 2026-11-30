package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Alta o edicion de un medico (modulo de administracion, CU-08).
 * Al crearlo se genera su cuenta de acceso con el DNI como usuario.
 */
public class MedicoRequest {

    @Pattern(regexp = "\\d{8}", message = "El DNI del médico debe tener 8 dígitos.")
    private String dni;

    @NotBlank(message = "Los nombres del médico son obligatorios.")
    @Size(max = 80)
    private String nombres;

    @NotBlank(message = "Los apellidos del médico son obligatorios.")
    @Size(max = 80)
    private String apellidos;

    @NotBlank(message = "La colegiatura es obligatoria.")
    @Size(max = 20)
    private String colegiatura;

    @NotNull(message = "La especialidad es obligatoria.")
    private Long especialidadId;

    /** Contrasena inicial de la cuenta del medico; si no se envia, se usa "medico123". */
    @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres.")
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

    public String getColegiatura() {
        return colegiatura;
    }

    public void setColegiatura(String colegiatura) {
        this.colegiatura = colegiatura;
    }

    public Long getEspecialidadId() {
        return especialidadId;
    }

    public void setEspecialidadId(Long especialidadId) {
        this.especialidadId = especialidadId;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}

package pe.edu.utp.citasmedicas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

/**
 * Paciente registrado en el sistema. Es quien reserva la cita
 * desde el portal de autoservicio.
 */
@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 digitos.")
    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @NotBlank(message = "Los nombres son obligatorios.")
    @Column(nullable = false, length = 80)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Column(nullable = false, length = 80)
    private String apellidos;

    @Pattern(regexp = "\\d{9}", message = "El telefono debe tener 9 digitos.")
    @Column(length = 9)
    private String telefono;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no es valido.")
    @Column(nullable = false, length = 120)
    private String correo;

    /** Fecha de registro en el sistema (para el reporte de pacientes nuevos). */
    @Column(name = "registrado_en")
    private LocalDateTime registradoEn;

    @PrePersist
    void alRegistrar() {
        if (registradoEn == null) {
            registradoEn = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getRegistradoEn() {
        return registradoEn;
    }

    public void setRegistradoEn(LocalDateTime registradoEn) {
        this.registradoEn = registradoEn;
    }
}

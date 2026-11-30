package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta o edicion de una especialidad (modulo de administracion, CU-08). */
public class EspecialidadRequest {

    @NotBlank(message = "El nombre de la especialidad es obligatorio.")
    @Size(max = 60)
    private String nombre;

    @Size(max = 200)
    private String descripcion;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

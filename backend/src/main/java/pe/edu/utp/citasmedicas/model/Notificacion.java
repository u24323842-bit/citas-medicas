package pe.edu.utp.citasmedicas.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Correo generado por el sistema para una cita (CU-07): confirmacion,
 * reprogramacion, cancelacion o recordatorio. Queda registrado aunque no
 * haya servidor de correo configurado, para auditoria y demostracion.
 */
@Entity
@Table(name = "notificacion")
public class Notificacion {

    public enum Tipo { CONFIRMACION, REPROGRAMACION, CANCELACION, RECORDATORIO }

    public enum Estado { PENDIENTE, ENVIADA, FALLIDA, REGISTRADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Tipo tipo;

    @Column(nullable = false, length = 120)
    private String destinatario;

    @Column(nullable = false, length = 150)
    private String asunto;

    @Column(nullable = false, length = 2000)
    private String cuerpo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    @Column(name = "enviada_en")
    private LocalDateTime enviadaEn;

    @Column(length = 250)
    private String error;

    public Long getId() {
        return id;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public void setCuerpo(String cuerpo) {
        this.cuerpo = cuerpo;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }

    public LocalDateTime getEnviadaEn() {
        return enviadaEn;
    }

    public void setEnviadaEn(LocalDateTime enviadaEn) {
        this.enviadaEn = enviadaEn;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}

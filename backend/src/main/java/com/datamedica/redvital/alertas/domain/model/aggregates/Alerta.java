package com.datamedica.redvital.alertas.domain.model.aggregates;

import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.NivelCriticidad;
import com.datamedica.redvital.shared.domain.exceptions.ConflictoException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Aggregate Root del contexto Monitoreo y Alertas. */
@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "obra_id", nullable = false, length = 40)
    private String obraId;

    @Column(name = "hospital_id", nullable = false, length = 40)
    private String hospitalId;

    @Column(name = "hospital_nombre", nullable = false, length = 150)
    private String hospitalNombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoAlerta tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NivelCriticidad severidad;

    @Column(nullable = false)
    private double indice;

    @Column(nullable = false, length = 400)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoAlerta estado;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    @Column(name = "revisada_por", length = 120)
    private String revisadaPor;

    protected Alerta() {
    }

    public Alerta(String obraId, String hospitalId, String hospitalNombre, TipoAlerta tipo,
                  NivelCriticidad severidad, double indice, String mensaje) {
        this.obraId = obraId;
        this.hospitalId = hospitalId;
        this.hospitalNombre = hospitalNombre;
        this.tipo = tipo;
        this.severidad = severidad;
        this.indice = indice;
        this.mensaje = mensaje;
        this.estado = EstadoAlerta.PENDIENTE;
        this.fechaGeneracion = LocalDateTime.now();
    }

    public void marcarRevisada(String usuario) {
        if (estado == EstadoAlerta.REVISADA) {
            throw new ConflictoException("La alerta " + id + " ya fue revisada");
        }
        this.estado = EstadoAlerta.REVISADA;
        this.fechaRevision = LocalDateTime.now();
        this.revisadaPor = usuario;
    }

    public boolean estaPendiente() {
        return estado == EstadoAlerta.PENDIENTE;
    }

    public Long getId() { return id; }
    public String getObraId() { return obraId; }
    public String getHospitalId() { return hospitalId; }
    public String getHospitalNombre() { return hospitalNombre; }
    public TipoAlerta getTipo() { return tipo; }
    public NivelCriticidad getSeveridad() { return severidad; }
    public double getIndice() { return indice; }
    public String getMensaje() { return mensaje; }
    public EstadoAlerta getEstado() { return estado; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public String getRevisadaPor() { return revisadaPor; }
}

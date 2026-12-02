package com.datamedica.redvital.obras.domain.model.entities;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.TipoEtapa;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Etapa del expediente de trámites de una obra. */
@Entity
@Table(name = "etapas_tramite")
public class EtapaTramite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoEtapa tipo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(length = 120)
    private String responsable;

    @Column(length = 300)
    private String observacion;

    protected EtapaTramite() {
    }

    public EtapaTramite(Obra obra, TipoEtapa tipo, LocalDate fechaInicio, String responsable, String observacion) {
        this.obra = obra;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.responsable = responsable;
        this.observacion = observacion;
    }

    public boolean estaAbierta() {
        return fechaFin == null;
    }

    public void cerrar(LocalDate fecha) {
        this.fechaFin = fecha;
    }

    /** Días que la obra permanece (o permaneció) en esta etapa. */
    public long diasEnEtapa(LocalDate hoy) {
        LocalDate fin = fechaFin != null ? fechaFin : hoy;
        return Math.max(0, ChronoUnit.DAYS.between(fechaInicio, fin));
    }

    public Long getId() { return id; }
    public Obra getObra() { return obra; }
    public TipoEtapa getTipo() { return tipo; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getResponsable() { return responsable; }
    public String getObservacion() { return observacion; }
}

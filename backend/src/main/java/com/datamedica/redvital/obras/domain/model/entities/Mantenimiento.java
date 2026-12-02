package com.datamedica.redvital.obras.domain.model.entities;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.TipoMantenimiento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Acción de mantenimiento realizada sobre la infraestructura de la obra. */
@Entity
@Table(name = "mantenimientos")
public class Mantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMantenimiento tipo;

    @Column(nullable = false, length = 300)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(precision = 15, scale = 2)
    private BigDecimal costo;

    @Column(length = 120)
    private String responsable;

    protected Mantenimiento() {
    }

    public Mantenimiento(Obra obra, TipoMantenimiento tipo, String descripcion, LocalDate fecha,
                         BigDecimal costo, String responsable) {
        this.obra = obra;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.costo = costo;
        this.responsable = responsable;
    }

    public Long getId() { return id; }
    public Obra getObra() { return obra; }
    public TipoMantenimiento getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getCosto() { return costo; }
    public String getResponsable() { return responsable; }
}

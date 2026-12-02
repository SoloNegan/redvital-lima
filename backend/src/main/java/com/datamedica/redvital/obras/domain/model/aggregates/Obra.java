package com.datamedica.redvital.obras.domain.model.aggregates;

import com.datamedica.redvital.obras.domain.model.entities.EtapaTramite;
import com.datamedica.redvital.obras.domain.model.entities.Evidencia;
import com.datamedica.redvital.obras.domain.model.entities.Mantenimiento;
import com.datamedica.redvital.obras.domain.model.valueobjects.*;
import com.datamedica.redvital.obras.domain.services.ObservadorObra;
import com.datamedica.redvital.shared.domain.exceptions.ReglaNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Aggregate Root del contexto Gestión de Obras y Expedientes.
 * Es el "sujeto" del patrón Observer: notifica a sus observadores cuando
 * cambia su estado, su avance o su presupuesto.
 */
@Entity
@Table(name = "obras")
public class Obra {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, unique = true, length = 20)
    private String cui;

    @ManyToOne(optional = false)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoObra tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoObra estado;

    @Column(name = "avance_fisico", nullable = false)
    private int avanceFisico;

    @Column(name = "dias_retraso", nullable = false)
    private int diasRetraso;

    @Column(name = "fecha_fin_estimada")
    private LocalDate fechaFinEstimada;

    @Column(name = "fecha_fin_actualizada")
    private LocalDate fechaFinActualizada;

    @Embedded
    private Presupuesto presupuesto;

    @Embedded
    private EntidadResponsable entidadResponsable;

    @OneToMany(mappedBy = "obra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaInicio ASC, id ASC")
    private List<EtapaTramite> etapas = new ArrayList<>();

    @OneToMany(mappedBy = "obra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha DESC, id DESC")
    private List<Mantenimiento> mantenimientos = new ArrayList<>();

    @OneToMany(mappedBy = "obra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaCarga DESC, id DESC")
    private List<Evidencia> evidencias = new ArrayList<>();

    @Version
    private Long version;

    /** Observadores registrados en memoria (no se persisten). */
    @Transient
    private final List<ObservadorObra> observadores = new ArrayList<>();

    protected Obra() {
    }

    public Obra(String id, String cui, Hospital hospital, TipoObra tipo, LocalDate fechaFinEstimada,
                Presupuesto presupuesto, EntidadResponsable entidadResponsable) {
        if (cui == null || cui.isBlank()) {
            throw new ReglaNegocioException("El CUI de la obra es obligatorio");
        }
        this.id = id;
        this.cui = cui.trim().toUpperCase();
        this.hospital = hospital;
        this.tipo = tipo;
        this.estado = EstadoObra.EN_EJECUCION;
        this.fechaFinEstimada = fechaFinEstimada;
        this.fechaFinActualizada = fechaFinEstimada;
        this.presupuesto = presupuesto;
        this.entidadResponsable = entidadResponsable;
    }

    // ---------------------------------------------------------------- Observer

    public void suscribir(ObservadorObra observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void desuscribir(ObservadorObra observador) {
        observadores.remove(observador);
    }

    public void notificar(EstadoObra estadoAnterior) {
        for (ObservadorObra o : List.copyOf(observadores)) {
            o.actualizar(this, estadoAnterior);
        }
    }

    // ---------------------------------------------------------- Comportamiento

    /** Cambia el estado y notifica a los observadores (HU04). */
    public void cambiarEstado(EstadoObra nuevoEstado) {
        if (nuevoEstado == null) {
            throw new ReglaNegocioException("El nuevo estado es obligatorio");
        }
        if (this.estado == EstadoObra.CONCLUIDA) {
            throw new ReglaNegocioException("Una obra concluida no puede cambiar de estado");
        }
        EstadoObra anterior = this.estado;
        this.estado = nuevoEstado;
        notificar(anterior);
    }

    /** Actualiza el avance físico y el retraso frente al cronograma (HU08, HU09). */
    public void actualizarAvance(TipoObra tipo, int avanceFisico, int diasRetraso,
                                 LocalDate fechaFinEstimada, LocalDate fechaFinActualizada) {
        if (avanceFisico < 0 || avanceFisico > 100) {
            throw new ReglaNegocioException("El avance físico debe estar entre 0 y 100");
        }
        if (diasRetraso < 0) {
            throw new ReglaNegocioException("Los días de retraso no pueden ser negativos");
        }
        if (avanceFisico < this.avanceFisico) {
            throw new ReglaNegocioException("El avance físico no puede disminuir (actual: " + this.avanceFisico + "%)");
        }
        if (tipo != null) {
            this.tipo = tipo;
        }
        this.avanceFisico = avanceFisico;
        this.diasRetraso = diasRetraso;
        if (fechaFinEstimada != null) {
            this.fechaFinEstimada = fechaFinEstimada;
        }
        if (fechaFinActualizada != null) {
            this.fechaFinActualizada = fechaFinActualizada;
        }
        notificar(this.estado);
    }

    /** Registra el presupuesto asignado y ejecutado (HU06). */
    public void actualizarPresupuesto(BigDecimal montoAsignado, BigDecimal montoEjecutado) {
        this.presupuesto = new Presupuesto(montoAsignado, montoEjecutado);
        notificar(this.estado);
    }

    /** Registra o cambia la entidad responsable (HU07). */
    public void asignarEntidadResponsable(String contratista, String supervisor) {
        this.entidadResponsable = new EntidadResponsable(contratista, supervisor);
    }

    /** Avanza el expediente a una nueva etapa y cierra la anterior (HU05). */
    public EtapaTramite registrarEtapa(TipoEtapa tipoEtapa, LocalDate fechaInicio, String responsable, String observacion) {
        if (tipoEtapa == null || fechaInicio == null) {
            throw new ReglaNegocioException("El tipo de etapa y la fecha de inicio son obligatorios");
        }
        Optional<EtapaTramite> actual = etapaActual();
        if (actual.isPresent()) {
            EtapaTramite abierta = actual.get();
            if (fechaInicio.isBefore(abierta.getFechaInicio())) {
                throw new ReglaNegocioException("La nueva etapa no puede iniciar antes que la etapa actual ("
                        + abierta.getFechaInicio() + ")");
            }
            abierta.cerrar(fechaInicio);
        }
        EtapaTramite etapa = new EtapaTramite(this, tipoEtapa, fechaInicio, responsable, observacion);
        etapas.add(etapa);
        return etapa;
    }

    /** Registra una acción de mantenimiento (HU10). */
    public Mantenimiento registrarMantenimiento(TipoMantenimiento tipoMantenimiento, String descripcion,
                                               LocalDate fecha, BigDecimal costo, String responsable) {
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del mantenimiento no puede ser futura");
        }
        Mantenimiento m = new Mantenimiento(this, tipoMantenimiento, descripcion, fecha, costo, responsable);
        mantenimientos.add(0, m);
        return m;
    }

    /** Adjunta una evidencia del deterioro (HU11). */
    public Evidencia agregarEvidencia(String nombreArchivo, String tipoContenido, long tamanoBytes,
                                      String ruta, String descripcion) {
        Evidencia e = new Evidencia(this, nombreArchivo, tipoContenido, tamanoBytes, ruta, descripcion);
        evidencias.add(0, e);
        return e;
    }

    // --------------------------------------------------------------- Consultas

    /** Etapa abierta del expediente (la última sin fecha de fin). */
    public Optional<EtapaTramite> etapaActual() {
        for (int i = etapas.size() - 1; i >= 0; i--) {
            if (etapas.get(i).estaAbierta()) {
                return Optional.of(etapas.get(i));
            }
        }
        return Optional.empty();
    }

    /** Días que la obra lleva detenida en un trámite administrativo (variable T). */
    public long diasEnTramite(LocalDate hoy) {
        return etapaActual()
                .filter(e -> e.getTipo().esTramite())
                .map(e -> e.diasEnEtapa(hoy))
                .orElse(0L);
    }

    /** Desviación entre el % de ejecución presupuestal y el % de avance físico (variable D). */
    public double desviacionPresupuestal() {
        return Math.abs(presupuesto.porcentajeEjecucion() - avanceFisico);
    }

    public boolean estaParalizada() {
        return estado == EstadoObra.PARALIZADA;
    }

    // ----------------------------------------------------------------- Getters

    public String getId() { return id; }
    public String getCui() { return cui; }
    public Hospital getHospital() { return hospital; }
    public TipoObra getTipo() { return tipo; }
    public EstadoObra getEstado() { return estado; }
    public int getAvanceFisico() { return avanceFisico; }
    public int getDiasRetraso() { return diasRetraso; }
    public LocalDate getFechaFinEstimada() { return fechaFinEstimada; }
    public LocalDate getFechaFinActualizada() { return fechaFinActualizada; }
    public Presupuesto getPresupuesto() { return presupuesto; }
    public EntidadResponsable getEntidadResponsable() { return entidadResponsable; }
    public List<EtapaTramite> getEtapas() { return Collections.unmodifiableList(etapas); }
    public List<Mantenimiento> getMantenimientos() { return Collections.unmodifiableList(mantenimientos); }
    public List<Evidencia> getEvidencias() { return Collections.unmodifiableList(evidencias); }
    public Long getVersion() { return version; }
}

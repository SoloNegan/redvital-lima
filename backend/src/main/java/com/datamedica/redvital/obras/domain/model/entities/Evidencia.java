package com.datamedica.redvital.obras.domain.model.entities;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Evidencia del deterioro (foto o informe) adjunta a una obra. */
@Entity
@Table(name = "evidencias")
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Column(name = "nombre_archivo", nullable = false, length = 200)
    private String nombreArchivo;

    @Column(name = "tipo_contenido", nullable = false, length = 80)
    private String tipoContenido;

    @Column(name = "tamano_bytes", nullable = false)
    private long tamanoBytes;

    @Column(nullable = false, length = 300)
    private String ruta;

    @Column(length = 300)
    private String descripcion;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDateTime fechaCarga;

    protected Evidencia() {
    }

    public Evidencia(Obra obra, String nombreArchivo, String tipoContenido, long tamanoBytes,
                     String ruta, String descripcion) {
        this.obra = obra;
        this.nombreArchivo = nombreArchivo;
        this.tipoContenido = tipoContenido;
        this.tamanoBytes = tamanoBytes;
        this.ruta = ruta;
        this.descripcion = descripcion;
        this.fechaCarga = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Obra getObra() { return obra; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getTipoContenido() { return tipoContenido; }
    public long getTamanoBytes() { return tamanoBytes; }
    public String getRuta() { return ruta; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFechaCarga() { return fechaCarga; }
}

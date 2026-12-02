package com.datamedica.redvital.obras.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Establecimiento de salud de Lima Metropolitana supervisado por una DIRIS. */
@Entity
@Table(name = "hospitales")
public class Hospital {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "nombre_corto", length = 60)
    private String nombreCorto;

    @Column(nullable = false, length = 80)
    private String distrito;

    @Column(length = 30)
    private String zona;

    @Column(nullable = false, length = 30)
    private String diris;

    @Column(length = 5)
    private String nivel;

    private int poblacion;

    @Column(name = "problema_principal", length = 200)
    private String problemaPrincipal;

    @Column(name = "mapa_x")
    private int mapaX;

    @Column(name = "mapa_y")
    private int mapaY;

    protected Hospital() {
    }

    public Hospital(String id, String nombre, String nombreCorto, String distrito, String zona, String diris,
                    String nivel, int poblacion, String problemaPrincipal, int mapaX, int mapaY) {
        this.id = id;
        this.nombre = nombre;
        this.nombreCorto = nombreCorto;
        this.distrito = distrito;
        this.zona = zona;
        this.diris = diris;
        this.nivel = nivel;
        this.poblacion = poblacion;
        this.problemaPrincipal = problemaPrincipal;
        this.mapaX = mapaX;
        this.mapaY = mapaY;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNombreCorto() { return nombreCorto; }
    public String getDistrito() { return distrito; }
    public String getZona() { return zona; }
    public String getDiris() { return diris; }
    public String getNivel() { return nivel; }
    public int getPoblacion() { return poblacion; }
    public String getProblemaPrincipal() { return problemaPrincipal; }
    public int getMapaX() { return mapaX; }
    public int getMapaY() { return mapaY; }
}

package com.datamedica.redvital.obras.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Value Object: contratista y supervisor responsables de la obra. */
@Embeddable
public class EntidadResponsable {

    @Column(name = "contratista", nullable = false, length = 150)
    private String contratista;

    @Column(name = "supervisor", length = 150)
    private String supervisor;

    protected EntidadResponsable() {
    }

    public EntidadResponsable(String contratista, String supervisor) {
        if (contratista == null || contratista.isBlank()) {
            throw new IllegalArgumentException("El contratista es obligatorio");
        }
        this.contratista = contratista.trim();
        this.supervisor = supervisor == null ? null : supervisor.trim();
    }

    public String getContratista() {
        return contratista;
    }

    public String getSupervisor() {
        return supervisor;
    }
}

package com.datamedica.redvital.evaluacion.domain.model.valueobjects;

/** Semáforo de criticidad del índice de afectación. */
public enum NivelCriticidad {
    ROJO("CRÍTICO"),
    NARANJA("MODERADO"),
    VERDE("BAJO");

    private final String etiqueta;

    NivelCriticidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}

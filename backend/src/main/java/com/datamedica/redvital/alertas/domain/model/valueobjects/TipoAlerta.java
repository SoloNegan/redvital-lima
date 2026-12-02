package com.datamedica.redvital.alertas.domain.model.valueobjects;

public enum TipoAlerta {
    PARALIZACION("Paralización"),
    DESVIO_PRESUPUESTAL("Desvío Presupuestal"),
    VENCIMIENTO("Vencimiento"),
    SIN_AVANCE("Sin Avance");

    private final String etiqueta;

    TipoAlerta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}

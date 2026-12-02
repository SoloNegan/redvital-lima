package com.datamedica.redvital.obras.domain.model.valueobjects;

/** Tipo de intervención de infraestructura. */
public enum TipoObra {
    CONSTRUCCION("Construcción"),
    EQUIPAMIENTO("Equipamiento"),
    MANTENIMIENTO_CORRECTIVO("Mantenimiento Correctivo");

    private final String etiqueta;

    TipoObra(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoObra desdeEtiqueta(String texto) {
        for (TipoObra t : values()) {
            if (t.etiqueta.equalsIgnoreCase(texto) || t.name().equalsIgnoreCase(texto)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de obra desconocido: " + texto);
    }
}

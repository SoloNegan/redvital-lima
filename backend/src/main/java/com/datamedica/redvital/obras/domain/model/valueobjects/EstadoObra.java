package com.datamedica.redvital.obras.domain.model.valueobjects;

/** Estados posibles de una obra hospitalaria. */
public enum EstadoObra {
    EN_EJECUCION("En Ejecución"),
    PARALIZADA("Paralizada"),
    EN_ARBITRAJE("En Arbitraje"),
    TRAMITE_DETENIDO("Trámite Detenido"),
    CONCLUIDA("Concluida");

    private final String etiqueta;

    EstadoObra(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoObra desdeEtiqueta(String texto) {
        for (EstadoObra e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto) || e.name().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de obra desconocido: " + texto);
    }
}

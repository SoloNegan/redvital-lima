package com.datamedica.redvital.obras.domain.model.valueobjects;

/**
 * Etapas del expediente de una obra pública.
 * El peso (0-100) expresa qué tan crítica es la etapa para la variable E del índice.
 * Las etapas de trámite son las que suman días a la variable T.
 */
public enum TipoEtapa {
    APROBACION_TECNICA("Aprobación técnica", 40, true),
    ASIGNACION_PRESUPUESTAL("Asignación presupuestal", 60, true),
    LICITACION("Licitación", 50, true),
    ADENDA("Adenda / arbitraje", 90, true),
    EJECUCION("Ejecución", 20, false),
    RECEPCION("Recepción de obra", 10, false);

    private final String etiqueta;
    private final int peso;
    private final boolean tramite;

    TipoEtapa(String etiqueta, int peso, boolean tramite) {
        this.etiqueta = etiqueta;
        this.peso = peso;
        this.tramite = tramite;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getPeso() {
        return peso;
    }

    public boolean esTramite() {
        return tramite;
    }
}

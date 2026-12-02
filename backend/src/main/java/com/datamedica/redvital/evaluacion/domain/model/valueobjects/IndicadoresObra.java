package com.datamedica.redvital.evaluacion.domain.model.valueobjects;

/**
 * Value Object con las variables de entrada del índice de afectación de una obra.
 *
 * @param diasRetraso            días de retraso frente al cronograma (variable R)
 * @param desviacionPresupuestal |% ejecución presupuestal − % avance físico| (variable D)
 * @param diasEnTramite          días detenida en un trámite administrativo (variable T)
 * @param pesoEtapa              peso 0-100 de la etapa actual del expediente (variable E)
 * @param paralizada             si la obra está paralizada (E = 100)
 */
public record IndicadoresObra(int diasRetraso, double desviacionPresupuestal, long diasEnTramite,
                              int pesoEtapa, boolean paralizada) {

    public IndicadoresObra {
        if (diasRetraso < 0 || desviacionPresupuestal < 0 || diasEnTramite < 0) {
            throw new IllegalArgumentException("Los indicadores no pueden ser negativos");
        }
        if (pesoEtapa < 0 || pesoEtapa > 100) {
            throw new IllegalArgumentException("El peso de la etapa debe estar entre 0 y 100");
        }
    }
}

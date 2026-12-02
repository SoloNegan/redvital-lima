package com.datamedica.redvital.evaluacion.domain.services;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;

import java.util.Map;

/**
 * Patrón Strategy: contrato de las fórmulas para calcular el índice de afectación.
 * Permite cambiar los pesos o la fórmula sin modificar a la CalculadoraIndice.
 */
public interface IEstrategiaIndice {

    double calcular(IndicadoresObra indicadores);

    String nombre();

    /** Valor normalizado (0-100) de cada variable usada por la estrategia. */
    default Map<String, Double> componentes(IndicadoresObra indicadores) {
        return Map.of();
    }
}

package com.datamedica.redvital.evaluacion.domain.model.valueobjects;

import java.util.Map;

/** Resultado del cálculo: índice 0-100, nivel del semáforo y valor normalizado de cada variable. */
public record ResultadoIndice(double indice, NivelCriticidad nivel, String estrategia, Map<String, Double> componentes) {

    public static ResultadoIndice sinObras() {
        return new ResultadoIndice(0.0, NivelCriticidad.VERDE, "Sin obras registradas", Map.of());
    }
}

package com.datamedica.redvital.evaluacion.domain.services;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.NivelCriticidad;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;

/**
 * Servicio de dominio (contexto del patrón Strategy): delega el cálculo en la estrategia
 * configurada y clasifica el resultado en el semáforo de criticidad.
 */
public class CalculadoraIndice {

    public static final double UMBRAL_CRITICO = 75.0;
    public static final double UMBRAL_MODERADO = 40.0;

    private IEstrategiaIndice estrategia;

    public CalculadoraIndice(IEstrategiaIndice estrategia) {
        this.estrategia = estrategia;
    }

    public void cambiarEstrategia(IEstrategiaIndice nuevaEstrategia) {
        this.estrategia = nuevaEstrategia;
    }

    public ResultadoIndice evaluar(IndicadoresObra indicadores) {
        double ia = estrategia.calcular(indicadores);
        return new ResultadoIndice(ia, clasificar(ia), estrategia.nombre(), estrategia.componentes(indicadores));
    }

    /** Crítico ≥ 75, moderado 40–74, bajo < 40. */
    public static NivelCriticidad clasificar(double ia) {
        if (ia >= UMBRAL_CRITICO) {
            return NivelCriticidad.ROJO;
        }
        if (ia >= UMBRAL_MODERADO) {
            return NivelCriticidad.NARANJA;
        }
        return NivelCriticidad.VERDE;
    }
}

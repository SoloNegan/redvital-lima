package com.datamedica.redvital.evaluacion.application.internal;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.TipoEtapa;

import java.time.LocalDate;

/**
 * Capa anticorrupción: traduce el aggregate Obra (contexto Gestión de Obras)
 * a los indicadores que entiende el contexto Evaluación y Priorización.
 */
public final class IndicadoresObraMapper {

    private IndicadoresObraMapper() {
    }

    public static IndicadoresObra desde(Obra obra, LocalDate hoy) {
        int pesoEtapa = obra.etapaActual().map(e -> e.getTipo().getPeso()).orElse(TipoEtapa.EJECUCION.getPeso());
        return new IndicadoresObra(obra.getDiasRetraso(), obra.desviacionPresupuestal(),
                obra.diasEnTramite(hoy), pesoEtapa, obra.estaParalizada());
    }
}

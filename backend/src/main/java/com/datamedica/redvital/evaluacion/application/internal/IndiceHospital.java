package com.datamedica.redvital.evaluacion.application.internal;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;

import java.math.BigDecimal;

/** Índice vigente de un hospital: el de su obra más afectada. */
public record IndiceHospital(Hospital hospital, Obra obraCritica, ResultadoIndice resultado, int totalObras) {

    public int diasRetraso() {
        return obraCritica == null ? 0 : obraCritica.getDiasRetraso();
    }

    public BigDecimal presupuesto() {
        return obraCritica == null ? BigDecimal.ZERO : obraCritica.getPresupuesto().getMontoAsignado();
    }
}

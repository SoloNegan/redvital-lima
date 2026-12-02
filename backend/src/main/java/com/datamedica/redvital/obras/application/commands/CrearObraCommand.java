package com.datamedica.redvital.obras.application.commands;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoObra;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearObraCommand(String cui, String hospitalId, TipoObra tipo, LocalDate fechaFinEstimada,
                               BigDecimal montoAsignado, BigDecimal montoEjecutado,
                               String contratista, String supervisor) {
}

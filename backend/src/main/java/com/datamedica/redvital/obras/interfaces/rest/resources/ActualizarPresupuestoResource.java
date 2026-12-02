package com.datamedica.redvital.obras.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ActualizarPresupuestoResource(@NotNull @Positive BigDecimal montoAsignado,
                                            @NotNull @PositiveOrZero BigDecimal montoEjecutado) {
}

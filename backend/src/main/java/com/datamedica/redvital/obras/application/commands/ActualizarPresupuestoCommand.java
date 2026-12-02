package com.datamedica.redvital.obras.application.commands;

import java.math.BigDecimal;

public record ActualizarPresupuestoCommand(BigDecimal montoAsignado, BigDecimal montoEjecutado) {
}

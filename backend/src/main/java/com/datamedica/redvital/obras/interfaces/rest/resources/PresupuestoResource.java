package com.datamedica.redvital.obras.interfaces.rest.resources;

import java.math.BigDecimal;

public record PresupuestoResource(String obraId, BigDecimal montoAsignado, BigDecimal montoEjecutado,
                                  double porcentajeEjecucion, int avanceFisico, double desviacion) {
}

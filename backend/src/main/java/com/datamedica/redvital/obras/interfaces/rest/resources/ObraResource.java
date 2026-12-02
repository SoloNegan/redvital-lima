package com.datamedica.redvital.obras.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ObraResource(String id, String cui, String hospitalId, String hospital, String distrito, String diris,
                           String tipo, String estado, int avanceFisico, int diasRetraso,
                           LocalDate fechaFinEstimada, LocalDate fechaFinActualizada,
                           BigDecimal montoAsignado, BigDecimal montoEjecutado, double porcentajeEjecucion,
                           String contratista, String supervisor, String etapaActual, long diasEnTramite) {
}

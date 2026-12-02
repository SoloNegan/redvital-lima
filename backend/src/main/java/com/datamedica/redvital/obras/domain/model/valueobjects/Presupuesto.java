package com.datamedica.redvital.obras.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Value Object: presupuesto asignado y ejecutado de una obra (en soles). */
@Embeddable
public class Presupuesto {

    @Column(name = "monto_asignado", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoAsignado;

    @Column(name = "monto_ejecutado", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoEjecutado;

    protected Presupuesto() {
    }

    public Presupuesto(BigDecimal montoAsignado, BigDecimal montoEjecutado) {
        if (montoAsignado == null || montoAsignado.signum() <= 0) {
            throw new IllegalArgumentException("El monto asignado debe ser mayor que cero");
        }
        if (montoEjecutado == null || montoEjecutado.signum() < 0) {
            throw new IllegalArgumentException("El monto ejecutado no puede ser negativo");
        }
        this.montoAsignado = montoAsignado;
        this.montoEjecutado = montoEjecutado;
    }

    /** Porcentaje del presupuesto asignado que ya se ejecutó (0-100+). */
    public double porcentajeEjecucion() {
        return montoEjecutado.multiply(BigDecimal.valueOf(100))
                .divide(montoAsignado, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public BigDecimal getMontoAsignado() {
        return montoAsignado;
    }

    public BigDecimal getMontoEjecutado() {
        return montoEjecutado;
    }
}

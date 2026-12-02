package com.datamedica.redvital.obras.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MantenimientoResource(Long id, String tipo, String descripcion, LocalDate fecha,
                                    BigDecimal costo, String responsable) {
}

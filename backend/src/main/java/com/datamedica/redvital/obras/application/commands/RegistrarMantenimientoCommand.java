package com.datamedica.redvital.obras.application.commands;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoMantenimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarMantenimientoCommand(TipoMantenimiento tipo, String descripcion, LocalDate fecha,
                                            BigDecimal costo, String responsable) {
}

package com.datamedica.redvital.obras.interfaces.rest.resources;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoMantenimiento;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarMantenimientoResource(@NotNull TipoMantenimiento tipo,
                                             @NotBlank @Size(max = 300) String descripcion,
                                             @NotNull @PastOrPresent LocalDate fecha,
                                             @PositiveOrZero BigDecimal costo,
                                             @Size(max = 120) String responsable) {
}

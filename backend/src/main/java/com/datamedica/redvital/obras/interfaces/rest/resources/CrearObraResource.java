package com.datamedica.redvital.obras.interfaces.rest.resources;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoObra;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearObraResource(
        @NotBlank @Pattern(regexp = "^CUI-\\d{7}$", message = "debe tener el formato CUI-0000000") String cui,
        @NotBlank String hospitalId,
        @NotNull TipoObra tipo,
        @NotNull LocalDate fechaFinEstimada,
        @NotNull @Positive BigDecimal montoAsignado,
        @PositiveOrZero BigDecimal montoEjecutado,
        @NotBlank @Size(max = 150) String contratista,
        @Size(max = 150) String supervisor) {
}

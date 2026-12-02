package com.datamedica.redvital.obras.interfaces.rest.resources;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoEtapa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegistrarEtapaResource(@NotNull TipoEtapa tipo, @NotNull LocalDate fechaInicio,
                                     @Size(max = 120) String responsable, @Size(max = 300) String observacion) {
}

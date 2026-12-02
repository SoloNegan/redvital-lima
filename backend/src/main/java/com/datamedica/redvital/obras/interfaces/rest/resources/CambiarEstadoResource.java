package com.datamedica.redvital.obras.interfaces.rest.resources;

import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CambiarEstadoResource(@NotNull EstadoObra estado, @Size(max = 300) String motivo) {
}

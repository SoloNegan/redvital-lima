package com.datamedica.redvital.alertas.interfaces.rest.resources;

import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import jakarta.validation.constraints.NotNull;

public record ActualizarAlertaResource(@NotNull EstadoAlerta estado) {
}

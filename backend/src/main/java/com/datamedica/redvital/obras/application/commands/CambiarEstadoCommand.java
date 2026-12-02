package com.datamedica.redvital.obras.application.commands;

import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;

public record CambiarEstadoCommand(EstadoObra estado, String motivo) {
}

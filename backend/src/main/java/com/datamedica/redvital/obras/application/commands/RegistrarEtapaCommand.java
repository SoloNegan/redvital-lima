package com.datamedica.redvital.obras.application.commands;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoEtapa;

import java.time.LocalDate;

public record RegistrarEtapaCommand(TipoEtapa tipo, LocalDate fechaInicio, String responsable, String observacion) {
}

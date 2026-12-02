package com.datamedica.redvital.obras.application.commands;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoObra;

import java.time.LocalDate;

public record ActualizarObraCommand(TipoObra tipo, int avanceFisico, int diasRetraso,
                                    LocalDate fechaFinEstimada, LocalDate fechaFinActualizada) {
}

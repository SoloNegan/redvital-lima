package com.datamedica.redvital.obras.interfaces.rest.resources;

import com.datamedica.redvital.obras.domain.model.valueobjects.TipoObra;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;

public record ActualizarObraResource(TipoObra tipo,
                                     @Min(0) @Max(100) int avanceFisico,
                                     @Min(0) int diasRetraso,
                                     LocalDate fechaFinEstimada,
                                     LocalDate fechaFinActualizada) {
}

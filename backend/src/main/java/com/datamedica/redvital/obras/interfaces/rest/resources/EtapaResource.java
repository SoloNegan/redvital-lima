package com.datamedica.redvital.obras.interfaces.rest.resources;

import java.time.LocalDate;

public record EtapaResource(Long id, String tipo, String etiqueta, LocalDate fechaInicio, LocalDate fechaFin,
                            long dias, boolean actual, boolean esTramite, String responsable, String observacion) {
}

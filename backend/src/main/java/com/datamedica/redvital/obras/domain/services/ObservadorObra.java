package com.datamedica.redvital.obras.domain.services;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;

/**
 * Patrón Observer: interfaz que implementan los componentes interesados
 * en los cambios de una obra (por ejemplo, el servicio de alertas).
 */
public interface ObservadorObra {
    void actualizar(Obra obra, EstadoObra estadoAnterior);
}

package com.datamedica.redvital.alertas.domain.repositories;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;

import java.util.List;
import java.util.Optional;

public interface IAlertaRepository {
    Alerta guardar(Alerta alerta);
    Optional<Alerta> buscarPorId(Long id);
    List<Alerta> listar(EstadoAlerta estado);
    boolean existePendiente(String obraId, TipoAlerta tipo);
}

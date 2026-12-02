package com.datamedica.redvital.alertas.infrastructure.persistence;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;
import com.datamedica.redvital.alertas.domain.repositories.IAlertaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AlertaRepositoryJpa implements IAlertaRepository {

    private final AlertaJpaRepository jpa;

    public AlertaRepositoryJpa(AlertaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Alerta guardar(Alerta alerta) {
        return jpa.save(alerta);
    }

    @Override
    public Optional<Alerta> buscarPorId(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Alerta> listar(EstadoAlerta estado) {
        return estado == null ? jpa.findAllByOrderByFechaGeneracionDescIdDesc()
                : jpa.findByEstadoOrderByFechaGeneracionDescIdDesc(estado);
    }

    @Override
    public boolean existePendiente(String obraId, TipoAlerta tipo) {
        return jpa.existsByObraIdAndTipoAndEstado(obraId, tipo, EstadoAlerta.PENDIENTE);
    }
}

package com.datamedica.redvital.alertas.infrastructure.persistence;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaJpaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findAllByOrderByFechaGeneracionDescIdDesc();
    List<Alerta> findByEstadoOrderByFechaGeneracionDescIdDesc(EstadoAlerta estado);
    boolean existsByObraIdAndTipoAndEstado(String obraId, TipoAlerta tipo, EstadoAlerta estado);
}

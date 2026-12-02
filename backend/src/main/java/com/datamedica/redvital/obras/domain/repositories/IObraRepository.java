package com.datamedica.redvital.obras.domain.repositories;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;

import java.util.List;
import java.util.Optional;

/** Puerto del dominio para persistir el aggregate Obra (patrón Repository). */
public interface IObraRepository {
    Obra guardar(Obra obra);
    Optional<Obra> buscarPorId(String id);
    List<Obra> listar();
    List<Obra> buscarPorHospital(String hospitalId);
    boolean existePorCui(String cui);
    long contar();
}

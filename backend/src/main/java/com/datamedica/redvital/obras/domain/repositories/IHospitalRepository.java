package com.datamedica.redvital.obras.domain.repositories;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;

import java.util.List;
import java.util.Optional;

/** Puerto del dominio para consultar hospitales. */
public interface IHospitalRepository {
    Hospital guardar(Hospital hospital);
    Optional<Hospital> buscarPorId(String id);
    List<Hospital> listar();
    long contar();
}

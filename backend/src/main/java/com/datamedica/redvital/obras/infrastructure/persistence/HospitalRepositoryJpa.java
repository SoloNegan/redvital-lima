package com.datamedica.redvital.obras.infrastructure.persistence;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.repositories.IHospitalRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class HospitalRepositoryJpa implements IHospitalRepository {

    private final HospitalJpaRepository jpa;

    public HospitalRepositoryJpa(HospitalJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Hospital guardar(Hospital hospital) {
        return jpa.save(hospital);
    }

    @Override
    public Optional<Hospital> buscarPorId(String id) {
        return jpa.findById(id);
    }

    @Override
    public List<Hospital> listar() {
        return jpa.findAllByOrderByNombreAsc();
    }

    @Override
    public long contar() {
        return jpa.count();
    }
}

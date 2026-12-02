package com.datamedica.redvital.obras.infrastructure.persistence;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObraJpaRepository extends JpaRepository<Obra, String> {
    boolean existsByCuiIgnoreCase(String cui);
    List<Obra> findByHospital_IdOrderByIdAsc(String hospitalId);
    List<Obra> findAllByOrderByIdAsc();
}

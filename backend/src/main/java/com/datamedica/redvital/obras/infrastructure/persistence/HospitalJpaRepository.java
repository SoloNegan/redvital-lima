package com.datamedica.redvital.obras.infrastructure.persistence;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalJpaRepository extends JpaRepository<Hospital, String> {
    List<Hospital> findAllByOrderByNombreAsc();
}

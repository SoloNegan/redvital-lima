package com.datamedica.redvital.obras.application.internal;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.repositories.IHospitalRepository;
import com.datamedica.redvital.shared.domain.exceptions.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class HospitalQueryService {

    private final IHospitalRepository hospitalRepository;

    public HospitalQueryService(IHospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    public List<Hospital> listar(String diris, String nivel) {
        return hospitalRepository.listar().stream()
                .filter(h -> diris == null || h.getDiris().equalsIgnoreCase(diris))
                .filter(h -> nivel == null || h.getNivel().equalsIgnoreCase(nivel))
                .toList();
    }

    public Hospital obtener(String hospitalId) {
        return hospitalRepository.buscarPorId(hospitalId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Hospital", hospitalId));
    }
}

package com.datamedica.redvital.obras.application.internal;

import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.entities.EtapaTramite;
import com.datamedica.redvital.obras.domain.model.entities.Evidencia;
import com.datamedica.redvital.obras.domain.model.entities.Mantenimiento;
import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;
import com.datamedica.redvital.obras.domain.repositories.IObraRepository;
import com.datamedica.redvital.shared.domain.exceptions.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Servicio de aplicación (lado consulta) del contexto Gestión de Obras y Expedientes. */
@Service
@Transactional(readOnly = true)
public class ObraQueryService {

    private final IObraRepository obraRepository;

    public ObraQueryService(IObraRepository obraRepository) {
        this.obraRepository = obraRepository;
    }

    public List<Obra> listar(String hospitalId, EstadoObra estado, String diris) {
        return obraRepository.listar().stream()
                .filter(o -> hospitalId == null || o.getHospital().getId().equals(hospitalId))
                .filter(o -> estado == null || o.getEstado() == estado)
                .filter(o -> diris == null || o.getHospital().getDiris().equalsIgnoreCase(diris))
                .toList();
    }

    public List<Obra> listarPorHospital(String hospitalId) {
        return obraRepository.buscarPorHospital(hospitalId);
    }

    public Obra obtener(String obraId) {
        return obraRepository.buscarPorId(obraId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Obra", obraId));
    }

    public List<EtapaTramite> etapas(String obraId) {
        return List.copyOf(obtener(obraId).getEtapas());
    }

    public List<Mantenimiento> mantenimientos(String obraId) {
        return List.copyOf(obtener(obraId).getMantenimientos());
    }

    public List<Evidencia> evidencias(String obraId) {
        return List.copyOf(obtener(obraId).getEvidencias());
    }
}

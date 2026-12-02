package com.datamedica.redvital.alertas.application.internal;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.repositories.IAlertaRepository;
import com.datamedica.redvital.shared.domain.exceptions.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AlertaService {

    private final IAlertaRepository alertaRepository;

    public AlertaService(IAlertaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    @Transactional(readOnly = true)
    public List<Alerta> listar(EstadoAlerta estado) {
        return alertaRepository.listar(estado);
    }

    public Alerta marcarRevisada(Long alertaId, String usuario) {
        Alerta alerta = alertaRepository.buscarPorId(alertaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta", alertaId));
        alerta.marcarRevisada(usuario);
        return alertaRepository.guardar(alerta);
    }
}

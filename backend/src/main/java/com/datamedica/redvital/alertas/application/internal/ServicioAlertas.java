package com.datamedica.redvital.alertas.application.internal;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;
import com.datamedica.redvital.alertas.domain.repositories.IAlertaRepository;
import com.datamedica.redvital.alertas.domain.services.NotificacionClient;
import com.datamedica.redvital.evaluacion.application.internal.IndicadoresObraMapper;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;
import com.datamedica.redvital.obras.domain.services.ObservadorObra;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Observador concreto (patrón Observer): cada vez que una obra cambia, recalcula su índice
 * y genera una alerta si la situación es crítica (HU04).
 */
@Service
public class ServicioAlertas implements ObservadorObra {

    static final int DIAS_RETRASO_PERMITIDOS = 30;
    static final double DESVIACION_PERMITIDA = 20.0;

    private final IAlertaRepository alertaRepository;
    private final CalculadoraIndice calculadora;
    private final NotificacionClient notificacionClient;

    public ServicioAlertas(IAlertaRepository alertaRepository, CalculadoraIndice calculadora,
                           NotificacionClient notificacionClient) {
        this.alertaRepository = alertaRepository;
        this.calculadora = calculadora;
        this.notificacionClient = notificacionClient;
    }

    @Override
    public void actualizar(Obra obra, EstadoObra estadoAnterior) {
        evaluar(obra);
    }

    /** Evalúa la obra y, si corresponde, registra y notifica una alerta. */
    public Optional<Alerta> evaluar(Obra obra) {
        ResultadoIndice resultado = calculadora.evaluar(IndicadoresObraMapper.desde(obra, LocalDate.now()));
        if (!esCritica(resultado.indice(), obra)) {
            return Optional.empty();
        }
        TipoAlerta tipo = tipoDeAlerta(obra);
        if (alertaRepository.existePendiente(obra.getId(), tipo)) {
            return Optional.empty();
        }
        Alerta alerta = new Alerta(obra.getId(), obra.getHospital().getId(), obra.getHospital().getNombre(), tipo,
                resultado.nivel(), resultado.indice(), mensaje(obra, tipo));
        Alerta guardada = alertaRepository.guardar(alerta);
        notificacionClient.enviar(guardada);
        return Optional.of(guardada);
    }

    /** Regla de negocio: IA ≥ 75, obra paralizada o más de 30 días de retraso. */
    public static boolean esCritica(double ia, Obra obra) {
        return ia >= CalculadoraIndice.UMBRAL_CRITICO
                || obra.getEstado() == EstadoObra.PARALIZADA
                || obra.getDiasRetraso() > DIAS_RETRASO_PERMITIDOS;
    }

    static TipoAlerta tipoDeAlerta(Obra obra) {
        if (obra.estaParalizada()) {
            return TipoAlerta.PARALIZACION;
        }
        if (obra.desviacionPresupuestal() > DESVIACION_PERMITIDA) {
            return TipoAlerta.DESVIO_PRESUPUESTAL;
        }
        if (obra.getDiasRetraso() > DIAS_RETRASO_PERMITIDOS) {
            return TipoAlerta.VENCIMIENTO;
        }
        return TipoAlerta.SIN_AVANCE;
    }

    private String mensaje(Obra obra, TipoAlerta tipo) {
        return switch (tipo) {
            case PARALIZACION -> String.format("La obra %s está paralizada con %d%% de avance físico y %d días de retraso.",
                    obra.getCui(), obra.getAvanceFisico(), obra.getDiasRetraso());
            case DESVIO_PRESUPUESTAL -> String.format("La obra %s ejecutó el %.0f%% del presupuesto con solo %d%% de avance físico.",
                    obra.getCui(), obra.getPresupuesto().porcentajeEjecucion(), obra.getAvanceFisico());
            case VENCIMIENTO -> String.format("La obra %s supera el retraso permitido: %d días frente al cronograma.",
                    obra.getCui(), obra.getDiasRetraso());
            case SIN_AVANCE -> String.format("La obra %s está detenida %d días en el trámite \"%s\".",
                    obra.getCui(), obra.diasEnTramite(LocalDate.now()),
                    obra.etapaActual().map(e -> e.getTipo().getEtiqueta()).orElse("sin etapa"));
        };
    }
}

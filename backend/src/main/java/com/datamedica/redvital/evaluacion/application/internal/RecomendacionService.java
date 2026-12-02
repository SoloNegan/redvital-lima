package com.datamedica.redvital.evaluacion.application.internal;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.NivelCriticidad;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Recomienda qué hospital intervenir primero (HU12). */
@Service
@Transactional(readOnly = true)
public class RecomendacionService {

    private final EvaluacionService evaluacionService;

    public RecomendacionService(EvaluacionService evaluacionService) {
        this.evaluacionService = evaluacionService;
    }

    public List<Recomendacion> recomendar(int limite) {
        List<IndiceHospital> criticos = evaluacionService.ranking(null).stream()
                .filter(i -> i.resultado().nivel() == NivelCriticidad.ROJO)
                .limit(Math.max(1, limite))
                .toList();
        List<Recomendacion> lista = new ArrayList<>();
        int prioridad = 1;
        for (IndiceHospital i : criticos) {
            lista.add(new Recomendacion(prioridad++, i, motivo(i), accion(i.obraCritica())));
        }
        return lista;
    }

    private String motivo(IndiceHospital i) {
        Map<String, Double> c = i.resultado().componentes();
        String principal = c.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> switch (e.getKey()) {
                    case "R" -> "retraso frente al cronograma";
                    case "D" -> "desviación presupuestal";
                    case "T" -> "trámite detenido";
                    default -> "etapa crítica del expediente";
                })
                .orElse("índice de afectación");
        return String.format("Índice %.1f (crítico); variable dominante: %s; población afectada: %,d habitantes.",
                i.resultado().indice(), principal, i.hospital().getPoblacion());
    }

    private String accion(Obra obra) {
        if (obra == null) {
            return "Programar inspección técnica.";
        }
        return switch (obra.getEstado()) {
            case PARALIZADA -> "Convocar mesa técnica con el contratista y evaluar la resolución del contrato.";
            case EN_ARBITRAJE -> "Coordinar con Procuraduría el seguimiento del arbitraje y un plan de contingencia.";
            case TRAMITE_DETENIDO -> "Escalar el expediente a la oficina responsable del trámite detenido.";
            default -> "Reforzar la supervisión y exigir un cronograma acelerado de recuperación.";
        };
    }
}

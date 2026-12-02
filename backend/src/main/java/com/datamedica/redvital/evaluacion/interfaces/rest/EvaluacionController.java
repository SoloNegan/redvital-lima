package com.datamedica.redvital.evaluacion.interfaces.rest;

import com.datamedica.redvital.evaluacion.application.internal.EvaluacionService;
import com.datamedica.redvital.evaluacion.application.internal.IndiceHospital;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import com.datamedica.redvital.evaluacion.interfaces.rest.resources.IndiceResource;
import com.datamedica.redvital.evaluacion.interfaces.rest.resources.RankingItemResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Evaluación", description = "Índice de afectación (HU02) y ranking de hospitales (HU03)")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    public EvaluacionController(EvaluacionService evaluacionService) {
        this.evaluacionService = evaluacionService;
    }

    @GetMapping("/hospitales/{hospitalId}/indice")
    @Operation(summary = "Obtiene el índice de afectación vigente del hospital y sus variables")
    public IndiceResource indice(@PathVariable String hospitalId) {
        IndiceHospital i = evaluacionService.indiceDeHospital(hospitalId);
        Map<String, Double> pesos = new LinkedHashMap<>();
        pesos.put("R", IndicePonderado.PESO_RETRASO);
        pesos.put("D", IndicePonderado.PESO_DESVIACION);
        pesos.put("T", IndicePonderado.PESO_TRAMITE);
        pesos.put("E", IndicePonderado.PESO_ETAPA);
        return new IndiceResource(i.hospital().getId(), i.hospital().getNombre(), i.resultado().indice(),
                i.resultado().nivel().name(), i.resultado().nivel().getEtiqueta(), i.resultado().estrategia(),
                i.obraCritica() == null ? null : i.obraCritica().getId(), i.resultado().componentes(), pesos,
                LocalDateTime.now());
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking descendente de hospitales por índice de afectación (filtro: diris)")
    public List<RankingItemResource> ranking(@RequestParam(required = false) String diris) {
        List<RankingItemResource> lista = new ArrayList<>();
        int posicion = 1;
        for (IndiceHospital i : evaluacionService.ranking(diris)) {
            var h = i.hospital();
            lista.add(new RankingItemResource(posicion++, h.getId(), h.getNombre(), h.getNombreCorto(),
                    h.getDistrito(), h.getZona(), h.getDiris(), h.getNivel(), i.resultado().indice(),
                    i.resultado().nivel().name(), i.resultado().nivel().getEtiqueta(), i.diasRetraso(),
                    i.presupuesto(), h.getProblemaPrincipal(), h.getPoblacion(), h.getMapaX(), h.getMapaY(),
                    i.obraCritica() == null ? null : i.obraCritica().getId(), i.totalObras()));
        }
        return lista;
    }
}

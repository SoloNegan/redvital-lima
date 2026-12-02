package com.datamedica.redvital.evaluacion.interfaces.rest;

import com.datamedica.redvital.evaluacion.application.internal.RecomendacionService;
import com.datamedica.redvital.evaluacion.interfaces.rest.resources.RecomendacionResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recomendaciones")
@Tag(name = "Recomendaciones", description = "Hospital a intervenir primero (HU12)")
public class RecomendacionController {

    private final RecomendacionService recomendacionService;

    public RecomendacionController(RecomendacionService recomendacionService) {
        this.recomendacionService = recomendacionService;
    }

    @GetMapping
    @Operation(summary = "Lista los hospitales críticos en orden de prioridad de intervención")
    public List<RecomendacionResource> listar(@RequestParam(defaultValue = "3") int limite) {
        return recomendacionService.recomendar(limite).stream()
                .map(r -> new RecomendacionResource(r.prioridad(), r.indice().hospital().getId(),
                        r.indice().hospital().getNombre(), r.indice().hospital().getDiris(),
                        r.indice().resultado().indice(), r.indice().hospital().getPoblacion(),
                        r.indice().obraCritica() == null ? null : r.indice().obraCritica().getId(),
                        r.motivo(), r.accionSugerida()))
                .toList();
    }
}

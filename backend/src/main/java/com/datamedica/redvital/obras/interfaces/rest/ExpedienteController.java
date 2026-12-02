package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.commands.RegistrarEtapaCommand;
import com.datamedica.redvital.obras.application.internal.ObraCommandService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.domain.model.entities.EtapaTramite;
import com.datamedica.redvital.obras.interfaces.rest.resources.EtapaResource;
import com.datamedica.redvital.obras.interfaces.rest.resources.RegistrarEtapaResource;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/v1/obras/{obraId}/expediente/etapas")
@Tag(name = "Expediente", description = "Seguimiento del expediente de trámites por etapas (HU05)")
public class ExpedienteController {

    private final ObraCommandService commandService;
    private final ObraQueryService queryService;

    public ExpedienteController(ObraCommandService commandService, ObraQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Lista las etapas del expediente")
    public List<EtapaResource> listar(@PathVariable String obraId) {
        return queryService.etapas(obraId).stream().map(ObraResourceAssembler::aEtapa).toList();
    }

    @PostMapping
    @Operation(summary = "Registra el avance a una nueva etapa")
    public ResponseEntity<EtapaResource> registrar(@PathVariable String obraId,
                                                   @Valid @RequestBody RegistrarEtapaResource r) {
        EtapaTramite etapa = commandService.registrarEtapa(obraId,
                new RegistrarEtapaCommand(r.tipo(), r.fechaInicio(), r.responsable(), r.observacion()));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(etapa.getId()).toUri()).body(ObraResourceAssembler.aEtapa(etapa));
    }
}

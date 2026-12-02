package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.commands.RegistrarMantenimientoCommand;
import com.datamedica.redvital.obras.application.internal.ObraCommandService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.domain.model.entities.Mantenimiento;
import com.datamedica.redvital.obras.interfaces.rest.resources.MantenimientoResource;
import com.datamedica.redvital.obras.interfaces.rest.resources.RegistrarMantenimientoResource;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/v1/obras/{obraId}/mantenimientos")
@Tag(name = "Mantenimiento", description = "Historial de mantenimiento de la infraestructura (HU10)")
public class MantenimientoController {

    private final ObraCommandService commandService;
    private final ObraQueryService queryService;

    public MantenimientoController(ObraCommandService commandService, ObraQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Lista el historial de mantenimiento")
    public List<MantenimientoResource> listar(@PathVariable String obraId) {
        return queryService.mantenimientos(obraId).stream().map(ObraResourceAssembler::aMantenimiento).toList();
    }

    @PostMapping
    @Operation(summary = "Registra una acción de mantenimiento")
    public ResponseEntity<MantenimientoResource> registrar(@PathVariable String obraId,
                                                           @Valid @RequestBody RegistrarMantenimientoResource r) {
        Mantenimiento m = commandService.registrarMantenimiento(obraId, new RegistrarMantenimientoCommand(
                r.tipo(), r.descripcion(), r.fecha(), r.costo(), r.responsable()));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(m.getId()).toUri()).body(ObraResourceAssembler.aMantenimiento(m));
    }
}

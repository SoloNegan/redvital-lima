package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.commands.*;
import com.datamedica.redvital.obras.application.internal.ObraCommandService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.EstadoObra;
import com.datamedica.redvital.obras.interfaces.rest.resources.*;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/obras")
@Tag(name = "Obras", description = "Registro y seguimiento de obras de infraestructura hospitalaria")
public class ObraController {

    private final ObraCommandService commandService;
    private final ObraQueryService queryService;

    public ObraController(ObraCommandService commandService, ObraQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Lista las obras (filtros: hospitalId, estado, diris)")
    public List<ObraResource> listar(@RequestParam(required = false) String hospitalId,
                                     @RequestParam(required = false) EstadoObra estado,
                                     @RequestParam(required = false) String diris) {
        return queryService.listar(hospitalId, estado, diris).stream().map(ObraResourceAssembler::aRecurso).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Registra una nueva obra (HU01)")
    public ResponseEntity<ObraResource> crear(@Valid @RequestBody CrearObraResource r) {
        Obra obra = commandService.crear(new CrearObraCommand(r.cui(), r.hospitalId(), r.tipo(),
                r.fechaFinEstimada(), r.montoAsignado(), r.montoEjecutado(), r.contratista(), r.supervisor()));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(obra.getId()).toUri();
        return ResponseEntity.created(ubicacion).body(ObraResourceAssembler.aRecurso(obra));
    }

    @GetMapping("/{obraId}")
    @Operation(summary = "Obtiene el detalle de una obra (HU08, HU09)")
    public ObraResource obtener(@PathVariable String obraId) {
        return ObraResourceAssembler.aRecurso(queryService.obtener(obraId));
    }

    @PutMapping("/{obraId}")
    @Operation(summary = "Actualiza los datos y el avance de una obra (HU08, HU09)")
    public ObraResource actualizar(@PathVariable String obraId, @Valid @RequestBody ActualizarObraResource r) {
        Obra obra = commandService.actualizar(obraId, new ActualizarObraCommand(r.tipo(), r.avanceFisico(),
                r.diasRetraso(), r.fechaFinEstimada(), r.fechaFinActualizada()));
        return ObraResourceAssembler.aRecurso(obra);
    }

    @PatchMapping("/{obraId}/estado")
    @Operation(summary = "Cambia el estado de la obra y dispara el patrón Observer (HU04)")
    public ObraResource cambiarEstado(@PathVariable String obraId, @Valid @RequestBody CambiarEstadoResource r) {
        return ObraResourceAssembler.aRecurso(
                commandService.cambiarEstado(obraId, new CambiarEstadoCommand(r.estado(), r.motivo())));
    }

    @PutMapping("/{obraId}/entidad-responsable")
    @Operation(summary = "Registra o cambia la entidad responsable (HU07)")
    public ObraResource asignarEntidad(@PathVariable String obraId, @Valid @RequestBody EntidadResponsableResource r) {
        return ObraResourceAssembler.aRecurso(commandService.asignarEntidadResponsable(obraId,
                new AsignarEntidadResponsableCommand(r.contratista(), r.supervisor())));
    }
}

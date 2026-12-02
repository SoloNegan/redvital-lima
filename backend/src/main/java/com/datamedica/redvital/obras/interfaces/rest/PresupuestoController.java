package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.commands.ActualizarPresupuestoCommand;
import com.datamedica.redvital.obras.application.internal.ObraCommandService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.interfaces.rest.resources.ActualizarPresupuestoResource;
import com.datamedica.redvital.obras.interfaces.rest.resources.PresupuestoResource;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/obras/{obraId}/presupuesto")
@Tag(name = "Presupuesto", description = "Presupuesto asignado, ejecutado y desviación (HU06)")
public class PresupuestoController {

    private final ObraCommandService commandService;
    private final ObraQueryService queryService;

    public PresupuestoController(ObraCommandService commandService, ObraQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Consulta el presupuesto y la desviación presupuestal")
    public PresupuestoResource obtener(@PathVariable String obraId) {
        return ObraResourceAssembler.aPresupuesto(queryService.obtener(obraId));
    }

    @PutMapping
    @Operation(summary = "Actualiza el presupuesto asignado y ejecutado")
    public PresupuestoResource actualizar(@PathVariable String obraId,
                                          @Valid @RequestBody ActualizarPresupuestoResource r) {
        return ObraResourceAssembler.aPresupuesto(commandService.actualizarPresupuesto(obraId,
                new ActualizarPresupuestoCommand(r.montoAsignado(), r.montoEjecutado())));
    }
}

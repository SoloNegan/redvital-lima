package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.internal.HospitalQueryService;
import com.datamedica.redvital.obras.interfaces.rest.resources.HospitalResource;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/hospitales")
@Tag(name = "Hospitales", description = "Consulta de establecimientos de salud")
public class HospitalController {

    private final HospitalQueryService hospitalQueryService;

    public HospitalController(HospitalQueryService hospitalQueryService) {
        this.hospitalQueryService = hospitalQueryService;
    }

    @GetMapping
    @Operation(summary = "Lista los hospitales (filtros: diris, nivel)")
    public List<HospitalResource> listar(@RequestParam(required = false) String diris,
                                         @RequestParam(required = false) String nivel) {
        return hospitalQueryService.listar(diris, nivel).stream().map(ObraResourceAssembler::aHospital).toList();
    }

    @GetMapping("/{hospitalId}")
    @Operation(summary = "Obtiene el detalle de un hospital")
    public HospitalResource obtener(@PathVariable String hospitalId) {
        return ObraResourceAssembler.aHospital(hospitalQueryService.obtener(hospitalId));
    }
}

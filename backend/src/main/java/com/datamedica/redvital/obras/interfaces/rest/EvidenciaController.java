package com.datamedica.redvital.obras.interfaces.rest;

import com.datamedica.redvital.obras.application.commands.AdjuntarEvidenciaCommand;
import com.datamedica.redvital.obras.application.internal.ObraCommandService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.domain.model.entities.Evidencia;
import com.datamedica.redvital.obras.interfaces.rest.resources.EvidenciaResource;
import com.datamedica.redvital.obras.interfaces.rest.transform.ObraResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/obras/{obraId}/evidencias")
@Tag(name = "Evidencias", description = "Evidencias del deterioro: fotos e informes (HU11)")
public class EvidenciaController {

    private final ObraCommandService commandService;
    private final ObraQueryService queryService;

    public EvidenciaController(ObraCommandService commandService, ObraQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Lista las evidencias del deterioro")
    public List<EvidenciaResource> listar(@PathVariable String obraId) {
        return queryService.evidencias(obraId).stream().map(ObraResourceAssembler::aEvidencia).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Adjunta una evidencia (JPG, PNG o PDF; máximo 10 MB)")
    public ResponseEntity<EvidenciaResource> adjuntar(@PathVariable String obraId,
                                                      @RequestPart("archivo") MultipartFile archivo,
                                                      @RequestParam(value = "descripcion", required = false) String descripcion)
            throws IOException {
        Evidencia e = commandService.adjuntarEvidencia(obraId, new AdjuntarEvidenciaCommand(
                archivo.getOriginalFilename(), archivo.getContentType(), archivo.getSize(),
                archivo.getInputStream(), descripcion));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(e.getId()).toUri()).body(ObraResourceAssembler.aEvidencia(e));
    }
}

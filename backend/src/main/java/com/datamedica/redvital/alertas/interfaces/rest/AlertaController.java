package com.datamedica.redvital.alertas.interfaces.rest;

import com.datamedica.redvital.alertas.application.internal.AlertaService;
import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.interfaces.rest.resources.ActualizarAlertaResource;
import com.datamedica.redvital.alertas.interfaces.rest.resources.AlertaResource;
import com.datamedica.redvital.shared.domain.exceptions.ReglaNegocioException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/alertas")
@Tag(name = "Alertas", description = "Alertas de obras críticas generadas por el patrón Observer (HU04)")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    @Operation(summary = "Lista las alertas (filtro: estado=pendiente|revisada)")
    public List<AlertaResource> listar(@RequestParam(required = false) String estado) {
        EstadoAlerta filtro = estado == null || estado.isBlank() ? null : EstadoAlerta.desdeTexto(estado);
        return alertaService.listar(filtro).stream().map(AlertaController::aRecurso).toList();
    }

    @PatchMapping("/{alertaId}")
    @Operation(summary = "Marca una alerta como revisada")
    public AlertaResource actualizar(@PathVariable Long alertaId, @Valid @RequestBody ActualizarAlertaResource r,
                                     Authentication autenticacion) {
        if (r.estado() != EstadoAlerta.REVISADA) {
            throw new ReglaNegocioException("Solo se puede cambiar una alerta al estado REVISADA");
        }
        String usuario = autenticacion == null ? "sistema" : autenticacion.getName();
        return aRecurso(alertaService.marcarRevisada(alertaId, usuario));
    }

    static AlertaResource aRecurso(Alerta a) {
        long dias = Duration.between(a.getFechaGeneracion(), LocalDateTime.now()).toDays();
        return new AlertaResource(a.getId(), a.getObraId(), a.getHospitalId(), a.getHospitalNombre(),
                a.getTipo().name(), a.getTipo().getEtiqueta(), a.getSeveridad().name(),
                a.getSeveridad().getEtiqueta(), a.getIndice(), a.getMensaje(), a.getEstado().name(),
                a.getFechaGeneracion(), dias, a.getFechaRevision(), a.getRevisadaPor());
    }
}

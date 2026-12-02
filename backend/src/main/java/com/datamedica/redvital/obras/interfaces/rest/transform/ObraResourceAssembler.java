package com.datamedica.redvital.obras.interfaces.rest.transform;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.entities.EtapaTramite;
import com.datamedica.redvital.obras.domain.model.entities.Evidencia;
import com.datamedica.redvital.obras.domain.model.entities.Mantenimiento;
import com.datamedica.redvital.obras.interfaces.rest.resources.*;

import java.time.LocalDate;

/** Convierte las entidades del dominio en recursos REST (DTO). */
public final class ObraResourceAssembler {

    private ObraResourceAssembler() {
    }

    public static ObraResource aRecurso(Obra o) {
        LocalDate hoy = LocalDate.now();
        return new ObraResource(o.getId(), o.getCui(), o.getHospital().getId(), o.getHospital().getNombre(),
                o.getHospital().getDistrito(), o.getHospital().getDiris(), o.getTipo().name(), o.getEstado().name(),
                o.getAvanceFisico(), o.getDiasRetraso(), o.getFechaFinEstimada(), o.getFechaFinActualizada(),
                o.getPresupuesto().getMontoAsignado(), o.getPresupuesto().getMontoEjecutado(),
                o.getPresupuesto().porcentajeEjecucion(),
                o.getEntidadResponsable().getContratista(), o.getEntidadResponsable().getSupervisor(),
                o.etapaActual().map(e -> e.getTipo().name()).orElse(null), o.diasEnTramite(hoy));
    }

    public static PresupuestoResource aPresupuesto(Obra o) {
        return new PresupuestoResource(o.getId(), o.getPresupuesto().getMontoAsignado(),
                o.getPresupuesto().getMontoEjecutado(), o.getPresupuesto().porcentajeEjecucion(),
                o.getAvanceFisico(), Math.round(o.desviacionPresupuestal() * 100.0) / 100.0);
    }

    public static EtapaResource aEtapa(EtapaTramite e) {
        return new EtapaResource(e.getId(), e.getTipo().name(), e.getTipo().getEtiqueta(), e.getFechaInicio(),
                e.getFechaFin(), e.diasEnEtapa(LocalDate.now()), e.estaAbierta(), e.getTipo().esTramite(),
                e.getResponsable(), e.getObservacion());
    }

    public static MantenimientoResource aMantenimiento(Mantenimiento m) {
        return new MantenimientoResource(m.getId(), m.getTipo().name(), m.getDescripcion(), m.getFecha(),
                m.getCosto(), m.getResponsable());
    }

    public static EvidenciaResource aEvidencia(Evidencia e) {
        return new EvidenciaResource(e.getId(), e.getNombreArchivo(), e.getTipoContenido(), e.getTamanoBytes(),
                e.getDescripcion(), e.getFechaCarga());
    }

    public static HospitalResource aHospital(Hospital h) {
        return new HospitalResource(h.getId(), h.getNombre(), h.getNombreCorto(), h.getDistrito(), h.getZona(),
                h.getDiris(), h.getNivel(), h.getPoblacion(), h.getProblemaPrincipal(), h.getMapaX(), h.getMapaY());
    }
}

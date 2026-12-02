package com.datamedica.redvital.obras.application.internal;

import com.datamedica.redvital.obras.application.commands.*;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.entities.EtapaTramite;
import com.datamedica.redvital.obras.domain.model.entities.Evidencia;
import com.datamedica.redvital.obras.domain.model.entities.Mantenimiento;
import com.datamedica.redvital.obras.domain.model.valueobjects.EntidadResponsable;
import com.datamedica.redvital.obras.domain.model.valueobjects.Presupuesto;
import com.datamedica.redvital.obras.domain.repositories.IHospitalRepository;
import com.datamedica.redvital.obras.domain.repositories.IObraRepository;
import com.datamedica.redvital.obras.domain.services.AlmacenamientoEvidencias;
import com.datamedica.redvital.obras.domain.services.ObservadorObra;
import com.datamedica.redvital.shared.domain.exceptions.ConflictoException;
import com.datamedica.redvital.shared.domain.exceptions.RecursoNoEncontradoException;
import com.datamedica.redvital.shared.domain.exceptions.ReglaNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Servicio de aplicación (lado comando) del contexto Gestión de Obras y Expedientes.
 * Orquesta el aggregate Obra y suscribe a los observadores antes de cada cambio.
 */
@Service
@Transactional
public class ObraCommandService {

    private static final Set<String> TIPOS_EVIDENCIA = Set.of("image/jpeg", "image/png", "application/pdf");

    private final IObraRepository obraRepository;
    private final IHospitalRepository hospitalRepository;
    private final List<ObservadorObra> observadores;
    private final AlmacenamientoEvidencias almacenamiento;

    public ObraCommandService(IObraRepository obraRepository, IHospitalRepository hospitalRepository,
                              List<ObservadorObra> observadores, AlmacenamientoEvidencias almacenamiento) {
        this.obraRepository = obraRepository;
        this.hospitalRepository = hospitalRepository;
        this.observadores = observadores;
        this.almacenamiento = almacenamiento;
    }

    public Obra crear(CrearObraCommand cmd) {
        Hospital hospital = hospitalRepository.buscarPorId(cmd.hospitalId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Hospital", cmd.hospitalId()));
        if (obraRepository.existePorCui(cmd.cui())) {
            throw new ConflictoException("Ya existe una obra registrada con el CUI " + cmd.cui());
        }
        BigDecimal ejecutado = cmd.montoEjecutado() == null ? BigDecimal.ZERO : cmd.montoEjecutado();
        Obra obra = new Obra(nuevoId(), cmd.cui(), hospital, cmd.tipo(), cmd.fechaFinEstimada(),
                new Presupuesto(cmd.montoAsignado(), ejecutado),
                new EntidadResponsable(cmd.contratista(), cmd.supervisor()));
        return obraRepository.guardar(obra);
    }

    public Obra actualizar(String obraId, ActualizarObraCommand cmd) {
        Obra obra = cargarConObservadores(obraId);
        obra.actualizarAvance(cmd.tipo(), cmd.avanceFisico(), cmd.diasRetraso(),
                cmd.fechaFinEstimada(), cmd.fechaFinActualizada());
        return obraRepository.guardar(obra);
    }

    /** Cambia el estado: el aggregate notifica a sus observadores (patrón Observer). */
    public Obra cambiarEstado(String obraId, CambiarEstadoCommand cmd) {
        Obra obra = cargarConObservadores(obraId);
        obra.cambiarEstado(cmd.estado());
        return obraRepository.guardar(obra);
    }

    public Obra asignarEntidadResponsable(String obraId, AsignarEntidadResponsableCommand cmd) {
        Obra obra = cargar(obraId);
        obra.asignarEntidadResponsable(cmd.contratista(), cmd.supervisor());
        return obraRepository.guardar(obra);
    }

    public Obra actualizarPresupuesto(String obraId, ActualizarPresupuestoCommand cmd) {
        Obra obra = cargarConObservadores(obraId);
        obra.actualizarPresupuesto(cmd.montoAsignado(), cmd.montoEjecutado());
        return obraRepository.guardar(obra);
    }

    public EtapaTramite registrarEtapa(String obraId, RegistrarEtapaCommand cmd) {
        Obra obra = cargar(obraId);
        EtapaTramite etapa = obra.registrarEtapa(cmd.tipo(), cmd.fechaInicio(), cmd.responsable(), cmd.observacion());
        obraRepository.guardar(obra);
        return etapa;
    }

    public Mantenimiento registrarMantenimiento(String obraId, RegistrarMantenimientoCommand cmd) {
        Obra obra = cargar(obraId);
        Mantenimiento m = obra.registrarMantenimiento(cmd.tipo(), cmd.descripcion(), cmd.fecha(),
                cmd.costo(), cmd.responsable());
        obraRepository.guardar(obra);
        return m;
    }

    public Evidencia adjuntarEvidencia(String obraId, AdjuntarEvidenciaCommand cmd) {
        if (cmd.tipoContenido() == null || !TIPOS_EVIDENCIA.contains(cmd.tipoContenido())) {
            throw new ReglaNegocioException("Formato no permitido. Solo se aceptan JPG, PNG o PDF");
        }
        if (cmd.tamanoBytes() <= 0) {
            throw new ReglaNegocioException("El archivo está vacío");
        }
        Obra obra = cargar(obraId);
        String ruta = almacenamiento.guardar(obraId, cmd.nombreArchivo(), cmd.contenido());
        Evidencia evidencia = obra.agregarEvidencia(cmd.nombreArchivo(), cmd.tipoContenido(), cmd.tamanoBytes(),
                ruta, cmd.descripcion());
        obraRepository.guardar(obra);
        return evidencia;
    }

    private Obra cargar(String obraId) {
        return obraRepository.buscarPorId(obraId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Obra", obraId));
    }

    private Obra cargarConObservadores(String obraId) {
        Obra obra = cargar(obraId);
        observadores.forEach(obra::suscribir);
        return obra;
    }

    private String nuevoId() {
        return "obra-" + UUID.randomUUID().toString().substring(0, 8);
    }
}

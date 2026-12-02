package com.datamedica.redvital.shared.infrastructure.seed;

import com.datamedica.redvital.iam.domain.model.aggregates.Usuario;
import com.datamedica.redvital.iam.domain.model.valueobjects.Rol;
import com.datamedica.redvital.iam.infrastructure.persistence.UsuarioRepository;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.*;
import com.datamedica.redvital.obras.domain.repositories.IHospitalRepository;
import com.datamedica.redvital.obras.domain.repositories.IObraRepository;
import com.datamedica.redvital.obras.domain.services.ObservadorObra;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Carga los 14 hospitales y obras de referencia de Lima Metropolitana, los usuarios de demostración
 * y ejecuta el Observer sobre cada obra para generar las alertas iniciales.
 */
@Component
public class DatosIniciales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final IHospitalRepository hospitalRepository;
    private final IObraRepository obraRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final List<ObservadorObra> observadores;
    private final ObjectMapper objectMapper;
    private final String passwordDemo;

    public DatosIniciales(IHospitalRepository hospitalRepository, IObraRepository obraRepository,
                          UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          List<ObservadorObra> observadores, ObjectMapper objectMapper,
                          @Value("${redvital.seed.password}") String passwordDemo) {
        this.hospitalRepository = hospitalRepository;
        this.obraRepository = obraRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.observadores = observadores;
        this.objectMapper = objectMapper;
        this.passwordDemo = passwordDemo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        cargarUsuarios();
        if (hospitalRepository.contar() > 0) {
            return;
        }
        Map<String, Hospital> hospitales = cargarHospitales();
        List<Obra> obras = cargarObras(hospitales);
        for (Obra obra : obras) {
            observadores.forEach(obra::suscribir);
            obra.notificar(obra.getEstado());
        }
        log.info("Datos iniciales: {} hospitales, {} obras", hospitales.size(), obras.size());
    }

    private void cargarUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }
        String hash = passwordEncoder.encode(passwordDemo);
        usuarioRepository.save(new Usuario("admin@redvital.pe", hash, "Administrador MINSA", Rol.ADMINISTRADOR, null));
        usuarioRepository.save(new Usuario("diris.centro@redvital.pe", hash, "Funcionario DIRIS Lima Centro",
                Rol.FUNCIONARIO_DIRIS, "Lima Centro"));
    }

    private Map<String, Hospital> cargarHospitales() throws IOException {
        Map<String, Hospital> mapa = new java.util.LinkedHashMap<>();
        for (HospitalSemilla s : leer("seed/hospitales.json", new TypeReference<List<HospitalSemilla>>() { })) {
            Hospital h = hospitalRepository.guardar(new Hospital(s.id(), s.name(), s.shortName(), s.district(),
                    s.zone(), s.diris(), s.level(), s.population(), s.mainIssue(), s.mapX(), s.mapY()));
            mapa.put(h.getId(), h);
        }
        return mapa;
    }

    private List<Obra> cargarObras(Map<String, Hospital> hospitales) throws IOException {
        LocalDate hoy = LocalDate.now();
        List<Obra> obras = new ArrayList<>();
        for (ObraSemilla s : leer("seed/obras.json", new TypeReference<List<ObraSemilla>>() { })) {
            Hospital hospital = hospitales.get(s.hospitalId());
            if (hospital == null) {
                continue;
            }
            TipoObra tipo = TipoObra.desdeEtiqueta(s.type());
            EstadoObra estado = EstadoObra.desdeEtiqueta(s.status());
            LocalDate estimada = LocalDate.parse(s.estimatedDate(), FECHA);
            LocalDate actualizada = LocalDate.parse(s.currentDate(), FECHA);
            Obra obra = new Obra(s.id(), s.cui(), hospital, tipo, estimada,
                    new Presupuesto(BigDecimal.valueOf(s.budgetAssigned()), BigDecimal.valueOf(s.budgetExecuted())),
                    new EntidadResponsable(s.contractor(), s.supervisor()));
            obra.actualizarAvance(tipo, s.progress(), s.daysDelay(), estimada, actualizada);
            registrarExpediente(obra, estado, hoy);
            if (estado != EstadoObra.EN_EJECUCION) {
                obra.cambiarEstado(estado);
            }
            if (tipo == TipoObra.MANTENIMIENTO_CORRECTIVO) {
                obra.registrarMantenimiento(TipoMantenimiento.CORRECTIVO,
                        "Reparación de instalaciones sanitarias y eléctricas del área intervenida",
                        hoy.minusDays(45), BigDecimal.valueOf(185000), s.supervisor());
            }
            obras.add(obraRepository.guardar(obra));
        }
        return obras;
    }

    /** Historial de etapas coherente con el estado actual de la obra. */
    private void registrarExpediente(Obra obra, EstadoObra estado, LocalDate hoy) {
        String resp = "DIRIS " + obra.getHospital().getDiris();
        switch (estado) {
            case TRAMITE_DETENIDO -> {
                obra.registrarEtapa(TipoEtapa.APROBACION_TECNICA, hoy.minusDays(260), "OPMI MINSA", null);
                obra.registrarEtapa(TipoEtapa.ASIGNACION_PRESUPUESTAL, hoy.minusDays(75), "OGPPM MINSA",
                        "Pendiente de certificación presupuestal");
            }
            case PARALIZADA, EN_ARBITRAJE -> {
                obra.registrarEtapa(TipoEtapa.APROBACION_TECNICA, hoy.minusDays(720), "OPMI MINSA", null);
                obra.registrarEtapa(TipoEtapa.ASIGNACION_PRESUPUESTAL, hoy.minusDays(640), "OGPPM MINSA", null);
                obra.registrarEtapa(TipoEtapa.LICITACION, hoy.minusDays(560), "OEC MINSA", null);
                obra.registrarEtapa(TipoEtapa.EJECUCION, hoy.minusDays(480), obra.getEntidadResponsable().getContratista(), null);
                obra.registrarEtapa(TipoEtapa.ADENDA, hoy.minusDays(estado == EstadoObra.PARALIZADA ? 120 : 100),
                        "Procuraduría MINSA", estado == EstadoObra.PARALIZADA
                                ? "Adenda legal en revisión" : "Controversia sometida a arbitraje");
            }
            default -> {
                obra.registrarEtapa(TipoEtapa.APROBACION_TECNICA, hoy.minusDays(420), "OPMI MINSA", null);
                obra.registrarEtapa(TipoEtapa.ASIGNACION_PRESUPUESTAL, hoy.minusDays(360), "OGPPM MINSA", null);
                obra.registrarEtapa(TipoEtapa.LICITACION, hoy.minusDays(300), "OEC MINSA", null);
                obra.registrarEtapa(TipoEtapa.EJECUCION, hoy.minusDays(230), resp, null);
            }
        }
    }

    private <T> T leer(String ruta, TypeReference<T> tipo) throws IOException {
        try (InputStream in = new ClassPathResource(ruta).getInputStream()) {
            return objectMapper.readValue(in, tipo);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record HospitalSemilla(String id, String name, String shortName, String district, String zone, String diris,
                           int mapX, int mapY, String mainIssue, String level, int population) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ObraSemilla(String id, String cui, String hospitalId, String type, int progress, int daysDelay,
                       String estimatedDate, String currentDate, long budgetAssigned, long budgetExecuted,
                       String contractor, String status, String supervisor) {
    }
}

package com.datamedica.redvital.obras;

import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.*;
import com.datamedica.redvital.shared.domain.exceptions.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObraTest {

    static Obra nuevaObra() {
        Hospital h = new Hospital("h1", "Hospital de Prueba", "H. Prueba", "Lima", "Centro", "Lima Centro",
                "III", 100000, "Prueba", 0, 0);
        return new Obra("obra-t1", "CUI-1234567", h, TipoObra.CONSTRUCCION, LocalDate.now().plusMonths(6),
                new Presupuesto(new BigDecimal("1000000"), new BigDecimal("500000")),
                new EntidadResponsable("Constructora SAC", "Ing. Prueba"));
    }

    @Test
    void notificaASusObservadoresAlCambiarDeEstado() {
        Obra obra = nuevaObra();
        List<EstadoObra> recibidos = new ArrayList<>();
        obra.suscribir((o, anterior) -> recibidos.add(anterior));

        obra.cambiarEstado(EstadoObra.PARALIZADA);

        assertThat(obra.getEstado()).isEqualTo(EstadoObra.PARALIZADA);
        assertThat(recibidos).containsExactly(EstadoObra.EN_EJECUCION);
    }

    @Test
    void alRegistrarUnaEtapaCierraLaAnterior() {
        Obra obra = nuevaObra();
        LocalDate hoy = LocalDate.now();
        obra.registrarEtapa(TipoEtapa.APROBACION_TECNICA, hoy.minusDays(100), "OPMI", null);
        obra.registrarEtapa(TipoEtapa.ASIGNACION_PRESUPUESTAL, hoy.minusDays(30), "OGPPM", null);

        assertThat(obra.getEtapas()).hasSize(2);
        assertThat(obra.getEtapas().get(0).getFechaFin()).isEqualTo(hoy.minusDays(30));
        assertThat(obra.etapaActual().orElseThrow().getTipo()).isEqualTo(TipoEtapa.ASIGNACION_PRESUPUESTAL);
        assertThat(obra.diasEnTramite(hoy)).isEqualTo(30);
    }

    @Test
    void laEtapaDeEjecucionNoSumaDiasDeTramite() {
        Obra obra = nuevaObra();
        obra.registrarEtapa(TipoEtapa.EJECUCION, LocalDate.now().minusDays(200), "Contratista", null);
        assertThat(obra.diasEnTramite(LocalDate.now())).isZero();
    }

    @Test
    void calculaLaDesviacionPresupuestal() {
        Obra obra = nuevaObra();
        obra.actualizarAvance(null, 30, 0, null, null);
        // 50 % ejecutado vs 30 % de avance físico
        assertThat(obra.desviacionPresupuestal()).isEqualTo(20.0);
    }

    @Test
    void elAvanceFisicoNoPuedeDisminuir() {
        Obra obra = nuevaObra();
        obra.actualizarAvance(null, 40, 0, null, null);
        assertThatThrownBy(() -> obra.actualizarAvance(null, 35, 0, null, null))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void unaEtapaNoPuedeIniciarAntesQueLaActual() {
        Obra obra = nuevaObra();
        obra.registrarEtapa(TipoEtapa.LICITACION, LocalDate.now().minusDays(10), null, null);
        assertThatThrownBy(() -> obra.registrarEtapa(TipoEtapa.EJECUCION, LocalDate.now().minusDays(20), null, null))
                .isInstanceOf(ReglaNegocioException.class);
    }
}

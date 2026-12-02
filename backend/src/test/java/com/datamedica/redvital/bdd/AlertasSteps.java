package com.datamedica.redvital.bdd;

import com.datamedica.redvital.alertas.application.internal.ServicioAlertas;
import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.EstadoAlerta;
import com.datamedica.redvital.alertas.domain.model.valueobjects.TipoAlerta;
import com.datamedica.redvital.alertas.domain.repositories.IAlertaRepository;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import com.datamedica.redvital.obras.domain.model.valueobjects.*;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Pasos de la HU04 – alertas con el patrón Observer. */
public class AlertasSteps {

    private final List<Alerta> alertas = new ArrayList<>();
    private final List<Alerta> notificadas = new ArrayList<>();
    private Obra obra;

    private final IAlertaRepository repositorioEnMemoria = new IAlertaRepository() {
        @Override
        public Alerta guardar(Alerta alerta) {
            alertas.add(alerta);
            return alerta;
        }

        @Override
        public Optional<Alerta> buscarPorId(Long id) {
            return Optional.empty();
        }

        @Override
        public List<Alerta> listar(EstadoAlerta estado) {
            return alertas;
        }

        @Override
        public boolean existePendiente(String obraId, TipoAlerta tipo) {
            return alertas.stream().anyMatch(a -> a.getObraId().equals(obraId) && a.getTipo() == tipo && a.estaPendiente());
        }
    };

    private final ServicioAlertas servicioAlertas = new ServicioAlertas(repositorioEnMemoria,
            new CalculadoraIndice(new IndicePonderado()), notificadas::add);

    @Dado("una obra en ejecución con {int} días de retraso y {int} % de avance físico")
    public void unaObraEnEjecucion(int diasRetraso, int avance) {
        Hospital h = new Hospital("bernales", "Hospital Sergio E. Bernales", "H. Bernales", "Comas", "Norte",
                "Lima Norte", "III", 260000, "", 0, 0);
        obra = new Obra("obra-bdd", "CUI-7654321", h, TipoObra.CONSTRUCCION, LocalDate.now().plusMonths(3),
                new Presupuesto(new BigDecimal("1000000"), new BigDecimal("450000")),
                new EntidadResponsable("Constructora SAC", "Ing. Supervisor"));
        obra.registrarEtapa(TipoEtapa.EJECUCION, LocalDate.now().minusDays(100), "Contratista", null);
        obra.actualizarAvance(null, avance, diasRetraso, null, null);
        obra.suscribir(servicioAlertas);
    }

    @Cuando("el estado de la obra cambia a {string}")
    public void elEstadoCambia(String estado) {
        obra.cambiarEstado(EstadoObra.valueOf(estado));
    }

    @Cuando("se registra un nuevo avance de la obra")
    public void seRegistraUnNuevoAvance() {
        obra.actualizarAvance(null, obra.getAvanceFisico() + 1, obra.getDiasRetraso(), null, null);
    }

    @Entonces("se genera una alerta pendiente de tipo {string}")
    public void seGeneraUnaAlerta(String tipo) {
        assertThat(alertas).hasSize(1);
        assertThat(alertas.get(0).getTipo()).isEqualTo(TipoAlerta.valueOf(tipo));
        assertThat(alertas.get(0).getEstado()).isEqualTo(EstadoAlerta.PENDIENTE);
    }

    @Y("se notifica al funcionario")
    public void seNotifica() {
        assertThat(notificadas).hasSize(1);
    }

    @Entonces("no se genera ninguna alerta")
    public void noSeGeneraNingunaAlerta() {
        assertThat(alertas).isEmpty();
    }
}

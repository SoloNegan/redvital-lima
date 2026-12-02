package com.datamedica.redvital.bdd;

import com.datamedica.redvital.evaluacion.application.internal.EvaluacionService;
import com.datamedica.redvital.evaluacion.application.internal.IndiceHospital;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Pasos de la HU03 – ranking de hospitales. */
public class RankingSteps {

    private final List<IndiceHospital> indices = new ArrayList<>();
    private List<IndiceHospital> ranking;

    @Dado("los siguientes hospitales con su índice de afectación")
    public void losSiguientesHospitales(DataTable tabla) {
        for (Map<String, String> fila : tabla.asMaps()) {
            String nombre = fila.get("hospital");
            double ia = Double.parseDouble(fila.get("indice").replace(',', '.'));
            int poblacion = Integer.parseInt(fila.get("poblacion"));
            Hospital h = new Hospital(nombre, nombre, nombre, "Lima", "Centro", "Lima Centro", "II", poblacion,
                    "", 0, 0);
            indices.add(new IndiceHospital(h, null,
                    new ResultadoIndice(ia, CalculadoraIndice.clasificar(ia), "prueba", Map.of()), 1));
        }
    }

    @Cuando("se genera el ranking")
    public void seGeneraElRanking() {
        ranking = indices.stream().sorted(EvaluacionService.ORDEN_RANKING).toList();
    }

    @Entonces("el orden del ranking es {string}")
    public void elOrdenDelRankingEs(String esperado) {
        List<String> nombres = ranking.stream().map(i -> i.hospital().getNombre()).toList();
        assertThat(String.join(", ", nombres)).isEqualTo(esperado);
    }
}

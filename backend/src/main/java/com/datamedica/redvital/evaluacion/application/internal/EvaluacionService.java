package com.datamedica.redvital.evaluacion.application.internal;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.obras.application.internal.HospitalQueryService;
import com.datamedica.redvital.obras.application.internal.ObraQueryService;
import com.datamedica.redvital.obras.domain.model.aggregates.Hospital;
import com.datamedica.redvital.obras.domain.model.aggregates.Obra;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Calcula el índice de afectación de cada hospital (HU02) y el ranking (HU03). */
@Service
@Transactional(readOnly = true)
public class EvaluacionService {

    /** Orden del ranking: mayor índice primero; a igual índice, mayor población afectada. */
    public static final Comparator<IndiceHospital> ORDEN_RANKING = Comparator
            .comparingDouble((IndiceHospital i) -> i.resultado().indice()).reversed()
            .thenComparing(Comparator.comparingInt((IndiceHospital i) -> i.hospital().getPoblacion()).reversed());

    private final HospitalQueryService hospitalQueryService;
    private final ObraQueryService obraQueryService;
    private final CalculadoraIndice calculadora;

    public EvaluacionService(HospitalQueryService hospitalQueryService, ObraQueryService obraQueryService,
                             CalculadoraIndice calculadora) {
        this.hospitalQueryService = hospitalQueryService;
        this.obraQueryService = obraQueryService;
        this.calculadora = calculadora;
    }

    public ResultadoIndice evaluarObra(Obra obra) {
        return calculadora.evaluar(IndicadoresObraMapper.desde(obra, LocalDate.now()));
    }

    public IndiceHospital indiceDeHospital(String hospitalId) {
        return calcular(hospitalQueryService.obtener(hospitalId));
    }

    public List<IndiceHospital> ranking(String diris) {
        return hospitalQueryService.listar(diris, null).stream()
                .map(this::calcular)
                .sorted(ORDEN_RANKING)
                .toList();
    }

    private IndiceHospital calcular(Hospital hospital) {
        List<Obra> obras = obraQueryService.listarPorHospital(hospital.getId());
        Obra peor = null;
        ResultadoIndice mejorResultado = ResultadoIndice.sinObras();
        for (Obra obra : obras) {
            ResultadoIndice r = evaluarObra(obra);
            if (peor == null || r.indice() > mejorResultado.indice()) {
                peor = obra;
                mejorResultado = r;
            }
        }
        return new IndiceHospital(hospital, peor, mejorResultado, obras.size());
    }
}

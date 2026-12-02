package com.datamedica.redvital.alertas.interfaces.rest.resources;

import java.time.LocalDateTime;

public record AlertaResource(Long id, String obraId, String hospitalId, String hospital, String tipo,
                             String tipoEtiqueta, String severidad, String criticidad, double indice,
                             String mensaje, String estado, LocalDateTime fechaGeneracion,
                             long diasDesdeGeneracion, LocalDateTime fechaRevision, String revisadaPor) {
}

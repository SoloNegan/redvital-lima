package com.datamedica.redvital.obras.interfaces.rest.resources;

import java.time.LocalDateTime;

public record EvidenciaResource(Long id, String nombreArchivo, String tipoContenido, long tamanoBytes,
                                String descripcion, LocalDateTime fechaCarga) {
}

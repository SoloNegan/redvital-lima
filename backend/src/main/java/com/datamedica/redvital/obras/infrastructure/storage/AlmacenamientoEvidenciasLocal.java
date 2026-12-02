package com.datamedica.redvital.obras.infrastructure.storage;

import com.datamedica.redvital.obras.domain.services.AlmacenamientoEvidencias;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Adaptador que guarda las evidencias en disco, separado de la base de datos (RNF de respaldo).
 * Puede sustituirse por un adaptador S3 sin cambiar el dominio.
 */
@Component
public class AlmacenamientoEvidenciasLocal implements AlmacenamientoEvidencias {

    private final Path raiz;

    public AlmacenamientoEvidenciasLocal(@Value("${redvital.evidencias.directorio:./data/evidencias}") String directorio) {
        this.raiz = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(String obraId, String nombreArchivo, InputStream contenido) {
        String limpio = nombreArchivo == null ? "archivo" : nombreArchivo.replaceAll("[^A-Za-z0-9._-]", "_");
        Path destino = raiz.resolve(obraId).resolve(UUID.randomUUID().toString().substring(0, 8) + "_" + limpio).normalize();
        if (!destino.startsWith(raiz)) {
            throw new IllegalArgumentException("Nombre de archivo no permitido");
        }
        try {
            Files.createDirectories(destino.getParent());
            Files.copy(contenido, destino, StandardCopyOption.REPLACE_EXISTING);
            return raiz.relativize(destino).toString().replace('\\', '/');
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la evidencia", e);
        }
    }
}

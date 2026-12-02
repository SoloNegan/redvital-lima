package com.datamedica.redvital.iam.interfaces.rest.resources;

public record TokenResource(String token, String tipo, long expiraEnSegundos, UsuarioResource usuario) {

    public record UsuarioResource(Long id, String email, String nombreCompleto, String rol, String diris) {
    }
}

package com.datamedica.redvital.iam.interfaces.rest;

import com.datamedica.redvital.iam.application.internal.AutenticacionService;
import com.datamedica.redvital.iam.domain.model.aggregates.Usuario;
import com.datamedica.redvital.iam.interfaces.rest.resources.LoginResource;
import com.datamedica.redvital.iam.interfaces.rest.resources.TokenResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión con JWT")
public class AuthController {

    private final AutenticacionService autenticacionService;

    public AuthController(AutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Autentica al funcionario y devuelve un token JWT")
    public TokenResource login(@Valid @RequestBody LoginResource r) {
        AutenticacionService.Sesion sesion = autenticacionService.iniciarSesion(r.email(), r.password());
        Usuario u = sesion.usuario();
        return new TokenResource(sesion.token().valor(), "Bearer", sesion.token().expiraEnSegundos(),
                new TokenResource.UsuarioResource(u.getId(), u.getEmail(), u.getNombreCompleto(),
                        u.getRol().name(), u.getDiris()));
    }
}

package com.datamedica.redvital.iam.application.internal;

import com.datamedica.redvital.iam.domain.model.aggregates.Usuario;
import com.datamedica.redvital.iam.infrastructure.persistence.UsuarioRepository;
import com.datamedica.redvital.iam.infrastructure.security.TokenService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Autentica al funcionario con BCrypt y le emite un JWT. */
@Service
@Transactional(readOnly = true)
public class AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AutenticacionService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Sesion iniciarSesion(String email, String password) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        return new Sesion(usuario, tokenService.generar(usuario));
    }

    public record Sesion(Usuario usuario, TokenService.TokenEmitido token) {
    }
}

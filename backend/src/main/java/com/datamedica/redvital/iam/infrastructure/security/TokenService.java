package com.datamedica.redvital.iam.infrastructure.security;

import com.datamedica.redvital.iam.domain.model.aggregates.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Emite los JWT firmados con HS256. */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Duration vigencia;

    public TokenService(JwtEncoder encoder, @Value("${redvital.jwt.expiracion-horas:8}") long horas) {
        this.encoder = encoder;
        this.vigencia = Duration.ofHours(horas);
    }

    public TokenEmitido generar(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(vigencia);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("redvital-api")
                .issuedAt(ahora)
                .expiresAt(expira)
                .subject(usuario.getEmail())
                .claim("nombre", usuario.getNombreCompleto())
                .claim("roles", List.of(usuario.getRol().name()))
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new TokenEmitido(token, vigencia.toSeconds());
    }

    public record TokenEmitido(String valor, long expiraEnSegundos) {
    }
}

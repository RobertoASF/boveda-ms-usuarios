package cl.boveda.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import cl.boveda.usuarios.soporte.Datos;

class TokenServiceTest {

    private final SecretKey clave = new SecretKeySpec(
        "clave-de-pruebas-boveda-mitica-con-32-bytes".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    private final TokenService servicio = new TokenService(new NimbusJwtEncoder(new ImmutableSecret<>(clave)), 2);

    @Test
    void elTokenLlevaIdNombreYRol() {
        String token = servicio.generar(Datos.usuario(9L, "ana", "MODERADOR"));

        Jwt jwt = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build().decode(token);

        assertThat(jwt.getSubject()).isEqualTo("9");
        assertThat(jwt.getClaimAsString("nombre")).isEqualTo("ana");
        assertThat(jwt.getClaimAsString("rol")).isEqualTo("MODERADOR");
        assertThat(jwt.getExpiresAt()).isAfter(jwt.getIssuedAt());
    }

    @Test
    void informaLaVigenciaEnSegundos() {
        assertThat(servicio.segundosVigencia()).isEqualTo(7200);
    }
}

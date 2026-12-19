package cl.boveda.usuarios.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import cl.boveda.usuarios.entity.Usuario;

@Service
public class TokenService {

    private final JwtEncoder codificador;
    private final long horasVigencia;

    public TokenService(JwtEncoder codificador, @Value("${seguridad.jwt.horas:8}") long horasVigencia) {
        this.codificador = codificador;
        this.horasVigencia = horasVigencia;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("boveda-ms-usuarios")
            .issuedAt(ahora)
            .expiresAt(ahora.plus(horasVigencia, ChronoUnit.HOURS))
            .subject(usuario.getId().toString())
            .claim("nombre", usuario.getNombreUsuario())
            .claim("rol", usuario.getRol().getNombre())
            .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    public long segundosVigencia() {
        return horasVigencia * 3600;
    }
}

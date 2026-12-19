package cl.boveda.usuarios.config;

import javax.crypto.SecretKey;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/** Solo ms-usuarios emite tokens; el resto de los microservicios únicamente los valida. */
@Configuration
public class EmisorTokenConfig {

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveSecreta) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveSecreta));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

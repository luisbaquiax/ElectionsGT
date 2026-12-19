package com.luisbaquiax.electionsgt.modules.shared.internal.config.security;

import com.luisbaquiax.electionsgt.modules.shared.application.api.security.PropiedadesJwt;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/** Firma y validación HS256 de los tokens propios. La emisión pertenece a users. */
@Configuration
@EnableConfigurationProperties(PropiedadesJwt.class)
class ConfiguracionJwt {

    private static final int BYTES_MINIMOS = 32;

    @Bean
    JwtEncoder codificadorJwt(PropiedadesJwt propiedades) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveSecreta(propiedades)));
    }

    /** Valida firma, vigencia y emisor. */
    @Bean
    JwtDecoder decodificadorJwt(PropiedadesJwt propiedades) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder
                .withSecretKey(claveSecreta(propiedades))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decodificador.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(propiedades.emisor()));
        return decodificador;
    }

    /** Convierte el claim {@code roles} en autoridades con prefijo {@code ROLE_}. */
    @Bean
    JwtAuthenticationConverter convertidorDeRoles() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("roles");
        autoridades.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    private static SecretKey claveSecreta(PropiedadesJwt propiedades) {
        byte[] bytes = propiedades.secreto().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < BYTES_MINIMOS)
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}

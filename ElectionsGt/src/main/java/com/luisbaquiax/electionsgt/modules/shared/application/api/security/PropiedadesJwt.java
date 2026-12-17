package com.luisbaquiax.electionsgt.modules.shared.application.api.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.seguridad.jwt.*}.
 *
 * @param secreto    texto UTF-8 de al menos 32 bytes para firmar con HS256
 * @param emisor     claim {@code iss}, que también se exige al validar
 * @param expiracion vigencia del token, por ejemplo {@code 1h}
 */
@Validated
@ConfigurationProperties(prefix = "app.seguridad.jwt")
public record PropiedadesJwt(
        @NotBlank String secreto,
        @NotBlank String emisor,
        @NotNull @DurationMin(minutes = 1) Duration expiracion) {

    @Override
    public String toString() {
        return "PropiedadesJwt[emisor=" + emisor + ", expiracion=" + expiracion + "]";
    }
}

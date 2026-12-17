package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Obtiene el CUI del token; nunca del cuerpo ni de la URL. */
public final class CiudadanoHttp {

    private CiudadanoHttp() {
    }

    public static Cui desde(JwtAuthenticationToken autenticacion) {
        String cui = autenticacion.getToken().getClaimAsString("cui");
        if (cui == null)
            throw new UnauthenticatedException(
                    "token-invalido",
                    "El token no identifica al ciudadano.");
        return new Cui(cui);
    }
}

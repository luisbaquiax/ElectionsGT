package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.Solicitante;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Obtiene al solicitante del token; nunca del cuerpo ni de la URL. */
public final class SolicitanteHttp {

    private static final String ROL_CIUDADANO = "ROLE_CIUDADANO";

    private SolicitanteHttp() {
    }

    public static Solicitante desde(JwtAuthenticationToken autenticacion) {
        boolean ciudadano = autenticacion.getAuthorities().stream()
                .anyMatch(rol -> ROL_CIUDADANO.equals(rol.getAuthority()));
        String cui = autenticacion.getToken().getClaimAsString("cui");
        // Sin CUI no se podrían limitar sus solicitudes.
        if (ciudadano && cui == null)
            throw new UnauthenticatedException(
                    "token-invalido",
                    "El token no identifica al ciudadano.");
        return new Solicitante(
                Long.parseLong(autenticacion.getToken().getSubject()),
                ciudadano ? new Cui(cui) : null,
                !ciudadano);
    }
}

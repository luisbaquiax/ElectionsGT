package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.ciudadano;

import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

/** Puede llamar a RENAP: no debe usarse dentro de una transacción. */
@Component
@RequiredArgsConstructor
public class VerificadorCiudadano {

    private static final int MAYORIA_DE_EDAD = 18;

    private final ICiudadanoLookup ciudadanos;

    /** Comprueba que exista, esté habilitado y sea mayor de edad el día de la jornada. */
    public CiudadanoResumen verificar(Cui cui, Instant inicioJornada) {
        CiudadanoResumen ciudadano = ciudadanos.buscarPorCui(cui)
                .orElseThrow(() -> new BusinessRuleException(
                        "ciudadano-no-encontrado",
                        "El CUI no existe en el registro de ciudadanos."));
        if (!ciudadano.habilitado())
            throw new BusinessRuleException(
                    "ciudadano-inhabilitado",
                    "El ciudadano está inhabilitado en el registro de ciudadanos.");
        LocalDate jornada = HoraGuatemala.desde(inicioJornada).toLocalDate();
        if (ciudadano.fechaNacimiento().plusYears(MAYORIA_DE_EDAD).isAfter(jornada))
            throw new BusinessRuleException(
                    "ciudadano-menor-de-edad",
                    "El ciudadano no tendrá 18 años al inicio de la jornada.");
        return ciudadano;
    }
}

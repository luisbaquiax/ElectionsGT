package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.participacion;

import com.luisbaquiax.electionsgt.modules.voting.application.FiltroAmbito;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import jakarta.validation.constraints.Pattern;

/** Sin nivel, usa el del filtro más específico; sin filtros, NACIONAL. */
record FiltroParticipacionRequest(
        @Pattern(
                regexp = "NACIONAL|DEPARTAMENTAL|MUNICIPAL",
                message = "Use NACIONAL, DEPARTAMENTAL o MUNICIPAL.")
        String nivel,

        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {

    FiltroAmbito aFiltro() {
        return new FiltroAmbito(aNivel(), departamento, municipio);
    }

    private Nivel aNivel() {
        if (nivel != null)
            return Nivel.valueOf(nivel);
        if (municipio != null)
            return Nivel.MUNICIPAL;
        return departamento != null ? Nivel.DEPARTAMENTAL : Nivel.NACIONAL;
    }
}

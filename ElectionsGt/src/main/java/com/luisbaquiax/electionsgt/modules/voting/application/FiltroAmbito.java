package com.luisbaquiax.electionsgt.modules.voting.application;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;

/** Ámbitos pedidos. Departamento y municipio nulos no filtran. */
public record FiltroAmbito(Nivel nivel, String departamento, String municipio) {

    public boolean admite(String otroDepartamento, String otroMunicipio) {
        return (departamento == null || departamento.equals(otroDepartamento))
                && (municipio == null || municipio.equals(otroMunicipio));
    }
}

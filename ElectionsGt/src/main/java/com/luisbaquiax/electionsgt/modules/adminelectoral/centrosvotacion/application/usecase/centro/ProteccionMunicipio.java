package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Un municipio con candidaturas a alcaldía activas no puede quedarse sin centros. */
@Component
@RequiredArgsConstructor
public class ProteccionMunicipio {

    private final ICentroRepository centros;
    private final ICandidaturaConsulta candidaturas;

    /** Requiere la elección bloqueada en exclusiva. */
    public void exigirQuePuedaRetirarse(Centro centro) {
        if (!centros.hayOtroEnMunicipio(centro)
                && candidaturas.hayAlcaldiaActiva(centro.eleccionId(), centro.municipio()))
            throw new ConflictException(
                    "centro-requerido",
                    "Es el único centro de un municipio con candidaturas a alcaldía activas.");
    }
}

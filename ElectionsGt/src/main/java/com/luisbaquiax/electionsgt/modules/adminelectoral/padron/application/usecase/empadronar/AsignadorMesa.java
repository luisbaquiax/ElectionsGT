package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.usecase.empadronar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Criterio: la mesa con más lugares libres del municipio y, en empate, la de menor id. */
@Component
@RequiredArgsConstructor
class AsignadorMesa {

    private final ICentroRepository centros;
    private final IMesaRepository mesas;
    private final IPadronRepository padron;

    /** Ocupa un lugar y devuelve el id de su mesa. Requiere una transacción abierta. */
    long asignar(long eleccionId, Cui ciudadano, String municipio) {
        if (!centros.municipiosConCentros(eleccionId).contains(municipio))
            throw new BusinessRuleException(
                    "municipio-sin-centros",
                    "Su municipio de residencia no tiene centros de votación en la elección.");

        Optional<Long> mesa = mesas.buscarConMasLugares(eleccionId, municipio);
        while (mesa.isPresent()) {
            if (mesas.ocuparLugar(mesa.get()))
                return mesa.get();
            // Otra petición tomó el último lugar de esa mesa.
            mesa = mesas.buscarConMasLugares(eleccionId, municipio);
        }
        // El último lugar pudo ocuparlo otra petición simultánea del mismo ciudadano.
        if (padron.existe(eleccionId, ciudadano))
            throw EmpadronarUseCase.yaEmpadronado();
        throw new ConflictException(
                "sin-cupo",
                "Las mesas de su municipio de residencia están llenas.");
    }
}

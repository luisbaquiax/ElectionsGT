package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
class PadronApi implements IPadronLookup {

    private final IPadronRepository padron;

    @Override
    public Optional<EmpadronamientoResumen> buscar(long eleccionId, Cui ciudadano) {
        return padron.buscar(eleccionId, ciudadano)
                .map(EmpadronamientoDetalle::empadronamiento)
                .map(empadronamiento -> new EmpadronamientoResumen(
                        empadronamiento.id(),
                        empadronamiento.municipio(),
                        empadronamiento.mesaId()));
    }

    @Override
    public List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId) {
        return padron.contarPorMunicipio(eleccionId);
    }
}

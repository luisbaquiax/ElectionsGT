package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarparticipacion.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.TurnoutNotAvailableException;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ParticipacionAmbito;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.BuscadorEleccion;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.Paginacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ConsultarParticipacionUseCase {

    private final BuscadorEleccion elecciones;
    private final IPadronLookup padron;
    private final IPapeletaRepository papeletas;

    @Transactional(readOnly = true)
    public Pagina<ConsultarParticipacionResult> ejecutar(ConsultarParticipacionQuery query) {
        EleccionResumen eleccion = elecciones.buscar(query.eleccion());
        if (eleccion.estado().compareTo(EstadoEleccion.ABIERTA) < 0)
            throw new TurnoutNotAvailableException();
        List<ParticipacionAmbito> ambitos = sumar(
                query.nivel(),
                padron.contarPorMunicipio(eleccion.id()),
                papeletas.contarPorMunicipio(eleccion.id()))
                .stream()
                .filter(ambito -> query.admite(ambito.departamento(), ambito.municipio()))
                .toList();
        return Paginacion.cortar(ambitos, query.pagina())
                .convertir(ConsultarParticipacionResult::desde);
    }

    /** Un elemento por ámbito, en orden de código. */
    private static Collection<ParticipacionAmbito> sumar(
            Nivel nivel,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> votos) {

        Map<String, ParticipacionAmbito> ambitos = new TreeMap<>();
        for (EmpadronadosMunicipio fila : municipios) {
            ParticipacionAmbito vacio = switch (nivel) {
                case NACIONAL -> ambito(nivel, null, null);
                case DEPARTAMENTAL -> ambito(nivel, fila.departamento(), null);
                case MUNICIPAL -> ambito(nivel, fila.departamento(), fila.municipio());
            };
            String clave = vacio.departamento() + "-" + vacio.municipio();
            ambitos.put(clave, ambitos.getOrDefault(clave, vacio).sumar(
                    fila.empadronados(),
                    votos.getOrDefault(fila.municipio(), 0L)));
        }
        return ambitos.values();
    }

    private static ParticipacionAmbito ambito(
            Nivel nivel,
            String departamento,
            String municipio) {

        return new ParticipacionAmbito(nivel, departamento, municipio, 0, 0);
    }
}

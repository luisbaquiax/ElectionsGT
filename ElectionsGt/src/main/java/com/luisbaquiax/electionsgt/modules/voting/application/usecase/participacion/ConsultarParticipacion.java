package com.luisbaquiax.electionsgt.modules.voting.application.usecase.participacion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.FiltroAmbito;
import com.luisbaquiax.electionsgt.modules.voting.application.Paginacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ParticipacionAmbito;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ConsultarParticipacion {

    private final IEleccionLookup elecciones;
    private final IPadronLookup padron;
    private final IPapeletaRepository papeletas;

    @Transactional(readOnly = true)
    public Pagina<ParticipacionAmbito> listar(
            String codigoEleccion,
            FiltroAmbito filtro,
            SolicitudPagina solicitud) {

        EleccionResumen eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(ErroresVotacion::eleccionNoEncontrada);
        if (eleccion.estado().compareTo(EstadoEleccion.ABIERTA) < 0)
            throw new ConflictException(
                    "participacion-no-disponible",
                    "La participación se consulta desde la apertura de la elección.");

        List<ParticipacionAmbito> ambitos = sumar(
                filtro.nivel(),
                padron.contarPorMunicipio(eleccion.id()),
                papeletas.contarPorMunicipio(eleccion.id()))
                .stream()
                .filter(ambito -> filtro.admite(ambito.departamento(), ambito.municipio()))
                .toList();
        return Paginacion.cortar(ambitos, solicitud);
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

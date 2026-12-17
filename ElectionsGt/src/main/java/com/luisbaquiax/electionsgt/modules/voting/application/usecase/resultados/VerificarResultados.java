package com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.Paginacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Conteo;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.TotalAmbito;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Vuelve a contar las papeletas y las compara con el escrutinio guardado. */
@Service
@RequiredArgsConstructor
public class VerificarResultados {

    private final IEleccionLookup elecciones;
    private final IPadronLookup padron;
    private final IParticipacionRepository participaciones;
    private final IPapeletaRepository papeletas;
    private final IResultadoRepository resultados;

    @Transactional(readOnly = true)
    public Verificacion verificar(String codigoEleccion, SolicitudPagina solicitud) {
        EleccionResumen eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(ErroresVotacion::eleccionNoEncontrada);
        Publicacion publicacion = resultados.buscar(eleccion.id())
                .orElseThrow(ErroresVotacion::escrutinioNoDisponible);

        Map<String, Long> aceptadas = papeletas.contarPorMunicipio(eleccion.id());
        long total = aceptadas.values().stream().mapToLong(Long::longValue).sum();
        long votantes = participaciones.contar(eleccion.id());
        List<TotalAmbito> ambitos = comparar(
                resultados.listar(eleccion.id(), FiltroResultados.todos()),
                padron.contarPorMunicipio(eleccion.id()),
                aceptadas);
        return new Verificacion(
                publicacion.estado(),
                votantes,
                total,
                votantes == total && ambitos.stream().allMatch(TotalAmbito::coincide),
                Paginacion.cortar(ambitos, solicitud));
    }

    private static List<TotalAmbito> comparar(
            List<Conteo> conteos,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> aceptadas) {

        // La clave es el ámbito con sus papeletas y sin votos.
        Map<TotalAmbito, Long> votos = new LinkedHashMap<>();
        for (Conteo conteo : conteos)
            votos.merge(
                    new TotalAmbito(
                            conteo.cargo(),
                            conteo.nivel(),
                            conteo.departamento(),
                            conteo.municipio(),
                            papeletasDe(conteo, municipios, aceptadas),
                            0),
                    conteo.votos(),
                    Long::sum);
        return votos.entrySet().stream()
                .map(entrada -> conVotos(entrada.getKey(), entrada.getValue()))
                .toList();
    }

    private static long papeletasDe(
            Conteo conteo,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> aceptadas) {

        return municipios.stream()
                .filter(fila -> conteo.departamento() == null
                        || conteo.departamento().equals(fila.departamento()))
                .filter(fila -> conteo.municipio() == null
                        || conteo.municipio().equals(fila.municipio()))
                .mapToLong(fila -> aceptadas.getOrDefault(fila.municipio(), 0L))
                .sum();
    }

    private static TotalAmbito conVotos(TotalAmbito ambito, long votos) {
        return new TotalAmbito(
                ambito.cargo(),
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.papeletas(),
                votos);
    }
}

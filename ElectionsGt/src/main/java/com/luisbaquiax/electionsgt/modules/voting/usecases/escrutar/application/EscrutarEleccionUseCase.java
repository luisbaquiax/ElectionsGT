package com.luisbaquiax.electionsgt.modules.voting.usecases.escrutar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Conteo;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.VotosMunicipio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Consolida los votos por cargo, candidatura y ámbito al cerrar la elección. */
@Service
@RequiredArgsConstructor
public class EscrutarEleccionUseCase {

    private final IPadronLookup padron;
    private final ICandidaturaLookup candidaturas;
    private final IPapeletaRepository papeletas;
    private final IResultadoRepository resultados;

    /** Exige la transacción del cierre: si algo falla, la elección sigue ABIERTA. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(EscrutarEleccionCommand command) {
        long eleccionId = command.eleccionId();
        Map<String, String> departamentos = padron.contarPorMunicipio(eleccionId).stream()
                .collect(Collectors.toMap(
                        EmpadronadosMunicipio::municipio,
                        EmpadronadosMunicipio::departamento));

        // La clave es el conteo con cero votos.
        Map<Conteo, Long> votos = new LinkedHashMap<>();
        incluirEnCero(votos, departamentos, candidaturas.listarAprobadas(eleccionId));
        for (VotosMunicipio fila : papeletas.contarSelecciones(eleccionId))
            sumar(votos, departamentos.get(fila.municipio()), fila);

        resultados.guardarEscrutinio(
                Publicacion.escrutada(eleccionId, command.cerradaEn()),
                votos.entrySet().stream()
                        .map(entrada -> conVotos(entrada.getKey(), entrada.getValue()))
                        .toList());
    }

    /** Las candidaturas y los blancos sin votos también aparecen en los resultados. */
    private static void incluirEnCero(
            Map<Conteo, Long> votos,
            Map<String, String> departamentos,
            List<CandidaturaResumen> aprobadas) {

        departamentos.forEach((municipio, departamento) -> {
            for (Cargo cargo : Cargo.values())
                sumar(votos, departamento, new VotosMunicipio(cargo, municipio, null, 0));
            for (CandidaturaResumen candidatura : aprobadas)
                if (candidatura.cargo() == Cargo.PRESIDENCIA
                        || municipio.equals(candidatura.municipio()))
                    sumar(votos, departamento, new VotosMunicipio(
                            candidatura.cargo(), municipio, candidatura.id(), 0));
        });
    }

    /** La alcaldía solo se cuenta en su municipio; la presidencia, en los tres niveles. */
    private static void sumar(
            Map<Conteo, Long> votos,
            String departamento,
            VotosMunicipio fila) {

        votos.merge(
                enCero(fila, Nivel.MUNICIPAL, departamento, fila.municipio()),
                fila.votos(),
                Long::sum);
        if (fila.cargo() == Cargo.ALCALDIA)
            return;
        votos.merge(
                enCero(fila, Nivel.DEPARTAMENTAL, departamento, null),
                fila.votos(),
                Long::sum);
        votos.merge(enCero(fila, Nivel.NACIONAL, null, null), fila.votos(), Long::sum);
    }

    private static Conteo enCero(
            VotosMunicipio fila,
            Nivel nivel,
            String departamento,
            String municipio) {

        return new Conteo(
                fila.cargo(),
                nivel,
                departamento,
                municipio,
                fila.candidaturaId(),
                0);
    }

    private static Conteo conVotos(Conteo conteo, long votos) {
        return new Conteo(
                conteo.cargo(),
                conteo.nivel(),
                conteo.departamento(),
                conteo.municipio(),
                conteo.candidaturaId(),
                votos);
    }
}

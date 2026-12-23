package com.luisbaquiax.electionsgt.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.electionsgt.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.electionsgt.modules.voting.application.readmodel.ResultadosPublicados;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.LectorResultados;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Genera el PDF. Se entrega por la misma ruta que la consulta, según la cabecera Accept: su
 * endpoint es {@code ConsultarResultadosEndpoint}.
 */
@Service
@RequiredArgsConstructor
public class ExportarResultadosUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(ExportarResultadosUseCase.class);

    private final LectorResultados lector;
    private final ITerritorioLookup territorios;
    private final IResultadosPdf pdf;

    // Sin @Transactional a propósito: consulta los territorios en RENAP (ADR 0004).
    // La lectura de resultados abre su propia transacción de solo lectura.
    public ExportarResultadosResult ejecutar(ExportarResultadosQuery query) {
        ResultadosPublicados resultados = lector.definitivos(query.eleccion(), query.filtro());
        return new ExportarResultadosResult(
                pdf.generar(resultados, nombres(resultados.ambitos())));
    }

    /** Si el registro falla, el PDF se entrega con los códigos que falten por nombrar. */
    private Map<String, String> nombres(List<ResultadoAmbito> ambitos) {
        Map<String, String> nombres = new HashMap<>();
        List<String> usados = ambitos.stream()
                .map(ResultadoAmbito::departamento)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (usados.isEmpty())
            return nombres;
        try {
            for (DepartamentoResumen departamento : territorios.listarDepartamentos())
                nombres.put(departamento.codigo(), departamento.nombre());
            for (String departamento : usados)
                territorios.listarMunicipios(departamento).forEach(municipio ->
                        nombres.put(municipio.codigo(), municipio.nombre()));
        } catch (ExternalServiceException ex) {
            LOG.warn("PDF de resultados sin nombres de territorios: {}", ex.getCode());
        }
        return nombres;
    }
}

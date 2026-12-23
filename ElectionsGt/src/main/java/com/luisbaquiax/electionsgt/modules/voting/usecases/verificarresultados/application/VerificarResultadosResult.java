package com.luisbaquiax.electionsgt.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.TotalAmbito;

/**
 * Totales para el administrador, sin votos por candidatura.
 *
 * @param coincide participaciones, papeletas y votos contados cuadran en todos los ámbitos
 */
public record VerificarResultadosResult(
        EstadoPublicacion estado,
        long participaciones,
        long papeletas,
        boolean coincide,
        Pagina<TotalAmbito> ambitos) {
}

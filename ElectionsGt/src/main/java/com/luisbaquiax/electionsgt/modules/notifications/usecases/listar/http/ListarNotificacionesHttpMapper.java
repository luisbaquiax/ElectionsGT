package com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.http;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.application.ListarNotificacionesQuery;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.application.ListarNotificacionesResult;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarNotificacionesHttpMapper {

    private ListarNotificacionesHttpMapper() {
    }

    static ListarNotificacionesQuery aQuery(
            ListarNotificacionesRequest request,
            SolicitudPagina pagina) {
        EstadoEnvio estado = request.estado() == null
                ? null
                : EstadoEnvio.valueOf(request.estado());
        return new ListarNotificacionesQuery(estado, pagina);
    }

    static ListarNotificacionesResponse aResponse(ListarNotificacionesResult result) {
        return new ListarNotificacionesResponse(
                result.id(),
                result.destinatario(),
                result.tramite(),
                result.referenciaId(),
                result.estadoTramite(),
                result.motivo(),
                result.estado(),
                result.intentos(),
                result.ultimoError(),
                HoraGuatemala.desde(result.creadaEn()),
                result.enviadaEn() == null ? null : HoraGuatemala.desde(result.enviadaEn()));
    }
}

package com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.http;

import com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.application.ReintentarNotificacionResult;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

/** Traduce el resultado a la respuesta HTTP. */
final class ReintentarNotificacionHttpMapper {

    private ReintentarNotificacionHttpMapper() {
    }

    static ReintentarNotificacionResponse aResponse(ReintentarNotificacionResult result) {
        return new ReintentarNotificacionResponse(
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

package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;

public record DescargarDocumentoCandidaturaQuery(long id, Solicitante solicitante) {
}

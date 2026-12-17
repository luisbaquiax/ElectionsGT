package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Paginacion {

    private Paginacion() {
    }

    static PageRequest pedir(SolicitudPagina solicitud, Sort orden) {
        return PageRequest.of(solicitud.pagina(), solicitud.tamano(), orden);
    }

    static <T> Pagina<T> convertir(Page<T> pagina) {
        return new Pagina<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements());
    }
}

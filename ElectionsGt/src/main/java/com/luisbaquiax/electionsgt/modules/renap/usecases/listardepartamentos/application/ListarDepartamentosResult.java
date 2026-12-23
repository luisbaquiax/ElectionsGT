package com.luisbaquiax.electionsgt.modules.renap.usecases.listardepartamentos.application;

import com.luisbaquiax.electionsgt.modules.renap.application.api.DepartamentoResumen;

public record ListarDepartamentosResult(
        String codigo,
        String nombre) {

    static ListarDepartamentosResult desde(DepartamentoResumen departamento) {
        return new ListarDepartamentosResult(
                departamento.codigo(),
                departamento.nombre());
    }
}

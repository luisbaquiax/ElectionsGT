package com.luisbaquiax.electionsgt.modules.users.application.api;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.util.Optional;

/** Consulta de cuentas para otros módulos, por ejemplo para notificar a un ciudadano. */
public interface IUsuarioLookup {

    Optional<UsuarioResumen> buscarPorCui(Cui cui);
}

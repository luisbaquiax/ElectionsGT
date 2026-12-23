package com.luisbaquiax.electionsgt.modules.users.application;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.IUsuarioLookup;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Implementa la consulta de cuentas que publica el módulo. */
@Service
@RequiredArgsConstructor
class UsuarioApi implements IUsuarioLookup {

    private final IUsuarioRepository usuarios;

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioResumen> buscarPorCui(Cui cui) {
        return usuarios.buscarPorCui(cui)
                .map(usuario -> new UsuarioResumen(usuario.id(), usuario.correo()));
    }
}

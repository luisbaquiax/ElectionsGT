package com.luisbaquiax.electionsgt.modules.users.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.IUsuarioLookup;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
class ConsultarUsuario implements IUsuarioLookup {

    private final IUsuarioRepository usuarios;

    @Override
    public Optional<UsuarioResumen> buscarPorCui(Cui cui) {
        return usuarios.buscarPorCui(cui)
                .map(usuario -> new UsuarioResumen(usuario.id(), usuario.correo()));
    }
}

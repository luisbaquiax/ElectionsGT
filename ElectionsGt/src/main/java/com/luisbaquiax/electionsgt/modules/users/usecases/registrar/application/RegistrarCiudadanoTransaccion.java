package com.luisbaquiax.electionsgt.modules.users.usecases.registrar.application;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Parte transaccional del registro, con el ciudadano ya verificado en RENAP. */
@Component
@RequiredArgsConstructor
public class RegistrarCiudadanoTransaccion {

    private final IUsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    /** Guarda la cuenta y anuncia el registro; el aviso se envía al confirmar. */
    @Transactional
    public RegistrarCiudadanoResult registrar(Cui cui, String correo, String passwordHash) {
        Usuario usuario = usuarios.guardar(Usuario.registrarCiudadano(
                cui,
                correo,
                passwordHash,
                reloj.instant()));
        eventos.publishEvent(new CuentaRegistrada(
                usuario.id(),
                usuario.correo(),
                usuario.creadoEn()));
        return RegistrarCiudadanoResult.desde(usuario);
    }
}

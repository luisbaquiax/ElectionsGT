package com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar;

import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.PoliticaContrasena;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Autorregistro de un ciudadano.
 *
 * <p>No es transaccional a propósito: RENAP puede tardar y no debe retener una conexión de
 * la base de datos. La única escritura es guardar la cuenta, que es atómica por sí sola.
 */
@Service
@RequiredArgsConstructor
public class RegistrarCiudadanoUseCase {

    private final ICiudadanoLookup ciudadanos;
    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    public RegistrarCiudadanoResult ejecutar(RegistrarCiudadanoCommand command) {
        Cui cui = new Cui(command.cui());
        PoliticaContrasena.validar(command.contrasena());

        // Evita consultar RENAP en vano; ante concurrencia decide la restricción única.
        if (usuarios.existePorUsername(cui.valor()))
            throw new ConflictException(
                    "cuenta-ya-registrada",
                    "Ya existe una cuenta con esos datos.");

        verificarEnRenap(cui);

        Usuario usuario = usuarios.guardar(Usuario.registrarCiudadano(
                cui,
                command.correo().trim(),
                passwordHasher.hash(command.contrasena()),
                reloj.instant()));

        eventos.publishEvent(new CuentaRegistrada(
                usuario.id(),
                usuario.correo(),
                usuario.creadoEn()));
        return new RegistrarCiudadanoResult(
                usuario.id(),
                usuario.username(),
                usuario.correo(),
                usuario.rol(),
                usuario.creadoEn());
    }

    private void verificarEnRenap(Cui cui) {
        CiudadanoResumen ciudadano = ciudadanos.buscarPorCui(cui)
                .orElseThrow(() -> new BusinessRuleException(
                        "ciudadano-no-encontrado",
                        "El CUI no existe en RENAP."));
        if (!ciudadano.habilitado())
            throw new BusinessRuleException(
                    "ciudadano-inhabilitado",
                    "El ciudadano no está habilitado en RENAP.");
    }
}

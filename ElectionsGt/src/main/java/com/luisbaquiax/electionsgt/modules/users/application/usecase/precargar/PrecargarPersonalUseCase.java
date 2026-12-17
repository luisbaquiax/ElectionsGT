package com.luisbaquiax.electionsgt.modules.users.application.usecase.precargar;

import com.luisbaquiax.electionsgt.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.PoliticaContrasena;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;

/** Crea una cuenta de administrador o revisor; si ya existe, no la modifica. */
@Service
@RequiredArgsConstructor
public class PrecargarPersonalUseCase {

    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final Clock reloj;

    /** Devuelve {@code true} solo si creó la cuenta. */
    public boolean ejecutar(PrecargarPersonalCommand command) {
        if (usuarios.existePorUsername(command.username()))
            return false;

        PoliticaContrasena.validar(command.contrasena());
        usuarios.guardar(Usuario.crearPersonal(
                command.username(),
                command.correo(),
                passwordHasher.hash(command.contrasena()),
                command.rol(),
                reloj.instant()));
        return true;
    }
}

package com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.ITokenIssuer;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Inicio de sesión contra la cuenta local, sin consultar RENAP.
 *
 * <p>Usuario inexistente, contraseña incorrecta y cuenta inactiva responden lo mismo,
 * para no revelar qué cuentas existen.
 */
@Service
@RequiredArgsConstructor
public class AutenticarUsuarioUseCase {

    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final ITokenIssuer tokenIssuer;

    public AutenticarUsuarioResult ejecutar(AutenticarUsuarioCommand command) {
        Usuario usuario = usuarios.buscarPorUsername(command.username().trim()).orElse(null);

        // Sin cuenta se compara igualmente, para que el tiempo de respuesta no la delate.
        if (usuario == null) {
            passwordHasher.simularComparacion(command.contrasena());
            throw credencialesInvalidas();
        }
        boolean coincide = passwordHasher.coincide(command.contrasena(), usuario.passwordHash());
        if (!coincide || !usuario.activo())
            throw credencialesInvalidas();

        ITokenIssuer.TokenEmitido token = tokenIssuer.emitir(usuario);
        return new AutenticarUsuarioResult(token.valor(), token.expiraEn(), usuario.rol());
    }

    private static UnauthenticatedException credencialesInvalidas() {
        return new UnauthenticatedException(
                "credenciales-invalidas",
                "El usuario o la contraseña no son correctos.");
    }
}

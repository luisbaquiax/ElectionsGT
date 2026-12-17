package com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.ITokenIssuer;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Inicio de sesión contra la cuenta local, sin consultar RENAP.
 *
 * <p>Usuario inexistente, contraseña incorrecta y cuenta inactiva responden lo mismo,
 * para no revelar qué cuentas existen.
 */
@Service
public class AutenticarUsuarioUseCase {

    private final IUsuarioRepository usuarios;
    private final IPasswordHasher passwordHasher;
    private final ITokenIssuer tokenIssuer;
    private final String hashSenuelo;

    public AutenticarUsuarioUseCase(
            IUsuarioRepository usuarios,
            IPasswordHasher passwordHasher,
            ITokenIssuer tokenIssuer) {

        this.usuarios = usuarios;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.hashSenuelo = passwordHasher.hash(UUID.randomUUID().toString());
    }

    public AutenticarUsuarioResult ejecutar(AutenticarUsuarioCommand command) {
        Usuario usuario = usuarios.buscarPorUsername(command.username().trim()).orElse(null);

        // Sin cuenta se compara igualmente, para que el tiempo de respuesta no la delate.
        String hash = usuario == null ? hashSenuelo : usuario.passwordHash();
        boolean coincide = passwordHasher.coincide(command.contrasena(), hash);

        if (usuario == null || !coincide || !usuario.activo())
            throw new UnauthenticatedException(
                    "credenciales-invalidas",
                    "El usuario o la contraseña no son correctos.");

        ITokenIssuer.TokenEmitido token = tokenIssuer.emitir(usuario);
        return new AutenticarUsuarioResult(token.valor(), token.expiraEn(), usuario.rol());
    }
}

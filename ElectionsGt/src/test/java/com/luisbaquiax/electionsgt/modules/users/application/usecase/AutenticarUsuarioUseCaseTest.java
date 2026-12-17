package com.luisbaquiax.electionsgt.modules.users.application.usecase;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IPasswordHasher;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.ITokenIssuer;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioCommand;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioResult;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioUseCase;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Rol;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticarUsuarioUseCaseTest {

    private static final Cui CUI = new Cui("2456789010901");
    private static final Instant EXPIRA = Instant.parse("2026-12-17T13:00:00Z");
    private static final AutenticarUsuarioCommand COMMAND =
            new AutenticarUsuarioCommand(CUI.valor(), "clave");

    @Mock
    private IUsuarioRepository usuarios;
    @Mock
    private IPasswordHasher passwordHasher;
    @Mock
    private ITokenIssuer tokenIssuer;

    private AutenticarUsuarioUseCase useCase;

    @BeforeEach
    void preparar() {
        when(passwordHasher.hash(anyString())).thenReturn("senuelo");
        useCase = new AutenticarUsuarioUseCase(usuarios, passwordHasher, tokenIssuer);
    }

    @Test
    void emiteUnTokenConCredencialesCorrectas() {
        Usuario usuario = usuario(true);
        when(usuarios.buscarPorUsername(CUI.valor())).thenReturn(Optional.of(usuario));
        when(passwordHasher.coincide("clave", "hash")).thenReturn(true);
        when(tokenIssuer.emitir(usuario))
                .thenReturn(new ITokenIssuer.TokenEmitido("token", EXPIRA));

        assertThat(useCase.ejecutar(COMMAND))
                .isEqualTo(new AutenticarUsuarioResult("token", EXPIRA, Rol.CIUDADANO));
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() {
        when(usuarios.buscarPorUsername(CUI.valor())).thenReturn(Optional.of(usuario(true)));
        when(passwordHasher.coincide("clave", "hash")).thenReturn(false);

        verificarRechazo();
    }

    @Test
    void rechazaUnaCuentaInactivaConLaMismaRespuesta() {
        when(usuarios.buscarPorUsername(CUI.valor())).thenReturn(Optional.of(usuario(false)));
        when(passwordHasher.coincide("clave", "hash")).thenReturn(true);

        verificarRechazo();
    }

    @Test
    void comparaUnHashAunqueElUsuarioNoExista() {
        when(usuarios.buscarPorUsername(CUI.valor())).thenReturn(Optional.empty());

        verificarRechazo();
        verify(passwordHasher).coincide("clave", "senuelo");
    }

    private void verificarRechazo() {
        assertThatThrownBy(() -> useCase.ejecutar(COMMAND))
                .isInstanceOf(UnauthenticatedException.class)
                .hasMessage("El usuario o la contraseña no son correctos.");
        verifyNoInteractions(tokenIssuer);
    }

    private static Usuario usuario(boolean activo) {
        return new Usuario(
                1L, CUI.valor(), CUI, "ana@example.com", "hash", Rol.CIUDADANO, activo, EXPIRA);
    }
}

package com.luisbaquiax.electionsgt.modules.users.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Rol;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarUsuarioTest {

    private static final Cui CUI = new Cui("2456789010901");

    @Mock
    private IUsuarioRepository usuarios;
    @InjectMocks
    private ConsultarUsuario useCase;

    @Test
    void devuelveSoloElIdYElCorreo() {
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.of(new Usuario(
                1L, CUI.valor(), CUI, "ana@example.com", "hash", Rol.CIUDADANO, true,
                Instant.EPOCH)));

        assertThat(useCase.buscarPorCui(CUI)).contains(new UsuarioResumen(1L, "ana@example.com"));
    }

    @Test
    void noEncuentraUnaCuentaInexistente() {
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.empty());

        assertThat(useCase.buscarPorCui(CUI)).isEmpty();
    }
}

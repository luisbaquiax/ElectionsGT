package com.luisbaquiax.electionsgt.modules.files.application.usecase;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.consultar.ConsultarArchivo;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarArchivoTest {

    private static final byte[] CONTENIDO = {1, 2, 3};

    @Mock
    private IArchivoRepository archivos;
    @Mock
    private IObjetoStorage objetos;
    @InjectMocks
    private ConsultarArchivo useCase;

    @Test
    void abreUnArchivoPrivado() {
        existe(Visibilidad.PRIVATE);
        when(objetos.leer("bucket", "clave")).thenReturn(CONTENIDO);

        verificar(useCase.abrir(1));
    }

    @Test
    void entregaUnArchivoPublico() {
        existe(Visibilidad.PUBLIC);
        when(objetos.leer("bucket", "clave")).thenReturn(CONTENIDO);

        verificar(useCase.abrirPublico(1));
    }

    @Test
    void unPrivadoPareceInexistenteYNoSeLee() {
        existe(Visibilidad.PRIVATE);

        verificarNoEncontrado(() -> useCase.abrirPublico(1));
    }

    @Test
    void informaUnArchivoInexistente() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.empty());

        verificarNoEncontrado(() -> useCase.abrir(1));
        verificarNoEncontrado(() -> useCase.abrirPublico(1));
    }

    private void existe(Visibilidad visibilidad) {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(new Archivo(
                1L, "bucket", "clave", "logo.png", "image/png", 3, visibilidad, 7,
                Instant.EPOCH)));
    }

    private void verificar(ArchivoContenido abierto) {
        assertThat(abierto.id()).isEqualTo(1);
        assertThat(abierto.nombreOriginal()).isEqualTo("logo.png");
        assertThat(abierto.tipoContenido()).isEqualTo("image/png");
        assertThat(abierto.contenido()).isEqualTo(CONTENIDO);
    }

    private void verificarNoEncontrado(ThrowingCallable consulta) {
        assertThatThrownBy(consulta)
                .isInstanceOf(NotFoundException.class)
                .extracting("code").isEqualTo("archivo-no-encontrado");
        verifyNoInteractions(objetos);
    }
}

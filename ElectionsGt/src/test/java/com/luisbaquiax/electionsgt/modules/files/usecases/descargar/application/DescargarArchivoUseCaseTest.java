package com.luisbaquiax.electionsgt.modules.files.usecases.descargar.application;

import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.electionsgt.modules.files.usecases.helpers.LectorArchivos;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DescargarArchivoUseCaseTest {

    private static final byte[] CONTENIDO = {1, 2, 3};

    @Mock
    private IArchivoRepository archivos;
    @Mock
    private IObjetoStorage objetos;

    private DescargarArchivoUseCase useCase;

    @BeforeEach
    void preparar() {
        useCase = new DescargarArchivoUseCase(archivos, new LectorArchivos(objetos));
    }

    @Test
    void entregaUnArchivoPublico() {
        existe(Visibilidad.PUBLIC);
        when(objetos.leer("bucket", "clave")).thenReturn(CONTENIDO);

        DescargarArchivoResult descargado = useCase.ejecutar(new DescargarArchivoQuery(1));

        assertThat(descargado.tipoContenido()).isEqualTo("image/png");
        assertThat(descargado.contenido()).isEqualTo(CONTENIDO);
    }

    @Test
    void unPrivadoPareceInexistenteYNoSeLee() {
        existe(Visibilidad.PRIVATE);

        verificarNoEncontrado();
    }

    @Test
    void informaUnArchivoInexistente() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.empty());

        verificarNoEncontrado();
    }

    private void verificarNoEncontrado() {
        assertThatThrownBy(() -> useCase.ejecutar(new DescargarArchivoQuery(1)))
                .isInstanceOf(NotFoundException.class)
                .extracting("code").isEqualTo("archivo-no-encontrado");
        verifyNoInteractions(objetos);
    }

    private void existe(Visibilidad visibilidad) {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(new Archivo(
                1L, "bucket", "clave", "logo.png", "image/png", 3, visibilidad, 7,
                Instant.EPOCH)));
    }
}

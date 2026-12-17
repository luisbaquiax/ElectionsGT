package com.luisbaquiax.electionsgt.modules.files.application.usecase.eliminar;

import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Borra primero los metadatos: es preferible un objeto huérfano a una referencia rota. */
@Service
@RequiredArgsConstructor
public class EliminarArchivoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(EliminarArchivoUseCase.class);

    private final IArchivoRepository archivos;
    private final IObjetoStorage objetos;

    public void ejecutar(long id) {
        archivos.buscarPorId(id).ifPresent(this::eliminar);
    }

    private void eliminar(Archivo archivo) {
        archivos.eliminar(archivo.id());
        try {
            objetos.eliminar(archivo.bucket(), archivo.clave());
        } catch (ExternalServiceException ex) {
            LOG.warn("Quedó un objeto sin referencia en el almacenamiento: {}",
                    archivo.clave(), ex);
        }
    }
}

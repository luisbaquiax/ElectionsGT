package com.luisbaquiax.electionsgt.modules.files.usecases.descargar.application;

import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.files.usecases.helpers.LectorArchivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Descarga pública: un archivo privado responde igual que uno inexistente. */
@Service
@RequiredArgsConstructor
public class DescargarArchivoUseCase {

    private final IArchivoRepository archivos;
    private final LectorArchivos lector;

    /** Sin @Transactional a propósito: el contenido se lee de MinIO (ADR 0004). */
    public DescargarArchivoResult ejecutar(DescargarArchivoQuery query) {
        return DescargarArchivoResult.desde(lector.leer(
                archivos.buscarPorId(query.id()).filter(Archivo::esPublico)));
    }
}

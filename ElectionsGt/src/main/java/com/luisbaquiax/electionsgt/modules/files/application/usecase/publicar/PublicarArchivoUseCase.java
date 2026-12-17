package com.luisbaquiax.electionsgt.modules.files.application.usecase.publicar;

import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublicarArchivoUseCase {

    private final IArchivoRepository archivos;

    @Transactional
    public void ejecutar(long id) {
        Archivo archivo = archivos.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException(
                        "archivo-no-encontrado",
                        "El archivo no existe."));
        archivos.guardar(archivo.publicar());
    }
}

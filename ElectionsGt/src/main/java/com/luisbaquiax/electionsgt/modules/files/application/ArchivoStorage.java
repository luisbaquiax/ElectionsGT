package com.luisbaquiax.electionsgt.modules.files.application;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.electionsgt.modules.files.application.api.NuevoArchivo;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.consultar.ConsultarArchivo;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.eliminar.EliminarArchivoUseCase;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.guardar.GuardarArchivoUseCase;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.publicar.PublicarArchivoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** {@code NEVER} impide retener una conexión de la base mientras responde el almacenamiento. */
@Service
@RequiredArgsConstructor
class ArchivoStorage implements IArchivoStorage {

    private final GuardarArchivoUseCase guardarArchivo;
    private final ConsultarArchivo consultarArchivo;
    private final PublicarArchivoUseCase publicarArchivo;
    private final EliminarArchivoUseCase eliminarArchivo;

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public long guardar(NuevoArchivo archivo) {
        return guardarArchivo.ejecutar(archivo);
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public ArchivoContenido abrir(long id) {
        return consultarArchivo.abrir(id);
    }

    @Override
    public void publicar(long id) {
        publicarArchivo.ejecutar(id);
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public void eliminar(long id) {
        eliminarArchivo.ejecutar(id);
    }
}

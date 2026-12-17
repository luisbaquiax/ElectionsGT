package com.luisbaquiax.electionsgt.modules.files.application.port.out;

import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;

import java.util.Optional;

public interface IArchivoRepository {

    Archivo guardar(Archivo archivo);

    Optional<Archivo> buscarPorId(long id);

    void eliminar(long id);
}

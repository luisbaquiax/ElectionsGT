package com.luisbaquiax.electionsgt.modules.files.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.electionsgt.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConsultarArchivo {

    private final IArchivoRepository archivos;
    private final IObjetoStorage objetos;

    /** Abre cualquier archivo. Quien llama ya comprobó el permiso. */
    public ArchivoContenido abrir(long id) {
        return leer(archivos.buscarPorId(id));
    }

    /** Un archivo privado responde igual que uno inexistente, para no revelar que existe. */
    public ArchivoContenido abrirPublico(long id) {
        return leer(archivos.buscarPorId(id).filter(Archivo::esPublico));
    }

    private ArchivoContenido leer(Optional<Archivo> encontrado) {
        Archivo archivo = encontrado.orElseThrow(() -> new NotFoundException(
                "archivo-no-encontrado",
                "El archivo no existe."));
        return new ArchivoContenido(
                archivo.id(),
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                objetos.leer(archivo.bucket(), archivo.clave()));
    }
}

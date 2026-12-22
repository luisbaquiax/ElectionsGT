package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.crear;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.DatosEleccionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class CrearEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final Clock reloj;

    /** Las comprobaciones dan un error claro; las restricciones de la base son la garantía. */
    @Transactional
    public Eleccion ejecutar(DatosEleccionCommand datos) {
        if (elecciones.buscar(datos.codigo()).isPresent())
            throw new ConflictException(
                    "eleccion-codigo-repetido",
                    "Ya existe una elección con ese código.");
        if (elecciones.existeSinPublicar())
            throw new ConflictException(
                    "eleccion-en-curso",
                    "Ya existe una elección que no se ha publicado.");

        return elecciones.guardar(Eleccion.nueva(
                datos.codigo(),
                datos.nombre(),
                datos.calendario(),
                reloj.instant()));
    }
}

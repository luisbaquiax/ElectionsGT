package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.eleccion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class ModificarEleccionUseCase {

    private final IEleccionRepository elecciones;
    private final Clock reloj;

    @Transactional
    public Eleccion ejecutar(DatosEleccionCommand datos, long versionLeida) {
        Eleccion eleccion = elecciones.bloquear(datos.codigo())
                .orElseThrow(NoEncontrado::eleccion);
        return elecciones.guardar(eleccion.modificar(
                datos.nombre(),
                datos.calendario(),
                versionLeida,
                reloj.instant()));
    }
}

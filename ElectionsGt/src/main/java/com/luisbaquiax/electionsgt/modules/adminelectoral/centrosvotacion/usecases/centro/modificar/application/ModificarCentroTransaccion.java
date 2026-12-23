package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Parte transaccional de la modificación, con el municipio ya validado. */
@Component
@RequiredArgsConstructor
public class ModificarCentroTransaccion {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final ModificarCentroValidator validator;

    @Transactional
    public ModificarCentroResult registrar(ModificarCentroCommand command) {
        Eleccion eleccion = elecciones.bloquear(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        eleccion.exigirConfiguracion();
        Centro centro = centros.buscar(eleccion.id(), command.codigo())
                .orElseThrow(CenterNotFoundException::new);
        validator.validarCambio(centro, command);
        centros.guardar(centro.modificar(
                command.nombre(),
                command.direccion(),
                command.departamento(),
                command.municipio()));
        return centros.buscarConOcupacion(eleccion.id(), command.codigo())
                .map(ModificarCentroResult::desde)
                .orElseThrow(CenterNotFoundException::new);
    }
}

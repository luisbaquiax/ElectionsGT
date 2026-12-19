package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.modificar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.DatosCentroCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.ProteccionMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.ValidadorMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class ModificarCentroUseCase {

    private final ValidadorMunicipio validadorMunicipio;
    private final ProteccionMunicipio proteccionMunicipio;
    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final TransactionTemplate transaccion;

    /** El municipio se comprueba antes de abrir la transacción. */
    public CentroConOcupacion ejecutar(DatosCentroCommand datos) {
        validadorMunicipio.validar(datos.departamento(), datos.municipio());
        return transaccion.execute(estado -> modificar(datos));
    }

    private CentroConOcupacion modificar(DatosCentroCommand datos) {
        Eleccion eleccion = elecciones.bloquear(datos.eleccion())
                .orElseThrow(NoEncontrado::eleccion);
        eleccion.exigirConfiguracion();

        Centro centro = centros.buscar(eleccion.id(), datos.codigo())
                .orElseThrow(NoEncontrado::centro);
        if (!centro.municipio().equals(datos.municipio()))
            proteccionMunicipio.exigirQuePuedaRetirarse(centro);

        centros.guardar(centro.modificar(
                datos.nombre(),
                datos.direccion(),
                datos.departamento(),
                datos.municipio()));
        return centros.buscarConOcupacion(eleccion.id(), datos.codigo())
                .orElseThrow(NoEncontrado::centro);
    }
}

package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.crear;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.DatosCentroCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.ValidadorMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class CrearCentroUseCase {

    private final ValidadorMunicipio validadorMunicipio;
    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** El municipio se comprueba antes de abrir la transacción. */
    public CentroConOcupacion ejecutar(DatosCentroCommand datos) {
        validadorMunicipio.validar(datos.departamento(), datos.municipio());
        return transaccion.execute(estado -> crear(datos));
    }

    private CentroConOcupacion crear(DatosCentroCommand datos) {
        Eleccion eleccion = elecciones.bloquear(datos.eleccion())
                .orElseThrow(NoEncontrado::eleccion);
        eleccion.exigirConfiguracion();

        Centro centro = centros.guardar(new Centro(
                null,
                eleccion.id(),
                datos.codigo(),
                datos.nombre(),
                datos.direccion(),
                datos.departamento(),
                datos.municipio(),
                reloj.instant()));
        return new CentroConOcupacion(centro, 0, 0, 0);
    }
}

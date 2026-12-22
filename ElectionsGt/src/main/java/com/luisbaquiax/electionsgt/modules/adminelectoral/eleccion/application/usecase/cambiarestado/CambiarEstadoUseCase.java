package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.cambiarestado;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Transiciones que ejecuta el administrador. Publicar corresponde a {@code voting}. */
@Service
@RequiredArgsConstructor
public class CambiarEstadoUseCase {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final ICandidaturaConsulta candidaturas;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    @Transactional
    public Eleccion ejecutar(String codigo, EstadoEleccion destino) {
        Eleccion actual = elecciones.bloquear(codigo).orElseThrow(NoEncontrado::eleccion);
        if (destino == EstadoEleccion.PUBLICADA)
            throw new ConflictException(
                    "transicion-no-permitida",
                    "La elección pasa a PUBLICADA al publicar los resultados definitivos.");

        Instant ahora = reloj.instant();
        Eleccion nueva = actual.cambiarA(destino, ahora);
        if (destino == EstadoEleccion.PROGRAMADA)
            exigirCompleta(actual.id());

        Eleccion guardada = elecciones.guardar(nueva);
        if (destino == EstadoEleccion.CERRADA)
            eventos.publishEvent(new EleccionCerrada(guardada.id(), codigo, ahora));
        return guardada;
    }

    private void exigirCompleta(long eleccionId) {
        List<String> faltantes = new ArrayList<>();
        if (!candidaturas.hayPresidencialAprobada(eleccionId))
            faltantes.add("una candidatura presidencial aprobada");

        Set<String> sinAlcaldia = new TreeSet<>(centros.municipiosConCentros(eleccionId));
        if (sinAlcaldia.isEmpty())
            faltantes.add("al menos un centro");

        List<String> sinMesas = centros.codigosSinMesas(eleccionId);
        if (!sinMesas.isEmpty())
            faltantes.add("mesas en los centros " + String.join(", ", sinMesas));

        sinAlcaldia.removeAll(candidaturas.municipiosConAlcaldiaAprobada(eleccionId));
        if (!sinAlcaldia.isEmpty())
            faltantes.add("candidaturas a alcaldía aprobadas en los municipios "
                    + String.join(", ", sinAlcaldia));

        if (!faltantes.isEmpty())
            throw new BusinessRuleException(
                    "eleccion-incompleta",
                    "Para programar la elección falta: " + String.join("; ", faltantes) + ".");
    }
}

package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Dan un error claro antes de escribir; los índices únicos son la garantía. */
@Component
@RequiredArgsConstructor
public class ReglasPartido {

    private final IPartidoRepository partidos;

    /** @param propioId partido que se corrige, o nulo si es nuevo */
    public void exigirUnico(
            long eleccionId,
            Long propioId,
            DatosPartidoCommand datos,
            Cui representante) {

        partidos.buscarActivoDe(eleccionId, representante)
                .filter(otro -> !otro.id().equals(propioId))
                .ifPresent(otro -> {
                    throw representanteConPartido();
                });
        partidos.buscarActivosConNombreOSiglas(eleccionId, datos.nombre(), datos.siglas())
                .stream()
                .filter(otro -> !otro.id().equals(propioId))
                .findFirst()
                .ifPresent(otro -> {
                    throw otro.nombre().equalsIgnoreCase(datos.nombre())
                            ? nombreRepetido()
                            : siglasRepetidas();
                });
    }

    public static ConflictException nombreRepetido() {
        return new ConflictException(
                "partido-nombre-repetido",
                "Ya existe un partido activo con ese nombre en la elección.");
    }

    public static ConflictException siglasRepetidas() {
        return new ConflictException(
                "partido-siglas-repetidas",
                "Ya existe un partido activo con esas siglas en la elección.");
    }

    public static ConflictException representanteConPartido() {
        return new ConflictException(
                "representante-con-partido",
                "Ya representa a un partido activo en la elección.");
    }
}

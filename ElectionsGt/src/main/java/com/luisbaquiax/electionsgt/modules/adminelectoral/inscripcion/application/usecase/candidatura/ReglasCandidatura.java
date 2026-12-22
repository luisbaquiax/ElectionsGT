package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Dan un error claro antes de escribir; los índices únicos son la garantía. */
@Component
@RequiredArgsConstructor
public class ReglasCandidatura {

    private final IPartidoRepository partidos;
    private final ICentroRepository centros;
    private final ICandidaturaRepository candidaturas;

    public static void exigirMunicipio(DatosCandidaturaCommand datos) {
        boolean requerido = datos.cargo() == Cargo.ALCALDIA;
        if (requerido != (datos.municipio() != null))
            throw new ValidationException(
                    "municipio-no-corresponde",
                    requerido
                            ? "Debe indicar el municipio de la alcaldía."
                            : "La candidatura a presidencia no lleva municipio.");
    }

    public Partido partidoAprobadoDe(long eleccionId, Cui representante) {
        return partidos.buscarActivoDe(eleccionId, representante)
                .filter(partido -> partido.estado() == EstadoSolicitud.APROBADO)
                .orElseThrow(() -> new BusinessRuleException(
                        "partido-no-aprobado",
                        "No representa a un partido aprobado en la elección."));
    }

    /**
     * El municipio no puede quedarse sin centros mientras la elección esté bloqueada.
     *
     * @param propiaId candidatura que se corrige, o nulo si es nueva
     */
    public void exigirPermitida(Partido partido, Long propiaId, DatosCandidaturaCommand datos) {
        if (datos.ciudadano().equals(partido.representante()))
            throw new BusinessRuleException(
                    "candidato-es-representante",
                    "El representante no puede ser candidato de su propio partido.");
        if (datos.municipio() != null
                && !centros.municipiosConCentros(partido.eleccionId())
                        .contains(datos.municipio()))
            throw new BusinessRuleException(
                    "municipio-sin-centros",
                    "El municipio no tiene centros de votación en la elección.");
        candidaturas.buscarActivaDe(partido.eleccionId(), datos.ciudadano())
                .filter(otra -> !otra.id().equals(propiaId))
                .ifPresent(otra -> {
                    throw candidatoRepetido();
                });
        candidaturas.buscarActivaEnCargo(partido.id(), datos.cargo(), datos.municipio())
                .filter(otra -> !otra.id().equals(propiaId))
                .ifPresent(otra -> {
                    throw cargoOcupado();
                });
    }

    public static ConflictException candidatoRepetido() {
        return new ConflictException(
                "candidato-repetido",
                "El ciudadano ya tiene una candidatura activa en la elección.");
    }

    public static ConflictException cargoOcupado() {
        return new ConflictException(
                "cargo-ya-ocupado",
                "El partido ya tiene una candidatura activa a ese cargo.");
    }
}

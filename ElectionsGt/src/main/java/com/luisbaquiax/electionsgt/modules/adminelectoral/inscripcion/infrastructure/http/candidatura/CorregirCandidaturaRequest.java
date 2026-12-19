package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.DatosCandidaturaCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.ArchivoHttp;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

/** Los archivos son opcionales: si no se envían, se conservan los actuales. */
record CorregirCandidaturaRequest(
        @NotNull(message = "El CUI es obligatorio.")
        @Pattern(regexp = "[0-9]{13}", message = "El CUI debe tener 13 dígitos.")
        String cui,

        @NotNull(message = "El cargo es obligatorio.")
        @Pattern(regexp = "PRESIDENCIA|ALCALDIA", message = "Use PRESIDENCIA o ALCALDIA.")
        String cargo,

        @Pattern(regexp = "([0-9]{4})?", message = "El municipio debe tener 4 dígitos.")
        String municipio,

        MultipartFile fotografia,

        MultipartFile documento,

        @NotNull(message = "La versión consultada es obligatoria.")
        Long version) {

    DatosCandidaturaCommand aComando() {
        return new DatosCandidaturaCommand(
                new Cui(cui),
                Cargo.valueOf(cargo),
                municipio == null || municipio.isEmpty() ? null : municipio,
                ArchivoHttp.leerOpcional(fotografia),
                ArchivoHttp.leerOpcional(documento));
    }

    /** Omite el CUI para que no llegue a los logs. */
    @Override
    public String toString() {
        return "CorregirCandidaturaRequest[cargo=" + cargo + ", municipio=" + municipio + "]";
    }
}

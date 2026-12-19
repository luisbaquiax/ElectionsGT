package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.DatosPartidoCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.ArchivoHttp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/** Los archivos son opcionales: si no se envían, se conservan los actuales. */
record CorregirPartidoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
        String nombre,

        @NotBlank(message = "Las siglas son obligatorias.")
        @Size(max = 10, message = "Las siglas no pueden superar 10 caracteres.")
        String siglas,

        @NotNull(message = "El teléfono es obligatorio.")
        @Pattern(regexp = "[0-9]{8}", message = "El teléfono debe tener 8 dígitos.")
        String telefono,

        MultipartFile logotipo,

        MultipartFile documentacion,

        @NotNull(message = "La versión consultada es obligatoria.")
        Long version) {

    DatosPartidoCommand aComando() {
        return new DatosPartidoCommand(
                nombre,
                siglas,
                telefono,
                ArchivoHttp.leerOpcional(logotipo),
                ArchivoHttp.leerOpcional(documentacion));
    }
}

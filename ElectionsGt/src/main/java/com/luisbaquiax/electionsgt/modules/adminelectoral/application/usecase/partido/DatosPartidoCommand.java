package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.ArchivoSubido;

/** Al corregir, un archivo nulo conserva el actual. */
public record DatosPartidoCommand(
        String nombre,
        String siglas,
        String telefono,
        ArchivoSubido logotipo,
        ArchivoSubido documentacion) {

    public DatosPartidoCommand {
        nombre = nombre.strip();
        siglas = siglas.strip();
    }
}

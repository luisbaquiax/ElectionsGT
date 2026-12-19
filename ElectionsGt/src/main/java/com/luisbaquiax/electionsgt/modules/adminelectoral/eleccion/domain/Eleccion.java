package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

import java.time.Instant;

/** El id es nulo hasta guardarla. Los cambios devuelven una copia. */
public record Eleccion(
        Long id,
        String codigo,
        String nombre,
        Calendario calendario,
        EstadoEleccion estado,
        long version,
        Instant creadaEn,
        Instant actualizadaEn) {

    public static Eleccion nueva(
            String codigo,
            String nombre,
            Calendario calendario,
            Instant ahora) {

        return new Eleccion(
                null,
                codigo,
                nombre.strip(),
                calendario,
                EstadoEleccion.CONFIGURACION,
                0,
                ahora,
                ahora);
    }

    public Eleccion modificar(
            String nuevoNombre,
            Calendario nuevoCalendario,
            long versionLeida,
            Instant ahora) {

        exigirConfiguracion();
        if (versionLeida != version)
            throw new ConflictException(
                    "modificacion-concurrente",
                    "La elección cambió desde que la consultó. Vuelva a consultarla.");
        return new Eleccion(
                id,
                codigo,
                nuevoNombre.strip(),
                nuevoCalendario,
                estado,
                version,
                creadaEn,
                ahora);
    }

    /** Las fechas y la estructura de centros y mesas solo cambian en CONFIGURACION. */
    public void exigirConfiguracion() {
        exigirEstado(EstadoEleccion.CONFIGURACION);
    }

    /** Vale para inscribir y para corregir partidos. */
    public void exigirInscripcionPartidos(Instant ahora) {
        exigirConfiguracion();
        exigirPlazo(calendario.limitePartidos(), ahora, "inscripción de partidos");
    }

    /** Vale para inscribir y para corregir candidaturas. */
    public void exigirInscripcionCandidaturas(Instant ahora) {
        exigirConfiguracion();
        exigirPlazo(calendario.limiteCandidaturas(), ahora, "inscripción de candidaturas");
    }

    public void exigirEmpadronamiento(Instant ahora) {
        exigirEstado(EstadoEleccion.PROGRAMADA);
        exigirPlazo(calendario.limiteEmpadronamiento(), ahora, "empadronamiento");
    }

    private void exigirEstado(EstadoEleccion requerido) {
        if (estado != requerido)
            throw new ConflictException(
                    "eleccion-estado-no-permitido",
                    "La elección está en " + estado
                            + " y la operación exige " + requerido + ".");
    }

    private static void exigirPlazo(Instant limite, Instant ahora, String tramite) {
        if (!ahora.isBefore(limite))
            throw new ConflictException(
                    "plazo-vencido",
                    "Venció el plazo de " + tramite + ".");
    }

    /** Comprueba el orden del flujo y el calendario, no los requisitos para programar. */
    public Eleccion cambiarA(EstadoEleccion destino, Instant ahora) {
        if (destino.ordinal() != estado.ordinal() + 1)
            throw new ConflictException(
                    "transicion-no-permitida",
                    "No se puede pasar de " + estado + " a " + destino + ".");
        exigirFecha(destino, ahora);
        return new Eleccion(
                id,
                codigo,
                nombre,
                calendario,
                destino,
                version,
                creadaEn,
                ahora);
    }

    private void exigirFecha(EstadoEleccion destino, Instant ahora) {
        String pendiente = switch (destino) {
            case PROGRAMADA -> ahora.isAfter(calendario.limiteCandidaturas())
                    ? null : "Aún no vence el límite de inscripción de candidaturas.";
            case ABIERTA -> ahora.isBefore(calendario.inicioJornada())
                    ? "Aún no llega el inicio de la jornada." : null;
            case CERRADA -> ahora.isBefore(calendario.cierreJornada())
                    ? "Aún no llega el cierre de la jornada." : null;
            case CONFIGURACION, PUBLICADA -> null;
        };
        if (pendiente != null)
            throw new ConflictException("transicion-fuera-de-fecha", pendiente);
    }
}

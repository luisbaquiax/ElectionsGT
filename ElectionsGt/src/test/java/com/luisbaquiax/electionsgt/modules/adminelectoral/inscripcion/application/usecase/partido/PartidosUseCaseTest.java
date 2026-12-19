package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.consultar.ConsultarPartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.corregir.CorregirPartidoUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.inscribir.InscribirPartidoUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.revisar.RevisarPartidoUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RevisionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.PartidoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Revision;
import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PartidosUseCaseTest {

    private static final DatosPartidoCommand DATOS = new DatosPartidoCommand(
            " Nuevo ",
            " NVO ",
            "55500002",
            EscenarioSolicitudes.IMAGEN,
            EscenarioSolicitudes.DOCUMENTO);

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final ReglasPartido reglas = new ReglasPartido(e.partidos);
    private final DetallePartidos detalle = new DetallePartidos(e.elecciones, e.revisiones);
    private final InscribirPartidoUseCase inscribir = new InscribirPartidoUseCase(
            e.elecciones, e.partidos, reglas, e.archivos, e.registro, detalle, e.transaccion,
            e.reloj);
    private final CorregirPartidoUseCase corregir = new CorregirPartidoUseCase(
            e.elecciones, e.partidos, reglas, e.archivos, e.registro, detalle, e.transaccion,
            e.reloj);
    private final RevisarPartidoUseCase revisar = new RevisarPartidoUseCase(
            e.elecciones, e.partidos, e.archivos, e.registro, detalle, e.reloj);
    private final ConsultarPartidos consultar = new ConsultarPartidos(
            e.elecciones, e.partidos, detalle, e.archivos);

    @Test
    void inscribeAlCiudadanoComoRepresentante() {
        PartidoDetalle inscrito = inscribir("E-1");

        Partido partido = inscrito.partido();
        assertThat(inscrito.eleccion()).isEqualTo("E-1");
        assertThat(partido.nombre()).isEqualTo("Nuevo");
        assertThat(partido.siglas()).isEqualTo("NVO");
        assertThat(partido.representante()).isEqualTo(EscenarioSolicitudes.REPRESENTANTE);
        assertThat(partido.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(partido.logotipoId()).isEqualTo(100);
        assertThat(partido.documentacionId()).isEqualTo(200);
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                null, EstadoSolicitud.PENDIENTE, null, 7, EscenarioSolicitudes.AHORA));
        verify(e.eventos).publishEvent(new PartidoEnviado(
                5,
                "Nuevo",
                "NVO",
                EscenarioSolicitudes.REPRESENTANTE,
                null,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void noSubeArchivosSiLaSolicitudNoProcede() {
        fallaCon("eleccion-no-encontrada", () -> inscribir("X"));

        existeOtro("Distinto", "NVO");
        fallaCon("partido-siglas-repetidas", () -> inscribir("E-1"));
        existeOtro("NUEVO", "OTR");
        fallaCon("partido-nombre-repetido", () -> inscribir("E-1"));
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("representante-con-partido", () -> inscribir("E-1"));

        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void siLaEleccionCambiaDuranteLaSubidaEliminaLosArchivos() {
        e.bloqueadaEn(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido", () -> inscribir("E-1"));

        verify(e.almacenamiento).eliminar(100);
        verify(e.almacenamiento).eliminar(200);
        verify(e.partidos, never()).guardar(any());
    }

    @Test
    void corrigeConservandoLosArchivosQueNoSeEnvian() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));
        DatosPartidoCommand sinDocumento = new DatosPartidoCommand(
                "Nuevo", "NVO", "55500002", EscenarioSolicitudes.IMAGEN, null);

        Partido corregido = corregir.ejecutar(
                5, 3, sinDocumento, EscenarioSolicitudes.CIUDADANO).partido();

        assertThat(corregido.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(corregido.nombre()).isEqualTo("Nuevo");
        assertThat(corregido.logotipoId()).isEqualTo(100);
        assertThat(corregido.documentacionId()).isEqualTo(20);
        verify(e.almacenamiento).eliminar(10);
        verify(e.almacenamiento, never()).eliminar(20);
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                EstadoSolicitud.OBSERVADO,
                EstadoSolicitud.PENDIENTE,
                null,
                7,
                EscenarioSolicitudes.AHORA));
        verify(e.eventos).publishEvent(new PartidoEnviado(
                5,
                "Nuevo",
                "NVO",
                EscenarioSolicitudes.REPRESENTANTE,
                EstadoSolicitud.OBSERVADO,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void corrigeConservandoElLogotipo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));
        DatosPartidoCommand sinLogotipo = new DatosPartidoCommand(
                "Partido", "PAR", "55500002", null, EscenarioSolicitudes.DOCUMENTO);

        Partido corregido = corregir.ejecutar(
                5, 3, sinLogotipo, EscenarioSolicitudes.CIUDADANO).partido();

        assertThat(corregido.logotipoId()).isEqualTo(10);
        assertThat(corregido.documentacionId()).isEqualTo(100);
        verify(e.almacenamiento).eliminar(20);
    }

    @Test
    void rechazaCorreccionesQueNoProceden() {
        fallaCon("partido-no-encontrado", () -> corregir(9, 3, EscenarioSolicitudes.CIUDADANO));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));
        fallaCon("solicitud-ajena", () -> corregir(5, 3, EscenarioSolicitudes.OTRO));
        fallaCon("modificacion-concurrente",
                () -> corregir(5, 2, EscenarioSolicitudes.CIUDADANO));
        existeOtro("nuevo", "OTR");
        fallaCon("partido-nombre-repetido",
                () -> corregir(5, 3, EscenarioSolicitudes.CIUDADANO));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.APROBADO));
        fallaCon("solicitud-no-editable",
                () -> corregir(5, 3, EscenarioSolicitudes.CIUDADANO));
        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void aprobarPublicaElLogotipoYAvisa() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));

        Partido aprobado = revisar(EstadoSolicitud.APROBADO, " ", 3).partido();

        assertThat(aprobado.estado()).isEqualTo(EstadoSolicitud.APROBADO);
        verify(e.almacenamiento).publicar(10);
        verify(e.eventos).publishEvent(new SolicitudRevisada(
                TipoTramite.PARTIDO,
                5,
                "Partido",
                EscenarioSolicitudes.REPRESENTANTE,
                EstadoSolicitud.APROBADO,
                null,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void observarGuardaElMotivoSinPublicarElLogotipo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));

        revisar(EstadoSolicitud.OBSERVADO, "Ilegible", 3);

        verify(e.almacenamiento, never()).publicar(anyLong());
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                EstadoSolicitud.PENDIENTE,
                EstadoSolicitud.OBSERVADO,
                "Ilegible",
                2,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void rechazaRevisionesQueNoProceden() {
        fallaCon("motivo-obligatorio", () -> revisar(EstadoSolicitud.RECHAZADO, null, 3));
        fallaCon("partido-no-encontrado", () -> revisar(EstadoSolicitud.APROBADO, null, 3));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("modificacion-concurrente", () -> revisar(EstadoSolicitud.APROBADO, null, 2));
        e.eleccionEn(EstadoEleccion.PROGRAMADA);
        fallaCon("eleccion-estado-no-permitido",
                () -> revisar(EstadoSolicitud.APROBADO, null, 3));
        verify(e.partidos, never()).guardar(any());
        verifyNoInteractions(e.eventos);
    }

    @Test
    void cadaQuienConsultaLoQueLeCorresponde() {
        Partido partido = EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE);
        e.existe(partido);
        ArchivoContenido archivo = new ArchivoContenido(20, "a.pdf", "application/pdf", null);
        when(e.almacenamiento.abrir(20)).thenReturn(archivo);

        assertThat(consultar.obtener(5, EscenarioSolicitudes.CIUDADANO).partido())
                .isEqualTo(partido);
        assertThat(consultar.abrirDocumentacion(5, EscenarioSolicitudes.REVISOR))
                .isEqualTo(archivo);
        fallaCon("solicitud-ajena", () -> consultar.obtener(5, EscenarioSolicitudes.OTRO));
        fallaCon("solicitud-ajena",
                () -> consultar.abrirDocumentacion(5, EscenarioSolicitudes.OTRO));
        fallaCon("solicitud-ajena",
                () -> consultar.abrirLogotipo(5, EscenarioSolicitudes.OTRO));
        verify(e.almacenamiento, never()).abrir(10);
    }

    @Test
    void losListadosLimitanEstadoYRepresentante() {
        SolicitudPagina solicitud = new SolicitudPagina(0, 20);
        when(e.partidos.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        consultar.listarAprobados("E-1", solicitud);
        consultar.listarSolicitudes(null, EscenarioSolicitudes.CIUDADANO, solicitud);
        consultar.listarSolicitudes(
                EstadoSolicitud.PENDIENTE, EscenarioSolicitudes.REVISOR, solicitud);

        verify(e.partidos).listar(
                new FiltroPartidos(1L, EstadoSolicitud.APROBADO, null), solicitud);
        verify(e.partidos).listar(
                new FiltroPartidos(null, null, EscenarioSolicitudes.REPRESENTANTE), solicitud);
        verify(e.partidos).listar(
                new FiltroPartidos(null, EstadoSolicitud.PENDIENTE, null), solicitud);
    }

    private PartidoDetalle inscribir(String eleccion) {
        return inscribir.ejecutar(eleccion, DATOS, EscenarioSolicitudes.CIUDADANO);
    }

    private PartidoDetalle corregir(long id, long version, Solicitante solicitante) {
        return corregir.ejecutar(id, version, DATOS, solicitante);
    }

    private PartidoDetalle revisar(EstadoSolicitud estado, String motivo, long version) {
        return revisar.ejecutar(
                5,
                new RevisionCommand(estado, motivo, version),
                EscenarioSolicitudes.REVISOR);
    }

    private void existeOtro(String nombre, String siglas) {
        when(e.partidos.buscarActivosConNombreOSiglas(1, "Nuevo", "NVO"))
                .thenReturn(List.of(new Partido(
                        6L,
                        1,
                        nombre,
                        siglas,
                        "55500009",
                        new Cui("1000000000909"),
                        1,
                        2,
                        EstadoSolicitud.PENDIENTE,
                        0,
                        EscenarioSolicitudes.AHORA,
                        EscenarioSolicitudes.AHORA)));
    }
}

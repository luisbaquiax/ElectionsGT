package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.VerificadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.consultar.ConsultarCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.corregir.CorregirCandidaturaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.inscribir.InscribirCandidaturaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.revisar.RevisarCandidaturaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RevisionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Revision;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CandidaturasUseCaseTest {

    private static final Cui CANDIDATO = new Cui("2000000000101");

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final ICandidaturaRepository candidaturas = mock(ICandidaturaRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final ICiudadanoLookup ciudadanos = mock(ICiudadanoLookup.class);
    private final ReglasCandidatura reglas =
            new ReglasCandidatura(e.partidos, centros, candidaturas);
    private final VerificadorCiudadano verificador = new VerificadorCiudadano(ciudadanos);
    private final DetalleCandidaturas detalle =
            new DetalleCandidaturas(e.elecciones, e.partidos, e.revisiones);
    private final InscribirCandidaturaUseCase inscribir = new InscribirCandidaturaUseCase(
            e.elecciones, candidaturas, reglas, verificador, e.archivos, e.registro, detalle,
            e.transaccion, e.reloj);
    private final CorregirCandidaturaUseCase corregir = new CorregirCandidaturaUseCase(
            e.elecciones, e.partidos, candidaturas, reglas, verificador, e.archivos, e.registro,
            detalle, e.transaccion, e.reloj);
    private final RevisarCandidaturaUseCase revisar = new RevisarCandidaturaUseCase(
            e.elecciones, e.partidos, candidaturas, e.archivos, e.registro, detalle, e.reloj);
    private final ConsultarCandidaturas consultar = new ConsultarCandidaturas(
            e.elecciones, e.partidos, candidaturas, detalle, e.archivos);

    @BeforeEach
    void partidoAprobadoYCandidatoElegible() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.APROBADO));
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
        when(ciudadanos.buscarPorCui(CANDIDATO)).thenReturn(Optional.of(new CiudadanoResumen(
                CANDIDATO, "Ana Lucía", "Pérez", LocalDate.of(1980, 1, 1), "09", "0901", true)));
        when(candidaturas.guardar(any())).thenAnswer(llamada -> conId(llamada.getArgument(0)));
    }

    @Test
    void inscribeEnElPartidoDelRepresentanteConElNombreDeRenap() {
        Candidatura inscrita = inscribir(alcaldia()).candidatura();

        assertThat(inscrita.partidoId()).isEqualTo(5);
        assertThat(inscrita.nombre()).isEqualTo("Ana Lucía Pérez");
        assertThat(inscrita.municipio()).isEqualTo("0101");
        assertThat(inscrita.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(inscrita.fotografiaId()).isEqualTo(100);
        assertThat(inscrita.documentoId()).isEqualTo(200);
        verify(e.revisiones).agregar(TipoTramite.CANDIDATURA, 9, new Revision(
                null, EstadoSolicitud.PENDIENTE, null, 7, EscenarioSolicitudes.AHORA));
        verify(e.eventos).publishEvent(new CandidaturaEnviada(
                9,
                "Ana Lucía Pérez",
                Cargo.ALCALDIA,
                "0101",
                EscenarioSolicitudes.REPRESENTANTE,
                null,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void elMunicipioDependeDelCargo() {
        fallaCon("municipio-no-corresponde",
                () -> inscribir(datos(CANDIDATO, Cargo.ALCALDIA, null)));
        fallaCon("municipio-no-corresponde",
                () -> inscribir(datos(CANDIDATO, Cargo.PRESIDENCIA, "0101")));
        fallaCon("municipio-sin-centros",
                () -> inscribir(datos(CANDIDATO, Cargo.ALCALDIA, "0901")));
        assertThat(inscribir(datos(CANDIDATO, Cargo.PRESIDENCIA, null)).candidatura()
                .municipio()).isNull();
    }

    @Test
    void noConsultaRenapSiLaSolicitudNoProcede() {
        fallaCon("candidato-es-representante", () -> inscribir(datos(
                EscenarioSolicitudes.REPRESENTANTE, Cargo.PRESIDENCIA, null)));

        Candidatura otra = candidatura(8L, EstadoSolicitud.PENDIENTE);
        when(candidaturas.buscarActivaEnCargo(5, Cargo.ALCALDIA, "0101"))
                .thenReturn(Optional.of(otra));
        fallaCon("cargo-ya-ocupado", () -> inscribir(alcaldia()));
        when(candidaturas.buscarActivaDe(1, CANDIDATO)).thenReturn(Optional.of(otra));
        fallaCon("candidato-repetido", () -> inscribir(alcaldia()));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("partido-no-aprobado", () -> inscribir(alcaldia()));
        when(e.partidos.buscarActivoDe(1, EscenarioSolicitudes.REPRESENTANTE))
                .thenReturn(Optional.empty());
        fallaCon("partido-no-aprobado", () -> inscribir(alcaldia()));

        verifyNoInteractions(ciudadanos, e.almacenamiento);
    }

    @Test
    void siFallaRenapNoSubeArchivosNiGuarda() {
        when(ciudadanos.buscarPorCui(CANDIDATO)).thenThrow(
                new ExternalServiceException("renap-no-disponible", "x", null, null));

        fallaCon("renap-no-disponible", () -> inscribir(alcaldia()));

        verifyNoInteractions(e.almacenamiento);
        verify(candidaturas, never()).guardar(any());
    }

    @Test
    void siLaEleccionCambiaDuranteLaSubidaEliminaLosArchivos() {
        e.bloqueadaEn(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido", () -> inscribir(alcaldia()));

        verify(e.almacenamiento).eliminar(100);
        verify(e.almacenamiento).eliminar(200);
    }

    @Test
    void corrigeTodosLosCamposYConservaLosArchivosQueNoSeEnvian() {
        existe(EstadoSolicitud.OBSERVADO);

        Candidatura corregida = corregir.ejecutar(
                9,
                4,
                new DatosCandidaturaCommand(CANDIDATO, Cargo.PRESIDENCIA, null, null, null),
                EscenarioSolicitudes.CIUDADANO).candidatura();

        assertThat(corregida.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(corregida.cargo()).isEqualTo(Cargo.PRESIDENCIA);
        assertThat(corregida.municipio()).isNull();
        assertThat(corregida.fotografiaId()).isEqualTo(30);
        assertThat(corregida.documentoId()).isEqualTo(40);
        verify(e.eventos).publishEvent(new CandidaturaEnviada(
                9,
                "Ana Lucía Pérez",
                Cargo.PRESIDENCIA,
                null,
                EscenarioSolicitudes.REPRESENTANTE,
                EstadoSolicitud.OBSERVADO,
                EscenarioSolicitudes.AHORA));
        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void alCorregirNoChocaConsigoMismaYSustituyeLosArchivos() {
        Candidatura propia = existe(EstadoSolicitud.OBSERVADO);
        when(candidaturas.buscarActivaDe(1, CANDIDATO)).thenReturn(Optional.of(propia));
        when(candidaturas.buscarActivaEnCargo(5, Cargo.ALCALDIA, "0101"))
                .thenReturn(Optional.of(propia));

        Candidatura corregida = corregir(4, EscenarioSolicitudes.CIUDADANO).candidatura();

        assertThat(corregida.fotografiaId()).isEqualTo(100);
        assertThat(corregida.documentoId()).isEqualTo(200);
        verify(e.almacenamiento).eliminar(30);
        verify(e.almacenamiento).eliminar(40);
    }

    @Test
    void rechazaCorreccionesQueNoProceden() {
        fallaCon("candidatura-no-encontrada",
                () -> corregir(4, EscenarioSolicitudes.CIUDADANO));
        existe(EstadoSolicitud.OBSERVADO);
        fallaCon("solicitud-ajena", () -> corregir(4, EscenarioSolicitudes.OTRO));
        fallaCon("modificacion-concurrente",
                () -> corregir(3, EscenarioSolicitudes.CIUDADANO));
        existe(EstadoSolicitud.PENDIENTE);
        fallaCon("solicitud-no-editable",
                () -> corregir(4, EscenarioSolicitudes.CIUDADANO));
    }

    @Test
    void aprobarPublicaLaFotografiaYAvisaAlRepresentante() {
        existe(EstadoSolicitud.PENDIENTE);

        revisar(EstadoSolicitud.APROBADO, null);

        verify(e.almacenamiento).publicar(30);
        verify(e.eventos).publishEvent(new SolicitudRevisada(
                TipoTramite.CANDIDATURA,
                9,
                "Ana",
                EscenarioSolicitudes.REPRESENTANTE,
                EstadoSolicitud.APROBADO,
                null,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void rechazarNoPublicaLaFotografiaYEsFinal() {
        existe(EstadoSolicitud.PENDIENTE);
        revisar(EstadoSolicitud.RECHAZADO, "Documento ajeno");
        verify(e.almacenamiento, never()).publicar(anyLong());

        existe(EstadoSolicitud.RECHAZADO);
        fallaCon("revision-no-permitida", () -> revisar(EstadoSolicitud.APROBADO, null));
    }

    @Test
    void cadaQuienConsultaLoQueLeCorresponde() {
        Candidatura candidatura = existe(EstadoSolicitud.PENDIENTE);

        assertThat(consultar.obtener(9, EscenarioSolicitudes.REVISOR).candidatura())
                .isEqualTo(candidatura);
        consultar.abrirFotografia(9, EscenarioSolicitudes.CIUDADANO);
        consultar.abrirDocumento(9, EscenarioSolicitudes.CIUDADANO);
        verify(e.almacenamiento).abrir(30);
        verify(e.almacenamiento).abrir(40);
        fallaCon("solicitud-ajena",
                () -> consultar.abrirDocumento(9, EscenarioSolicitudes.OTRO));
    }

    @Test
    void losListadosLimitanEstadoYRepresentante() {
        SolicitudPagina solicitud = new SolicitudPagina(0, 20);
        when(candidaturas.listar(any(), any())).thenReturn(new Pagina<>(List.of(), 0, 20, 0));

        consultar.listarAprobadas("E-1", Cargo.ALCALDIA, "0101", solicitud);
        consultar.listarSolicitudes(
                null, null, null, EscenarioSolicitudes.CIUDADANO, solicitud);
        consultar.listarSolicitudes(
                EstadoSolicitud.OBSERVADO, null, null, EscenarioSolicitudes.REVISOR, solicitud);

        verify(candidaturas).listar(new FiltroCandidaturas(
                1L, EstadoSolicitud.APROBADO, null, Cargo.ALCALDIA, "0101"), solicitud);
        verify(candidaturas).listar(new FiltroCandidaturas(
                null, null, EscenarioSolicitudes.REPRESENTANTE, null, null), solicitud);
        verify(candidaturas).listar(new FiltroCandidaturas(
                null, EstadoSolicitud.OBSERVADO, null, null, null), solicitud);
    }

    private CandidaturaDetalle inscribir(DatosCandidaturaCommand datos) {
        return inscribir.ejecutar("E-1", datos, EscenarioSolicitudes.CIUDADANO);
    }

    private CandidaturaDetalle corregir(long version, Solicitante solicitante) {
        return corregir.ejecutar(9, version, alcaldia(), solicitante);
    }

    private void revisar(EstadoSolicitud estado, String motivo) {
        revisar.ejecutar(
                9,
                new RevisionCommand(estado, motivo, 4),
                EscenarioSolicitudes.REVISOR);
    }

    private Candidatura existe(EstadoSolicitud estado) {
        Candidatura candidatura = candidatura(9L, estado);
        when(candidaturas.buscar(9)).thenReturn(Optional.of(candidatura));
        return candidatura;
    }

    private static DatosCandidaturaCommand alcaldia() {
        return datos(CANDIDATO, Cargo.ALCALDIA, "0101");
    }

    private static DatosCandidaturaCommand datos(Cui cui, Cargo cargo, String municipio) {
        return new DatosCandidaturaCommand(
                cui,
                cargo,
                municipio,
                EscenarioSolicitudes.IMAGEN,
                EscenarioSolicitudes.DOCUMENTO);
    }

    private static Candidatura candidatura(Long id, EstadoSolicitud estado) {
        return new Candidatura(
                id,
                1,
                5,
                CANDIDATO,
                "Ana",
                Cargo.ALCALDIA,
                "0101",
                30,
                40,
                estado,
                4,
                EscenarioSolicitudes.AHORA,
                EscenarioSolicitudes.AHORA);
    }

    private static Candidatura conId(Candidatura candidatura) {
        return candidatura.id() != null ? candidatura : new Candidatura(
                9L,
                candidatura.eleccionId(),
                candidatura.partidoId(),
                candidatura.ciudadano(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.fotografiaId(),
                candidatura.documentoId(),
                candidatura.estado(),
                candidatura.version(),
                candidatura.creadaEn(),
                candidatura.actualizadaEn());
    }
}

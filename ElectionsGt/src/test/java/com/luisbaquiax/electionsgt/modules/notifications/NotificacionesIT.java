package com.luisbaquiax.electionsgt.modules.notifications;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.recuperar.application.RecuperarPendientesUseCase;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Recorre los trámites reales con un servidor SMTP local. */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class NotificacionesIT {

    private static final String CUI = "1000000000101";
    private static final String CORREO = "ana@example.com";
    private static final RequestPostProcessor ADMIN = personal("ADMINISTRADOR_ELECTORAL");
    private static final RequestPostProcessor REVISOR = personal("REVISOR_ELECTORAL");
    private static final int PUERTO = puertoLibre();

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgres:17-alpine"));

    private static GreenMail smtp = iniciarSmtp();

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transaccion;
    @Autowired
    private ApplicationEventPublisher eventos;
    @Autowired
    private RecuperarPendientesUseCase recuperarPendientes;
    @MockitoBean
    private ICiudadanoLookup ciudadanos;

    @DynamicPropertySource
    static void configurarCorreo(DynamicPropertyRegistry registro) {
        registro.add("spring.mail.host", () -> "127.0.0.1");
        registro.add("spring.mail.port", () -> PUERTO);
    }

    @BeforeEach
    void preparar() {
        if (smtp == null)
            smtp = iniciarSmtp();
        smtp.reset();
        jdbc.execute("""
                truncate notifications.notification, adminelectoral.election,
                    adminelectoral.polling_center, adminelectoral.party, files.stored_file cascade
                """);
        jdbc.update("""
                insert into users.app_user (username, cui, email, password_hash, role)
                values (?, ?, ?, 'x', 'CIUDADANO') on conflict do nothing
                """, CUI, CUI, CORREO);
        jdbc.update("""
                insert into adminelectoral.election
                    (code, name, party_registration_deadline, candidacy_registration_deadline,
                     voter_registration_deadline, voting_start, voting_end)
                values ('E-1', 'Elección', now() - interval '2 days', now() - interval '1 day',
                        now() + interval '3 days', now() + interval '4 days',
                        now() + interval '5 days')
                """);
        jdbc.update("""
                insert into files.stored_file
                    (bucket, object_key, original_name, content_type, size_bytes,
                     uploaded_by_user_id)
                values ('b', 'k', 'logo.png', 'image/png', 9, 1)
                """);
        jdbc.update("""
                insert into adminelectoral.party
                    (election_id, name, acronym, phone, representative_cui,
                     logo_file_id, documentation_file_id)
                select e.id, 'Alianza Ñandú', 'ALI', '55500001', ?, f.id, f.id
                from adminelectoral.election e, files.stored_file f
                """, CUI);
    }

    @AfterAll
    static void detener() {
        detenerSmtp();
    }

    @Test
    void aprobarUnPartidoLoNotificaAlRepresentante() throws Exception {
        revisar("APROBADO", "").andExpect(status().isOk());
        esperar("ENVIADA");

        MimeMessage recibido = smtp.getReceivedMessages()[0];
        assertThat(recibido.getAllRecipients()[0]).hasToString(CORREO);
        assertThat(recibido.getFrom()[0]).hasToString("electionsgt@example.com");
        assertThat(recibido.getSubject()).isEqualTo("Solicitud de partido: APROBADO");
        assertThat(contenido(recibido)).contains("Nombre: Alianza Ñandú", "<html");

        mockMvc.perform(get("/api/notificaciones?estado=ENVIADA").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].destinatario").value(CORREO))
                .andExpect(jsonPath("$.contenido[0].tramite").value("PARTIDO"))
                .andExpect(jsonPath("$.contenido[0].estadoTramite").value("APROBADO"))
                .andExpect(jsonPath("$.contenido[0].intentos").value(1))
                .andExpect(jsonPath("$.contenido[0].enviadaEn").isNotEmpty())
                .andExpect(jsonPath("$.contenido[0].contenido").doesNotExist());
        mockMvc.perform(get("/api/notificaciones?estado=FALLIDA").with(ADMIN))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void empadronarseNotificaElCentroYLaMesa() throws Exception {
        jdbc.update("update adminelectoral.election set status = 'PROGRAMADA'");
        jdbc.update("""
                insert into adminelectoral.polling_center
                    (election_id, code, name, address, department_code, municipality_code)
                select id, 'C-1', 'Escuela Central', 'Zona 1', '01', '0101'
                from adminelectoral.election
                """);
        jdbc.update("""
                insert into adminelectoral.polling_table (center_id, code, capacity)
                select id, 'M-1', 5 from adminelectoral.polling_center
                """);
        when(ciudadanos.buscarPorCui(new Cui(CUI))).thenReturn(Optional.of(
                new CiudadanoResumen(
                        new Cui(CUI), "Ana", "Pérez", LocalDate.of(1980, 1, 1),
                        "01", "0101", true)));

        mockMvc.perform(post("/api/elecciones/E-1/empadronamiento").with(jwt()
                        .jwt(token -> token.subject("101").claim("cui", CUI))
                        .authorities(new SimpleGrantedAuthority("ROLE_CIUDADANO"))))
                .andExpect(status().isCreated());
        esperar("ENVIADA");

        assertThat(contenido(smtp.getReceivedMessages()[0]))
                .contains("Centro: Escuela Central", "Mesa: M-1");
    }

    @Test
    void conElServidorCaidoElTramiteSeConfirmaYSePuedeReintentar() throws Exception {
        detenerSmtp();
        revisar("RECHAZADO", "Documento falso").andExpect(status().isOk());
        esperar("FALLIDA");

        assertThat(jdbc.queryForObject(
                "select status from adminelectoral.party", String.class)).isEqualTo("RECHAZADO");
        mockMvc.perform(get("/api/notificaciones").with(ADMIN))
                .andExpect(jsonPath("$.contenido[0].motivo").value("Documento falso"))
                .andExpect(jsonPath("$.contenido[0].ultimoError").value(
                        "No se pudo conectar con el servidor de correo o no respondió."));

        smtp = iniciarSmtp();
        reintentar(notificacion()).andExpect(status().isAccepted())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        esperar("ENVIADA");
        assertThat(smtp.getReceivedMessages()).hasSize(1);
        assertThat(jdbc.queryForObject(
                "select attempts from notifications.notification", Integer.class)).isEqualTo(2);
        error(reintentar(notificacion()), 409, "notificacion-no-reintentable");
    }

    @RepeatedTest(5)
    void dosReintentosSimultaneosEnvianUnCorreo() throws Exception {
        guardarNotificacion("FALLIDA");
        long id = notificacion();
        CyclicBarrier salida = new CyclicBarrier(2);
        List<Integer> estados = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> respuestas = new ArrayList<>();
            for (int i = 0; i < 2; i++)
                respuestas.add(hilos.submit(() -> {
                    salida.await();
                    return reintentar(id).andReturn().getResponse().getStatus();
                }));
            for (Future<Integer> respuesta : respuestas)
                estados.add(respuesta.get());
        }

        assertThat(estados).containsExactlyInAnyOrder(202, 409);
        esperar("ENVIADA");
        assertThat(smtp.getReceivedMessages()).hasSize(1);
    }

    @Test
    void unTramiteRevertidoNoDejaNotificacionNiCorreo() {
        transaccion.executeWithoutResult(estado -> {
            eventos.publishEvent(new SolicitudRevisada(
                    TipoTramite.PARTIDO,
                    1,
                    "Alianza",
                    new Cui(CUI),
                    EstadoSolicitud.APROBADO,
                    null,
                    Instant.now()));
            estado.setRollbackOnly();
        });

        assertThat(contar()).isZero();
        assertThat(smtp.waitForIncomingEmail(300, 1)).isFalse();
    }

    /** El registro no abre transacción: comprueba también el evento sin ella. */
    @Test
    void registrarseEnviaLaBienvenida() throws Exception {
        Cui nuevo = new Cui("1000000000999");
        jdbc.update("delete from users.app_user where username = ?", nuevo.valor());
        when(ciudadanos.buscarPorCui(nuevo)).thenReturn(Optional.of(
                new CiudadanoResumen(
                        nuevo, "Luz", "Paz", LocalDate.of(1980, 1, 1), "01", "0101", true)));

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cui":"%s","correo":"luz@example.com","contrasena":"clave-segura"}
                                """.formatted(nuevo.valor())))
                .andExpect(status().isCreated());
        await().atMost(Duration.ofSeconds(15)).until(() -> contar() == 1);
        esperar("ENVIADA");

        MimeMessage recibido = smtp.getReceivedMessages()[0];
        assertThat(recibido.getAllRecipients()[0]).hasToString("luz@example.com");
        assertThat(recibido.getSubject()).isEqualTo("Cuenta registrada");
        assertThat(contenido(recibido)).doesNotContain(nuevo.valor(), "clave-segura");
    }

    @Test
    void unAvisoSoloSeRegistraSiSeConfirmaLaOperacion() throws Exception {
        PartidoEnviado envio = envio();
        transaccion.executeWithoutResult(estado -> {
            eventos.publishEvent(envio);
            estado.setRollbackOnly();
        });
        assertThat(smtp.waitForIncomingEmail(300, 1)).isFalse();
        assertThat(contar()).isZero();

        transaccion.executeWithoutResult(estado -> eventos.publishEvent(envio));
        await().atMost(Duration.ofSeconds(15)).until(() -> contar() == 1);
        esperar("ENVIADA");
        assertThat(contenido(smtp.getReceivedMessages()[0])).contains("Recibimos su solicitud");
    }

    @Test
    void siUnAvisoNoSePuedeGuardarLaOperacionSeConserva() {
        jdbc.execute("alter table notifications.notification add constraint prueba "
                + "check (procedure_type <> 'PARTIDO')");
        try {
            transaccion.executeWithoutResult(estado -> {
                jdbc.update("update adminelectoral.election set name = 'Confirmada'");
                eventos.publishEvent(envio());
            });

            assertThat(smtp.waitForIncomingEmail(500, 1)).isFalse();
            assertThat(contar()).isZero();
            assertThat(jdbc.queryForObject(
                    "select name from adminelectoral.election", String.class))
                    .isEqualTo("Confirmada");
        } finally {
            jdbc.execute("alter table notifications.notification drop constraint prueba");
        }
    }

    @Test
    void unaInterrumpidaQuedaFallidaAlArrancar() {
        guardarNotificacion("PENDIENTE");

        recuperarPendientes.ejecutar();

        assertThat(estadoEnvio()).isEqualTo("FALLIDA");
    }

    @Test
    void soloElAdministradorLasConsultaYReintenta() throws Exception {
        mockMvc.perform(get("/api/notificaciones")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/notificaciones/1/reintentos"))
                .andExpect(status().isUnauthorized());
        error(mockMvc.perform(get("/api/notificaciones").with(REVISOR)), 403, "acceso-denegado");
        error(mockMvc.perform(post("/api/notificaciones/1/reintentos").with(REVISOR)),
                403, "acceso-denegado");
        error(reintentar(999_999), 404, "notificacion-no-encontrada");
        error(mockMvc.perform(get("/api/notificaciones?estado=OTRO").with(ADMIN)),
                400, "validacion");
    }

    private static PartidoEnviado envio() {
        return new PartidoEnviado(1, "Alianza", "ALI", new Cui(CUI), null, Instant.now());
    }

    /** Las dos versiones del correo, ya decodificadas: texto plano y HTML. */
    private static String contenido(Part parte) throws Exception {
        if (!(parte.getContent() instanceof Multipart partes))
            return parte.getContent().toString();
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < partes.getCount(); i++)
            texto.append(contenido(partes.getBodyPart(i)));
        return texto.toString();
    }

    private ResultActions revisar(String estado, String motivo) throws Exception {
        long id = jdbc.queryForObject("select id from adminelectoral.party", Long.class);
        return mockMvc.perform(post("/api/partidos/" + id + "/revisiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"estado":"%s","motivo":"%s","version":0}
                        """.formatted(estado, motivo))
                .with(REVISOR));
    }

    private ResultActions reintentar(long id) throws Exception {
        return mockMvc.perform(
                post("/api/notificaciones/" + id + "/reintentos").with(ADMIN));
    }

    private static void error(ResultActions respuesta, int http, String codigo)
            throws Exception {

        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    private void guardarNotificacion(String estado) {
        jdbc.update("""
                insert into notifications.notification
                    (recipient_email, procedure_type, reference_id, procedure_status,
                     subject, data, send_status)
                values (?, 'PARTIDO', 1, 'APROBADO', 'Asunto', '{"nombre": "Alianza"}', ?)
                """, CORREO, estado);
    }

    private void esperar(String estado) {
        await().atMost(Duration.ofSeconds(15)).until(() -> estado.equals(estadoEnvio()));
    }

    private String estadoEnvio() {
        return jdbc.queryForObject(
                "select send_status from notifications.notification", String.class);
    }

    private long notificacion() {
        return jdbc.queryForObject("select id from notifications.notification", Long.class);
    }

    private long contar() {
        return jdbc.queryForObject(
                "select count(*) from notifications.notification", Long.class);
    }

    private static RequestPostProcessor personal(String rol) {
        return jwt()
                .jwt(token -> token.subject("2"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    private static GreenMail iniciarSmtp() {
        GreenMail servidor = new GreenMail(new ServerSetup(PUERTO, "127.0.0.1", "smtp"));
        servidor.start();
        return servidor;
    }

    private static void detenerSmtp() {
        if (smtp != null)
            smtp.stop();
        smtp = null;
    }

    private static int puertoLibre() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}

package com.luisbaquiax.electionsgt.modules.adminelectoral;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PadronIT extends EntornoPadron {

    private static final String EMPADRONAMIENTO = ELECCION + "/empadronamiento";
    private static final String PADRON = ELECCION + "/padron";
    private static final String OCUPACION = ELECCION + "/ocupacion";
    private static final RequestPostProcessor ADMIN = personal("ADMINISTRADOR_ELECTORAL");
    private static final LocalDate ADULTO = LocalDate.of(1980, 1, 1);

    @Autowired
    private IPadronLookup padron;
    @Autowired
    private ICandidaturaLookup candidaturas;

    @BeforeEach
    void crearMesas() {
        mesa("C-1", "M-1", 1);
        mesa("C-1", "M-2", 2);
    }

    @Test
    void asignaLaMesaConMasLugaresYEnEmpateLaPrimera() throws Exception {
        empadronar(ANA).andExpect(status().isCreated())
                .andExpect(jsonPath("$.municipio").value("0101"))
                .andExpect(jsonPath("$.centro").value("C-1"))
                .andExpect(jsonPath("$.direccion").value("Parque"))
                .andExpect(jsonPath("$.mesa").value("M-2"));
        empadronar(LUIS).andExpect(status().isCreated())
                .andExpect(jsonPath("$.mesa").value("M-1"));

        consultar(EMPADRONAMIENTO, ciudadano(ANA)).andExpect(status().isOk())
                .andExpect(jsonPath("$.mesa").value("M-2"))
                .andExpect(jsonPath("$.cui").doesNotExist());
        error(empadronar(ANA), 409, "ya-empadronado");
        assertThat(ocupados()).isEqualTo(2);
    }

    @Test
    void cadaRechazoDaSuMotivoYNoRegistraNada() throws Exception {
        error(consultar(EMPADRONAMIENTO, ciudadano(ANA)), 404, "empadronamiento-no-encontrado");

        residente(ANA, "0102", ADULTO, true);
        error(empadronar(ANA), 422, "municipio-sin-centros");
        residente(ANA, "0101", ADULTO, false);
        error(empadronar(ANA), 422, "ciudadano-inhabilitado");
        residente(ANA, "0101", LocalDate.now().minusYears(17), true);
        error(empadronar(ANA), 422, "ciudadano-menor-de-edad");
        when(ciudadanos.buscarPorCui(new Cui(ANA))).thenReturn(Optional.empty());
        error(empadronar(ANA), 422, "ciudadano-no-encontrado");
        when(ciudadanos.buscarPorCui(new Cui(LUIS))).thenThrow(
                new ExternalServiceTimeoutException(
                        "renap-sin-respuesta", "Sin respuesta.", null));
        error(empadronar(LUIS), 504, "renap-sin-respuesta");

        jdbc.update("""
                update adminelectoral.election
                set voter_registration_deadline = now() - interval '1 hour'
                """);
        error(empadronar(ANA), 409, "plazo-vencido");
        jdbc.update("update adminelectoral.election set status = 'CONFIGURACION'");
        error(empadronar(ANA), 409, "eleccion-estado-no-permitido");

        assertThat(contar("adminelectoral.voter_registration")).isZero();
        assertThat(ocupados()).isZero();
    }

    @Test
    void aplicaLosPermisos() throws Exception {
        mockMvc.perform(post(EMPADRONAMIENTO)).andExpect(status().isUnauthorized());
        for (String ruta : List.of(EMPADRONAMIENTO, PADRON, OCUPACION))
            mockMvc.perform(get(ruta)).andExpect(status().isUnauthorized());

        error(mockMvc.perform(post(EMPADRONAMIENTO).with(ADMIN)), 403, "acceso-denegado");
        error(consultar(EMPADRONAMIENTO, revisor()), 403, "acceso-denegado");
        for (String ruta : List.of(PADRON, OCUPACION)) {
            error(consultar(ruta, ciudadano(ANA)), 403, "acceso-denegado");
            error(consultar(ruta, revisor()), 403, "acceso-denegado");
        }
    }

    @Test
    void elAdministradorListaElPadronConFiltros() throws Exception {
        empadronar(ANA).andExpect(status().isCreated());
        empadronar(LUIS).andExpect(status().isCreated());

        consultar(PADRON + "?tamano=1", ADMIN).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.contenido.length()").value(1))
                .andExpect(jsonPath("$.contenido[0].cui").value(ANA))
                .andExpect(jsonPath("$.contenido[0].departamento").value("01"));
        consultar(PADRON + "?departamento=01&municipio=0101&centro=C-1&mesa=M-1", ADMIN)
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].cui").value(LUIS));
        consultar(PADRON + "?municipio=0102", ADMIN).andExpect(jsonPath("$.total").value(0));
        error(consultar(PADRON + "?municipio=x", ADMIN), 400, "validacion");
        error(consultar("/api/elecciones/OTRA/padron", ADMIN), 404, "eleccion-no-encontrada");
    }

    @Test
    void sumaLaOcupacionEnCadaNivel() throws Exception {
        centroSinMesas();
        empadronar(ANA).andExpect(status().isCreated());

        consultar(OCUPACION, ADMIN).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].departamento").value("01"))
                .andExpect(jsonPath("$.contenido[0].municipio").isEmpty())
                .andExpect(jsonPath("$.contenido[0].capacidad").value(3))
                .andExpect(jsonPath("$.contenido[0].ocupados").value(1))
                .andExpect(jsonPath("$.contenido[0].disponibles").value(2));
        consultar(OCUPACION + "?nivel=MUNICIPIO", ADMIN)
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.contenido[1].municipio").value("0102"))
                .andExpect(jsonPath("$.contenido[1].capacidad").value(0));
        consultar(OCUPACION + "?nivel=CENTRO&centro=C-1", ADMIN)
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].nombreCentro").value("Centro"))
                .andExpect(jsonPath("$.contenido[0].ocupados").value(1));
        consultar(OCUPACION + "?nivel=MESA&tamano=1&pagina=1", ADMIN)
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.contenido[0].mesa").value("M-2"))
                .andExpect(jsonPath("$.contenido[0].disponibles").value(1));
        error(consultar(OCUPACION + "?nivel=PAIS", ADMIN), 400, "validacion");
    }

    @Test
    void ofreceAVotingElPadronYLaPapeleta() throws Exception {
        centroSinMesas();
        empadronar(ANA).andExpect(status().isCreated());
        long eleccion = jdbc.queryForObject("select id from adminelectoral.election", Long.class);

        EmpadronamientoResumen resumen = padron.buscar(eleccion, new Cui(ANA)).orElseThrow();
        assertThat(resumen.municipio()).isEqualTo("0101");
        assertThat(resumen.mesaId()).isEqualTo(jdbc.queryForObject(
                "select table_id from adminelectoral.voter_registration", Long.class));
        assertThat(padron.buscar(eleccion, new Cui(LUIS))).isEmpty();
        assertThat(padron.contarPorMunicipio(eleccion)).containsExactly(
                new EmpadronadosMunicipio("01", "0101", 1),
                new EmpadronadosMunicipio("01", "0102", 0));

        DatosElectorales.candidatura(jdbc, null, "APROBADO");
        DatosElectorales.candidatura(jdbc, "0101", "APROBADO");
        DatosElectorales.candidatura(jdbc, "0102", "APROBADO");
        DatosElectorales.candidatura(jdbc, "0103", "PENDIENTE");
        assertThat(candidaturas.listarPapeleta(eleccion, "0101"))
                .extracting(CandidaturaResumen::municipio)
                .containsExactly(null, "0101");
        assertThat(candidaturas.listarPapeleta(eleccion, "0103"))
                .singleElement()
                .extracting(CandidaturaResumen::partido)
                .isEqualTo("Partido");
    }

    private void centroSinMesas() {
        jdbc.update("""
                insert into adminelectoral.polling_center
                    (election_id, code, name, address, department_code, municipality_code)
                select id, 'C-2', 'Otro', 'Parque', '01', '0102' from adminelectoral.election
                """);
    }
}

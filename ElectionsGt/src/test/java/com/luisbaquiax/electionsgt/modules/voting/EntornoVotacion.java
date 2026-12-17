package com.luisbaquiax.electionsgt.modules.voting;

import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Elección ABIERTA con PostgreSQL real. ANA y LUIS votan en 0101 y EVA en 0901; hay dos
 * candidaturas a presidencia y una a cada alcaldía.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class EntornoVotacion {

    static final String ELECCION = "/api/elecciones/EG-PRUEBA";
    static final String VOTOS = ELECCION + "/votos";
    static final String ANA = "1000000000101";
    static final String LUIS = "1000000000202";
    static final String EVA = "1000000000909";
    static final String EN_BLANCO = """
            {"selecciones":[{"cargo":"PRESIDENCIA","votoEnBlanco":true},
                            {"cargo":"ALCALDIA","votoEnBlanco":true}]}
            """;

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgres:17-alpine"));

    static {
        POSTGRES.start();
    }

    @Autowired
    MockMvc mockMvc;
    @Autowired
    JdbcTemplate jdbc;
    @MockitoBean
    ITerritorioLookup territorios;

    @BeforeEach
    void abrirEleccion() {
        jdbc.execute("""
                truncate adminelectoral.election, adminelectoral.polling_center,
                    adminelectoral.party, adminelectoral.candidacy, voting.participation,
                    voting.ballot, voting.result_publication cascade
                """);
        jdbc.update("""
                insert into adminelectoral.election
                    (code, name, party_registration_deadline, candidacy_registration_deadline,
                     voter_registration_deadline, voting_start, voting_end, status)
                values ('EG-PRUEBA', 'Elección', now() - interval '5 days',
                        now() - interval '4 days', now() - interval '3 days',
                        now() - interval '1 hour', now() + interval '1 hour', 'ABIERTA')
                """);
        for (String municipio : new String[] {"0101", "0901"}) {
            jdbc.update("""
                    insert into adminelectoral.polling_center
                        (election_id, code, name, address, department_code, municipality_code)
                    select id, 'C-' || ?, 'Centro', 'Parque', left(?, 2), ?
                    from adminelectoral.election
                    """, municipio, municipio, municipio);
            jdbc.update("""
                    insert into adminelectoral.polling_table (center_id, code, capacity, occupied)
                    select id, 'M-1', 10, ? from adminelectoral.polling_center
                    where municipality_code = ?
                    """, municipio.equals("0101") ? 2 : 1, municipio);
        }
        empadronar(ANA, "0101");
        empadronar(LUIS, "0101");
        empadronar(EVA, "0901");
        candidatura("AAA", null);
        candidatura("BBB", null);
        candidatura("AAA", "0101");
        candidatura("AAA", "0901");
    }

    private void empadronar(String cui, String municipio) {
        jdbc.update("""
                insert into adminelectoral.voter_registration
                    (election_id, citizen_cui, table_id, municipality_code, enabled, verified_at)
                select c.election_id, ?, t.id, ?, true, now()
                from adminelectoral.polling_table t
                join adminelectoral.polling_center c on c.id = t.center_id
                where c.municipality_code = ?
                """, cui, municipio, municipio);
    }

    /** El CUI del candidato se forma con su partido y municipio para no repetirse. */
    private void candidatura(String siglas, String municipio) {
        String representante = siglas.equals("AAA") ? "3000000000101" : "3000000000202";
        jdbc.update("""
                insert into adminelectoral.party
                    (election_id, name, acronym, phone, representative_cui,
                     logo_file_id, documentation_file_id, status)
                select id, 'Partido ' || ?, ?, '55500001', ?, 1, 2, 'APROBADO'
                from adminelectoral.election
                on conflict do nothing
                """, siglas, siglas, representante);
        jdbc.update("""
                insert into adminelectoral.candidacy
                    (election_id, party_id, citizen_cui, candidate_name, position,
                     municipality_code, photo_file_id, legal_document_file_id, status)
                select election_id, id, ?, 'Candidato ' || acronym, ?, ?, 3, 4, 'APROBADO'
                from adminelectoral.party where acronym = ?
                """,
                (siglas.equals("AAA") ? "41000000" : "42000000")
                        + (municipio == null ? "00000" : "0" + municipio),
                municipio == null ? "PRESIDENCIA" : "ALCALDIA",
                municipio,
                siglas);
    }

    long candidaturaDe(String siglas, String municipio) {
        return jdbc.queryForObject("""
                select c.id from adminelectoral.candidacy c
                join adminelectoral.party p on p.id = c.party_id
                where p.acronym = ? and c.municipality_code is not distinct from ?
                """, Long.class, siglas, municipio);
    }

    static String voto(long presidencia, long alcaldia) {
        return """
                {"selecciones":[{"cargo":"PRESIDENCIA","candidaturaId":%d},
                                {"cargo":"ALCALDIA","candidaturaId":%d}]}
                """.formatted(presidencia, alcaldia);
    }

    ResultActions votar(String cui, String cuerpo) throws Exception {
        return mockMvc.perform(post(VOTOS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo)
                .with(ciudadano(cui)));
    }

    ResultActions consultar(String ruta, RequestPostProcessor quien) throws Exception {
        return mockMvc.perform(get(ruta).with(quien));
    }

    /** Adelanta el cierre programado, no el estado. */
    void terminarJornada() {
        jdbc.update("update adminelectoral.election set voting_end = now() - interval '1 second'");
    }

    ResultActions cerrar() throws Exception {
        return administrar("/transiciones", "CERRADA");
    }

    ResultActions publicar(String estado) throws Exception {
        return administrar("/resultados/publicaciones", estado);
    }

    private ResultActions administrar(String ruta, String estado) throws Exception {
        return mockMvc.perform(post(ELECCION + ruta)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"" + estado + "\"}")
                .with(administrador()));
    }

    String estadoDeLaEleccion() {
        return jdbc.queryForObject("select status from adminelectoral.election", String.class);
    }

    static RequestPostProcessor ciudadano(String cui) {
        return jwt()
                .jwt(token -> token.subject(cui.substring(10)).claim("cui", cui))
                .authorities(new SimpleGrantedAuthority("ROLE_CIUDADANO"));
    }

    static RequestPostProcessor administrador() {
        return jwt()
                .jwt(token -> token.subject("2"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR_ELECTORAL"));
    }

    static void error(ResultActions respuesta, int http, String codigo) throws Exception {
        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    long contar(String origen) {
        return jdbc.queryForObject("select count(*) from " + origen, Long.class);
    }
}

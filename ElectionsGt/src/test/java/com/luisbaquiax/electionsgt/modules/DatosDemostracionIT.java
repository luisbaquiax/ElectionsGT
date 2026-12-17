package com.luisbaquiax.electionsgt.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Comprueba que los datos del perfil demo cumplen las cantidades y reglas del enunciado. */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DatosDemostracionIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void cumpleLasCantidadesMinimas() {
        assertThat(contar("adminelectoral.party where status = 'APROBADO'"))
                .isGreaterThanOrEqualTo(3);
        assertThat(contar("(select distinct department_code from adminelectoral.polling_center) d"))
                .isGreaterThanOrEqualTo(2);
        assertThat(contar("(select distinct municipality_code from adminelectoral.polling_center) m"))
                .isGreaterThanOrEqualTo(3);
        assertThat(contar("adminelectoral.polling_center")).isGreaterThanOrEqualTo(6);
        assertThat(contar("adminelectoral.polling_table")).isGreaterThanOrEqualTo(12);
        assertThat(contar("users.app_user where role = 'CIUDADANO'"))
                .isGreaterThanOrEqualTo(50);
        assertThat(contar("adminelectoral.voter_registration")).isGreaterThanOrEqualTo(50);
        assertThat(contar("voting.ballot")).isGreaterThanOrEqualTo(30);
    }

    @ParameterizedTest
    @CsvSource({"PENDIENTE", "OBSERVADO", "RECHAZADO"})
    void incluyeSolicitudesSinAprobar(String estado) {
        assertThat(contar("adminelectoral.party where status = '" + estado + "'")).isPositive();
        assertThat(contar("adminelectoral.candidacy where status = '" + estado + "'")).isPositive();
    }

    @Test
    void laEleccionEstaAbiertaYEnHorario() {
        assertThat(contar("""
                adminelectoral.election
                where status = 'ABIERTA' and now() between voting_start and voting_end
                """)).isEqualTo(1);
    }

    @Test
    void cadaMunicipioConCentrosTieneAlcaldiaAprobada() {
        assertThat(contar("""
                adminelectoral.polling_center pc
                where not exists (
                    select 1 from adminelectoral.candidacy c
                    where c.election_id = pc.election_id and c.status = 'APROBADO'
                      and c.position = 'ALCALDIA'
                      and c.municipality_code = pc.municipality_code)
                """)).isZero();
    }

    @Test
    void cadaCiudadanoVotaEnUnaMesaDeSuMunicipio() {
        assertThat(contar("""
                adminelectoral.voter_registration v
                join adminelectoral.polling_table t on t.id = v.table_id
                join adminelectoral.polling_center pc on pc.id = t.center_id
                where pc.municipality_code <> v.municipality_code
                """)).isZero();
        assertThat(contar("""
                adminelectoral.polling_table t
                where t.occupied <> (
                    select count(*) from adminelectoral.voter_registration v
                    where v.table_id = t.id)
                """)).isZero();
    }

    @Test
    void ningunRepresentanteEsCandidatoDeSuPartido() {
        assertThat(contar("""
                adminelectoral.candidacy c
                join adminelectoral.party p on p.id = c.party_id
                where c.citizen_cui = p.representative_cui or p.status <> 'APROBADO'
                """)).isZero();
    }

    @Test
    void lasCandidaturasAprobadasSeConsultanConSuNombre() throws Exception {
        mockMvc.perform(get("/api/elecciones/EG-2027/candidaturas?cargo=PRESIDENCIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.contenido[0].nombre").isNotEmpty())
                .andExpect(jsonPath("$.contenido[0].cui").doesNotExist());
    }

    @Test
    void elHistorialTerminaEnElEstadoActual() {
        assertThat(contar("""
                (select distinct on (party_id, candidacy_id) party_id, candidacy_id, new_status
                 from adminelectoral.review_history
                 order by party_id, candidacy_id, acted_at desc) h
                left join adminelectoral.party p on p.id = h.party_id
                left join adminelectoral.candidacy c on c.id = h.candidacy_id
                where h.new_status = coalesce(p.status, c.status)
                """)).isEqualTo(contar("adminelectoral.party") + contar("adminelectoral.candidacy"));
    }

    @Test
    void lasPapeletasCoincidenConLaParticipacionPorMunicipio() {
        assertThat(contar("""
                (select municipality_code, count(*) n from voting.ballot group by 1) b
                full join (
                    select v.municipality_code, count(*) n
                    from voting.participation p
                    join adminelectoral.voter_registration v
                      on v.election_id = p.election_id and v.citizen_cui = p.citizen_cui
                    group by 1) p using (municipality_code)
                where b.n is distinct from p.n
                """)).isZero();
    }

    @Test
    void cadaPapeletaEligeUnaOpcionValidaPorCargo() {
        assertThat(contar("voting.ballot_selection")).isEqualTo(2 * contar("voting.ballot"));
        assertThat(contar("""
                voting.ballot_selection s
                join voting.ballot b on b.id = s.ballot_id
                left join adminelectoral.candidacy c on c.id = s.candidacy_id
                where not s.is_blank
                  and (c.status is distinct from 'APROBADO' or c.position <> s.position
                       or c.municipality_code <> b.municipality_code)
                """)).isZero();
        assertThat(contar("voting.ballot_selection where is_blank")).isPositive();
    }

    @ParameterizedTest
    @CsvSource({
            "admin, admin-demo-2027, ADMINISTRADOR_ELECTORAL",
            "revisor1, revisor-demo-2027, REVISOR_ELECTORAL",
            "revisor2, revisor-demo-2027, REVISOR_ELECTORAL",
            "2884964280101, ciudadano-demo-2027, CIUDADANO"
    })
    void lasCuentasPermitenIniciarSesion(String username, String clave, String rol)
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"%s","contrasena":"%s"}
                                """.formatted(username, clave)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value(rol));
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}

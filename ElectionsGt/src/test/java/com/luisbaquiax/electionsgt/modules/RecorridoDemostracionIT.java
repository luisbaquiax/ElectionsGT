package com.luisbaquiax.electionsgt.modules;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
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

/**
 * Vota, cierra y publica con los datos del perfil demo. Va aparte de
 * {@link DatosDemostracionIT} porque modifica los datos.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class RecorridoDemostracionIT {

    private static final String ELECCION = "/api/elecciones/EG-2027";

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void votarCerrarYPublicar() throws Exception {
        String ciudadano = token("3615917650103", "ciudadano-demo-2027");
        String administrador = token("admin", "admin-demo-2027");
        enviar("/votos", ciudadano, """
                {"selecciones":[{"cargo":"PRESIDENCIA","votoEnBlanco":true},
                                {"cargo":"ALCALDIA","votoEnBlanco":true}]}
                """).andExpect(status().isCreated());
        jdbc.update("update adminelectoral.election set voting_end = now() - interval '1 second'");

        enviar("/transiciones", administrador, "{\"estado\":\"CERRADA\"}")
                .andExpect(status().isOk());
        mockMvc.perform(get(ELECCION + "/resultados/verificacion")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + administrador))
                .andExpect(jsonPath("$.papeletas").value(31))
                .andExpect(jsonPath("$.coincide").value(true));
        for (String estado : new String[] {"PRELIMINAR", "DEFINITIVO"})
            enviar("/resultados/publicaciones", administrador, "{\"estado\":\"" + estado + "\"}")
                    .andExpect(status().isCreated());

        mockMvc.perform(get(ELECCION + "/resultados?nivel=NACIONAL"))
                .andExpect(jsonPath("$.estado").value("DEFINITIVO"))
                .andExpect(jsonPath("$.ambitos.contenido[0].papeletas").value(31));
        assertThat(ambitosQueNoCuadran()).isZero();
    }

    /** Cuenta las papeletas directamente, sin usar el código de la aplicación. */
    private long ambitosQueNoCuadran() {
        return jdbc.queryForObject("""
                select count(*) from (
                    select department_code d, municipality_code m, sum(votes) votos
                    from voting.result_tally
                    group by position, scope_level, department_code, municipality_code) t
                where votos <> (
                    select count(*) from voting.ballot b
                    where (t.d is null or left(b.municipality_code, 2) = t.d)
                      and (t.m is null or b.municipality_code = t.m))
                """, Long.class);
    }

    private ResultActions enviar(String ruta, String token, String cuerpo) throws Exception {
        return mockMvc.perform(post(ELECCION + ruta)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(cuerpo));
    }

    private String token(String usuario, String clave) throws Exception {
        return JsonPath.read(mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"contrasena\":\"%s\"}"
                                .formatted(usuario, clave)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.token");
    }
}

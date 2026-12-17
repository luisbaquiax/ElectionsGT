package com.luisbaquiax.electionsgt.modules.adminelectoral;

import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Agrega a {@link EntornoSolicitudes} una elección PROGRAMADA dentro del plazo. */
abstract class EntornoPadron extends EntornoSolicitudes {

    @BeforeEach
    void programarEleccion() {
        jdbc.update("""
                update adminelectoral.election
                set status = 'PROGRAMADA',
                    party_registration_deadline = now() - interval '2 days',
                    candidacy_registration_deadline = now() - interval '1 day'
                """);
    }

    void mesa(String centro, String codigo, int capacidad) {
        jdbc.update("""
                insert into adminelectoral.polling_table (center_id, code, capacity)
                select id, ?, ? from adminelectoral.polling_center where code = ?
                """, codigo, capacidad, centro);
    }

    void residente(String cui, String municipio, LocalDate nacimiento, boolean habilitado) {
        when(ciudadanos.buscarPorCui(new Cui(cui))).thenReturn(Optional.of(
                new CiudadanoResumen(
                        new Cui(cui),
                        "Ana Lucía",
                        "Pérez",
                        nacimiento,
                        municipio.substring(0, 2),
                        municipio,
                        habilitado)));
    }

    ResultActions empadronar(String cui) throws Exception {
        return mockMvc.perform(post(ELECCION + "/empadronamiento").with(ciudadano(cui)));
    }

    long ocupados() {
        return jdbc.queryForObject(
                "select sum(occupied) from adminelectoral.polling_table", Long.class);
    }
}

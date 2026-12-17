package com.luisbaquiax.electionsgt.modules.adminelectoral;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Más solicitudes simultáneas que lugares: decide la base de datos. */
class ConcurrenciaPadronIT extends EntornoPadron {

    @RepeatedTest(10)
    void nuncaExcedeLaCapacidadDeLasMesas() throws Exception {
        mesa("C-1", "M-1", 2);
        mesa("C-1", "M-2", 3);
        List<String> solicitantes = IntStream.range(0, 20)
                .mapToObj(n -> "30000000%02d101".formatted(n))
                .toList();
        for (String cui : solicitantes)
            residente(cui, "0101", LocalDate.of(1980, 1, 1), true);

        List<String> errores = empadronarALaVez(solicitantes);

        assertThat(errores).hasSize(15).containsOnly("sin-cupo");
        assertThat(contar("adminelectoral.voter_registration")).isEqualTo(5);
        assertThat(mesasQueNoCuadran()).isZero();
        assertThat(ocupados()).isEqualTo(5);
    }

    @RepeatedTest(10)
    void elMismoCiudadanoOcupaUnSoloLugar() throws Exception {
        mesa("C-1", "M-1", 5);
        mesa("C-1", "M-2", 5);

        soloSeEmpadronaUnaVez();
    }

    @RepeatedTest(10)
    void elMismoCiudadanoPorElUltimoLugarNoRecibeSinCupo() throws Exception {
        mesa("C-1", "M-1", 1);

        soloSeEmpadronaUnaVez();
    }

    private void soloSeEmpadronaUnaVez() throws Exception {
        List<String> errores = empadronarALaVez(Collections.nCopies(4, ANA));

        assertThat(errores).hasSize(3).containsOnly("ya-empadronado");
        assertThat(contar("adminelectoral.voter_registration")).isEqualTo(1);
        assertThat(mesasQueNoCuadran()).isZero();
    }

    private long mesasQueNoCuadran() {
        return contar("""
                adminelectoral.polling_table t
                where t.occupied > t.capacity or t.occupied <> (
                    select count(*) from adminelectoral.voter_registration v
                    where v.table_id = t.id)
                """);
    }

    /** Devuelve los códigos de error de las solicitudes que no se aceptaron. */
    private List<String> empadronarALaVez(List<String> solicitantes) throws Exception {
        CyclicBarrier salida = new CyclicBarrier(solicitantes.size());
        List<String> errores = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(solicitantes.size())) {
            List<Future<MockHttpServletResponse>> respuestas = new ArrayList<>();
            for (String cui : solicitantes)
                respuestas.add(hilos.submit(() -> {
                    salida.await();
                    return empadronar(cui).andReturn().getResponse();
                }));
            for (Future<MockHttpServletResponse> futura : respuestas) {
                MockHttpServletResponse respuesta = futura.get();
                if (respuesta.getStatus() != 201)
                    errores.add(JsonPath.read(respuesta.getContentAsString(), "$.codigo"));
            }
        }
        return errores;
    }
}

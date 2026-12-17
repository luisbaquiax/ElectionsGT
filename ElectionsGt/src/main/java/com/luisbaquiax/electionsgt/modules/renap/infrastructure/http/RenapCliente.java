package com.luisbaquiax.electionsgt.modules.renap.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

/**
 * Envía consultas autenticadas a RENAP y traduce sus fallos a errores propios.
 */
public class RenapCliente {

    private final RestClient cliente;
    private final RenapTokenProvider tokens;
    private final Duration tiempoTotal;

    public RenapCliente(
            RestClient cliente,
            RenapTokenProvider tokens,
            Duration tiempoTotal) {

        this.cliente = cliente;
        this.tokens = tokens;
        this.tiempoTotal = tiempoTotal;
    }

    /**
     * Limita el tiempo conjunto de obtener el token y consultar, no el de cada llamada.
     */
    public <T> T consultar(
            Function<RestClient, RestClient.RequestHeadersSpec<?>> solicitud,
            Class<T> tipo) {

        FutureTask<T> consulta = new FutureTask<>(() -> enviar(solicitud, tipo));
        Thread.ofVirtual().name("renap-consulta").start(consulta);
        try {
            return consulta.get(tiempoTotal.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            consulta.cancel(true);
            throw tiempoAgotado(ex);
        } catch (InterruptedException ex) {
            consulta.cancel(true);
            Thread.currentThread().interrupt();
            throw noDisponible(null, ex);
        } catch (ExecutionException ex) {
            throw traducir(ex.getCause());
        }
    }

    private <T> T enviar(
            Function<RestClient, RestClient.RequestHeadersSpec<?>> solicitud,
            Class<T> tipo) throws InterruptedException {

        String token = tokens.obtener();
        return solicitud.apply(cliente)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(tipo);
    }

    private ExternalServiceException traducir(Throwable causa) {
        if (causa instanceof RestClientResponseException respuesta) {
            if (respuesta.getStatusCode().isSameCodeAs(HttpStatus.UNAUTHORIZED))
                tokens.descartar();
            return noDisponible(reintentarDespues(respuesta), causa);
        }
        for (Throwable actual = causa; actual != null; actual = actual.getCause()) {
            if (actual instanceof HttpTimeoutException)
                return tiempoAgotado(causa);
        }
        return noDisponible(null, causa);
    }

    private static Duration reintentarDespues(RestClientResponseException respuesta) {
        HttpHeaders cabeceras = respuesta.getResponseHeaders();
        String valor = cabeceras == null ? null : cabeceras.getFirst(HttpHeaders.RETRY_AFTER);
        return valor != null && valor.matches("\\d{1,6}")
                ? Duration.ofSeconds(Long.parseLong(valor))
                : null;
    }

    private static ExternalServiceException noDisponible(Duration espera, Throwable causa) {
        return new ExternalServiceException(
                "renap-no-disponible",
                "El registro de ciudadanos no está disponible. Intente de nuevo más tarde.",
                espera,
                causa);
    }

    static ExternalServiceException respuestaInvalida() {
        return new ExternalServiceException(
                "renap-respuesta-invalida",
                "El registro de ciudadanos devolvió una respuesta inesperada.",
                null,
                null);
    }

    private static ExternalServiceTimeoutException tiempoAgotado(Throwable causa) {
        return new ExternalServiceTimeoutException(
                "renap-tiempo-agotado",
                "El registro de ciudadanos no respondió a tiempo. Intente de nuevo más tarde.",
                causa);
    }
}

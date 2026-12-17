package com.luisbaquiax.electionsgt.modules.renap.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Consulta ciudadanos en RENAP y traduce sus fallos a errores propios. */
public class RenapCiudadanoAdapter implements ICiudadanoLookup {

    private static final HttpMethod QUERY = HttpMethod.valueOf("QUERY");

    private final RestClient cliente;
    private final RenapTokenProvider tokens;
    private final Duration tiempoTotal;

    public RenapCiudadanoAdapter(
            RestClient cliente,
            RenapTokenProvider tokens,
            Duration tiempoTotal) {

        this.cliente = cliente;
        this.tokens = tokens;
        this.tiempoTotal = tiempoTotal;
    }

    /** Limita el tiempo conjunto de obtener el token y consultar, no el de cada llamada. */
    @Override
    public Optional<CiudadanoResumen> buscarPorCui(Cui cui) {
        FutureTask<CitizenPage> consulta = new FutureTask<>(() -> consultar(cui));
        Thread.ofVirtual().name("renap-consulta").start(consulta);
        try {
            CitizenPage pagina = consulta.get(tiempoTotal.toMillis(), TimeUnit.MILLISECONDS);
            return interpretar(cui, pagina);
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

    /** Usa QUERY para que el CUI viaje en el cuerpo y no quede en URL ni logs de acceso. */
    private CitizenPage consultar(Cui cui) throws InterruptedException {
        String token = tokens.obtener();
        return cliente.method(QUERY)
                .uri("/v1/citizens")
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(new CitizenSearchRequest(cui.valor(), 0, 1))
                .retrieve()
                .body(CitizenPage.class);
    }

    private static Optional<CiudadanoResumen> interpretar(Cui cui, CitizenPage pagina) {
        if (pagina == null || pagina.content() == null)
            throw respuestaInvalida();

        List<CitizenPage.Citizen> ciudadanos = pagina.content();
        if (ciudadanos.isEmpty())
            return Optional.empty();

        CitizenPage.Citizen ciudadano = ciudadanos.getFirst();
        if (ciudadano == null || !ciudadano.completo() || !ciudadano.cui().equals(cui.valor()))
            throw respuestaInvalida();

        return Optional.of(new CiudadanoResumen(
                cui,
                ciudadano.firstNames(),
                ciudadano.lastNames(),
                ciudadano.birthDate(),
                ciudadano.departmentCode(),
                ciudadano.municipalityCode(),
                ciudadano.enabled()));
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

    private static ExternalServiceException respuestaInvalida() {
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

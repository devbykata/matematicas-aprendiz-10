package co.sena.adso.combos.client;

import co.sena.adso.combos.dto.ErrorResponse;
import co.sena.adso.combos.dto.InversaResponse;
import co.sena.adso.combos.dto.MatrizRequest;
import co.sena.adso.combos.exception.SimuladorException;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;

import java.util.concurrent.*;

@Component
public class MatricesClient {

    private final RestClient restClient;

    private final ExecutorService executor =
            new ThreadPoolExecutor(
                    4, 4, 0L, TimeUnit.MILLISECONDS,
                    new ArrayBlockingQueue<>(16)
            );

    public MatricesClient(
            RestClient.Builder builder,
            @Value("${proveedor.url}") String proveedorUrl) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(2000);

        this.restClient = builder
                .baseUrl(proveedorUrl)
                .requestFactory(factory)
                .build();
    }

    public InversaResponse obtenerInversa(MatrizRequest request) {

        Future<InversaResponse> tarea;

        try {
            tarea = executor.submit(() -> llamarProveedor(request));
        } catch (RejectedExecutionException e) {
            throw proveedorNoDisponible();
        }

        try {
            return tarea.get(2, TimeUnit.SECONDS);

        } catch (TimeoutException e) {
            throw proveedorNoDisponible();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw proveedorNoDisponible();

        } catch (ExecutionException e) {

            if (e.getCause() instanceof SimuladorException error) {
                throw error;
            }

            throw proveedorNoDisponible();

        } finally {
            tarea.cancel(true);
        }
    }

    private InversaResponse llamarProveedor(MatrizRequest request) {

        try {
            return restClient.post()
                    .uri("/api/matrices/inversa")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(InversaResponse.class);

        } catch (HttpClientErrorException.BadRequest e) {

            String mensaje = "El proveedor rechazo los datos.";

            try {
                ErrorResponse error =
                        e.getResponseBodyAs(ErrorResponse.class);

                if (error != null && error.mensaje() != null) {
                    mensaje = error.mensaje();
                }
            } catch (RuntimeException ignorado) {
                // Se conserva el mensaje alternativo.
            }

            throw new SimuladorException(
                    "DATOS_RECHAZADOS",
                    mensaje,
                    HttpStatus.UNPROCESSABLE_ENTITY
            );

        } catch (RestClientException e) {
            throw proveedorNoDisponible();
        }
    }

    private SimuladorException proveedorNoDisponible() {
        return new SimuladorException(
                "PROVEEDOR_NO_DISPONIBLE",
                "El servicio de matematicas no respondio.",
                HttpStatus.SERVICE_UNAVAILABLE
        );
    }

    @PreDestroy
    public void cerrarExecutor() {
        executor.shutdownNow();
    }
}
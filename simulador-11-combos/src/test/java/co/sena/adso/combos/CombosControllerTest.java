package co.sena.adso.combos;

import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CombosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final AtomicInteger llamadas =
            new AtomicInteger();

    private static volatile int estado;
    private static volatile long demora;
    private static volatile String respuesta;
    private static volatile String solicitudRecibida;

    private static final ExecutorService executor =
            Executors.newCachedThreadPool();

    private static final HttpServer proveedor =
            crearProveedor();

    private static final String SOLICITUD = """
            {
                "coeficientes": [[2,1],[1,3]],
                "resultados": [7000,8500]
            }
            """;

    private static HttpServer crearProveedor() {

        try {
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress("127.0.0.1", 0), 0);

            servidor.createContext(
                    "/api/matrices/inversa", exchange -> {

                        try {
                            llamadas.incrementAndGet();

                            solicitudRecibida = new String(
                                    exchange.getRequestBody().readAllBytes(),
                                    StandardCharsets.UTF_8
                            );

                            int codigo = estado;
                            String cuerpo = respuesta;
                            long espera = demora;

                            if (espera > 0) {
                                Thread.sleep(espera);
                            }

                            byte[] datos = cuerpo.getBytes(
                                    StandardCharsets.UTF_8);

                            exchange.getResponseHeaders().set(
                                    "Content-Type", "application/json");

                            exchange.sendResponseHeaders(
                                    codigo, datos.length);

                            exchange.getResponseBody().write(datos);

                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } finally {
                            exchange.close();
                        }
                    });

            servidor.setExecutor(executor);
            servidor.start();

            return servidor;

        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void configurarProveedor(
            DynamicPropertyRegistry registry) {

        registry.add("proveedor.url",
                () -> "http://127.0.0.1:"
                        + proveedor.getAddress().getPort());
    }

    @BeforeEach
    void preparar() {

        llamadas.set(0);
        estado = 200;
        demora = 0;
        solicitudRecibida = null;

        respuesta = """
                {
                    "inversa": [
                        [0.6000,-0.2000],
                        [-0.2000,0.4000]
                    ]
                }
                """;
    }

    @AfterAll
    static void cerrarProveedor() {
        proveedor.stop(0);
        executor.shutdownNow();
    }

    @Test
    void simulacionExitosa() throws Exception {

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precioProductoA")
                        .value(2500.00))
                .andExpect(jsonPath("$.precioProductoB")
                        .value(2000.00))
                .andExpect(jsonPath("$.modoTolerante")
                        .doesNotExist());

        assertEquals(1, llamadas.get());

        ObjectMapper mapper = new ObjectMapper();

        assertEquals(
                mapper.readTree("""
                        {"matriz":[[2,1],[1,3]]}
                        """),
                mapper.readTree(solicitudRecibida)
        );
    }

    @Test
    void solicitudInvalidaSinLlamarProveedor()
            throws Exception {

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "coeficientes":[[2,1],[1,3]],
                            "resultados":[7000]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("SOLICITUD_INVALIDA"));

        assertEquals(0, llamadas.get());
    }

    @Test
    void datosRechazados() throws Exception {

        estado = 400;

        respuesta = """
                {
                    "codigo":"MATRIZ_SINGULAR",
                    "mensaje":"La matriz no tiene inversa."
                }
                """;

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "coeficientes":[[1,2],[2,4]],
                            "resultados":[7000,8500]
                        }
                        """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_RECHAZADOS"))
                .andExpect(jsonPath("$.mensaje")
                        .value("La matriz no tiene inversa."));

        assertEquals(1, llamadas.get());
    }

    @Test
    void proveedorError500() throws Exception {

        estado = 500;
        respuesta = "{}";

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo")
                        .value("PROVEEDOR_NO_DISPONIBLE"));
    }

    @Test
    void proveedorLento() {

        demora = 3500;

        assertTimeout(Duration.ofSeconds(3), () -> {

            mockMvc.perform(post("/api/simulador/combos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(SOLICITUD))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.codigo")
                            .value("PROVEEDOR_NO_DISPONIBLE"));
        });
    }

    @Test
    void tipoDeDatoIncorrecto() throws Exception {

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "coeficientes":[[2,1],[1,3]],
                            "resultados":["7000",8500]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("SOLICITUD_INVALIDA"));

        assertEquals(0, llamadas.get());
    }

    @Test
    void redondeoCorrecto() throws Exception {

        mockMvc.perform(post("/api/simulador/combos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "coeficientes":[[2,1],[1,3]],
                            "resultados":[7000.025,8500]
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precioProductoA")
                        .value(2500.02))
                .andExpect(jsonPath("$.precioProductoB")
                        .value(2000.00));
    }
}
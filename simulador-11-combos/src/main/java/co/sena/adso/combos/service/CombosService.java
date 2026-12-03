package co.sena.adso.combos.service;

import co.sena.adso.combos.client.MatricesClient;
import co.sena.adso.combos.dto.*;
import co.sena.adso.combos.exception.SimuladorException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CombosService {

    private final MatricesClient client;

    public CombosService(MatricesClient client) {
        this.client = client;
    }

    public CombosResponse simular(CombosRequest request) {

        if (request == null
                || request.coeficientes() == null
                || request.resultados() == null
                || request.resultados().size() != 2
                || request.resultados().stream().anyMatch(v -> v == null)
                || request.coeficientes().stream().anyMatch(
                fila -> fila == null
                        || fila.stream().anyMatch(v -> v == null))) {

            throw new SimuladorException(
                    "SOLICITUD_INVALIDA",
                    "Los coeficientes y dos resultados son obligatorios.",
                    HttpStatus.BAD_REQUEST
            );
        }

        InversaResponse respuesta = client.obtenerInversa(
                new MatrizRequest(request.coeficientes())
        );

        if (respuesta == null
                || respuesta.inversa() == null
                || respuesta.inversa().size() != 2
                || respuesta.inversa().stream().anyMatch(
                fila -> fila == null
                        || fila.size() != 2
                        || fila.stream().anyMatch(v -> v == null))) {

            throw new SimuladorException(
                    "PROVEEDOR_NO_DISPONIBLE",
                    "El proveedor devolvio una respuesta incorrecta.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }

        List<List<BigDecimal>> inv = respuesta.inversa();

        BigDecimal r1 = request.resultados().get(0);
        BigDecimal r2 = request.resultados().get(1);

        BigDecimal precioProductoA = inv.get(0).get(0)
                .multiply(r1)
                .add(inv.get(0).get(1).multiply(r2))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal precioProductoB = inv.get(1).get(0)
                .multiply(r1)
                .add(inv.get(1).get(1).multiply(r2))
                .setScale(2, RoundingMode.HALF_UP);

        return new CombosResponse(
                precioProductoA,
                precioProductoB
        );
    }
}
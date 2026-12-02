package co.sena.adso.porcentajes.service;

import co.sena.adso.porcentajes.dto.*;
import co.sena.adso.porcentajes.exception.ReglaNegocioException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PorcentajesService {

    private static final long LIMITE = 10_000_000_000L;

    public IvaResponse calcularIva(IvaRequest request) {

        if (request == null || request.base() == null
                || request.tarifa() == null) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "La base y la tarifa son obligatorias."
            );
        }

        long base = request.base();
        long tarifa = request.tarifa();

        if (base < 0 || base > LIMITE) {
            throw new ReglaNegocioException(
                    "FUERA_DE_RANGO",
                    "La base esta fuera del rango permitido."
            );
        }

        if (tarifa != 0 && tarifa != 5 && tarifa != 19) {
            throw new ReglaNegocioException(
                    "TARIFA_INVALIDA",
                    "La tarifa debe ser 0, 5 o 19."
            );
        }

        long iva = BigDecimal.valueOf(base)
                .multiply(BigDecimal.valueOf(tarifa))
                .divide(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        long total = base + iva;

        return new IvaResponse(iva, total);
    }

    public DescuentoResponse calcularDescuento(
            DescuentoRequest request) {

        if (request == null || request.precio() == null
                || request.porcentaje() == null) {
            throw new ReglaNegocioException(
                    "SOLICITUD_INVALIDA",
                    "El precio y el porcentaje son obligatorios."
            );
        }

        long precio = request.precio();
        BigDecimal porcentaje = request.porcentaje();

        if (precio < 0 || precio > LIMITE
                || porcentaje.compareTo(BigDecimal.ZERO) < 0
                || porcentaje.compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new ReglaNegocioException(
                    "FUERA_DE_RANGO",
                    "El precio o porcentaje esta fuera del rango permitido."
            );
        }

        long descuento = BigDecimal.valueOf(precio)
                .multiply(porcentaje)
                .divide(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        long precioFinal = precio - descuento;

        return new DescuentoResponse(descuento, precioFinal);
    }
}
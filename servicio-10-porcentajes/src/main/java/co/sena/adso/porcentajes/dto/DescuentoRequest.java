package co.sena.adso.porcentajes.dto;

import java.math.BigDecimal;

public record DescuentoRequest(
        Long precio,
        BigDecimal porcentaje
) {
}
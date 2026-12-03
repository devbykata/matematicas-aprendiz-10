package co.sena.adso.combos.dto;

import java.math.BigDecimal;

public record CombosResponse(
        BigDecimal precioProductoA,
        BigDecimal precioProductoB
) {
}
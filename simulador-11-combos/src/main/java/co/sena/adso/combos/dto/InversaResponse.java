package co.sena.adso.combos.dto;

import java.math.BigDecimal;
import java.util.List;

public record InversaResponse(
        List<List<BigDecimal>> inversa
) {
}
package co.sena.adso.combos.dto;

import java.math.BigDecimal;
import java.util.List;

public record CombosRequest(
        List<List<BigDecimal>> coeficientes,
        List<BigDecimal> resultados
) {
}
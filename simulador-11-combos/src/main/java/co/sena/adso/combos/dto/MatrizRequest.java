package co.sena.adso.combos.dto;

import java.math.BigDecimal;
import java.util.List;

public record MatrizRequest(
        List<List<BigDecimal>> matriz
) {
}
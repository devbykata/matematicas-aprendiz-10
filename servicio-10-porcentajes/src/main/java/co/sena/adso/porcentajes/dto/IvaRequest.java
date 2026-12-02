package co.sena.adso.porcentajes.dto;

public record IvaRequest(
        Long base,
        Long tarifa
) {
}
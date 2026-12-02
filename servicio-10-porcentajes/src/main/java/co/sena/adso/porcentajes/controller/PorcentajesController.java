package co.sena.adso.porcentajes.controller;

import co.sena.adso.porcentajes.dto.*;
import co.sena.adso.porcentajes.service.PorcentajesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/porcentajes")
public class PorcentajesController {

    private final PorcentajesService service;

    public PorcentajesController(PorcentajesService service) {
        this.service = service;
    }

    @PostMapping("/iva")
    public ResponseEntity<IvaResponse> iva(
            @RequestBody IvaRequest request) {

        return ResponseEntity.ok(
                service.calcularIva(request)
        );
    }

    @PostMapping("/descuento")
    public ResponseEntity<DescuentoResponse> descuento(
            @RequestBody DescuentoRequest request) {

        return ResponseEntity.ok(
                service.calcularDescuento(request)
        );
    }
}
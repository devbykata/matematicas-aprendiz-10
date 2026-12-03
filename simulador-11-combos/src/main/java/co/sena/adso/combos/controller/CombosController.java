package co.sena.adso.combos.controller;

import co.sena.adso.combos.dto.CombosRequest;
import co.sena.adso.combos.dto.CombosResponse;
import co.sena.adso.combos.service.CombosService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulador")
public class CombosController {

    private final CombosService service;

    public CombosController(CombosService service) {
        this.service = service;
    }

    @PostMapping("/combos")
    public ResponseEntity<CombosResponse> simular(
            @RequestBody CombosRequest request) {

        return ResponseEntity.ok(
                service.simular(request)
        );
    }
}
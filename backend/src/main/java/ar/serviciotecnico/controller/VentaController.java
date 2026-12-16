package ar.serviciotecnico.controller;

import ar.serviciotecnico.dto.CrearVentaRequest;
import ar.serviciotecnico.dto.VentaResponse;
import ar.serviciotecnico.service.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @GetMapping
    public List<VentaResponse> listar() {
        return ventaService.listarTodas();
    }

    @PostMapping
    public ResponseEntity<VentaResponse> crear(@Valid @RequestBody CrearVentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarVenta(request));
    }
}

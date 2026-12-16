package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.Pago;
import ar.serviciotecnico.dto.RegistrarPagoRequest;
import ar.serviciotecnico.repository.PagoRepository;
import ar.serviciotecnico.service.OrdenReparacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final OrdenReparacionService ordenService;
    private final PagoRepository pagoRepository;

    @PostMapping
    public ResponseEntity<Pago> registrar(@Valid @RequestBody RegistrarPagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenService.registrarPago(request));
    }

    @GetMapping("/orden/{ordenId}")
    public List<Pago> listarPorOrden(@PathVariable Long ordenId) {
        return pagoRepository.findByOrdenIdOrderByFechaPagoDesc(ordenId);
    }
}

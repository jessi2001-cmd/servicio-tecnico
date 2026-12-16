package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.OrdenReparacion;
import ar.serviciotecnico.domain.entity.Pago;
import ar.serviciotecnico.dto.*;
import ar.serviciotecnico.repository.OrdenReparacionRepository;
import ar.serviciotecnico.repository.PagoRepository;
import ar.serviciotecnico.service.OrdenReparacionService;
import ar.serviciotecnico.service.PdfComprobanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenReparacionController {

    private final OrdenReparacionService ordenService;
    private final OrdenReparacionRepository ordenRepository;
    private final PagoRepository pagoRepository;
    private final PdfComprobanteService pdfService;

    @GetMapping
    public List<OrdenResponse> listar() {
        return ordenService.listarTodas();
    }

    @GetMapping("/{id}")
    public OrdenResponse obtener(@PathVariable Long id) {
        return ordenService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<OrdenResponse> crear(@Valid @RequestBody CrearOrdenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenService.crear(request));
    }

    @PatchMapping("/{id}/diagnostico")
    public OrdenResponse actualizarDiagnostico(
            @PathVariable Long id,
            @RequestBody ActualizarDiagnosticoRequest request) {
        return ordenService.actualizarDiagnostico(id, request);
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarComprobantePdf(@PathVariable Long id) {
        OrdenReparacion orden = ordenRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada: " + id));
        List<Pago> pagos = pagoRepository.findByOrdenIdOrderByFechaPagoDesc(id);
        byte[] pdfBytes = pdfService.generarPdfOrden(orden, pagos);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.inline()
                .filename("comprobante-" + orden.getNumeroOrden() + ".pdf")
                .build());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

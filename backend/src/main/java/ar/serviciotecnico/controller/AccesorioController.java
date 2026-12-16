package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.Accesorio;
import ar.serviciotecnico.repository.AccesorioRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accesorios")
@RequiredArgsConstructor
public class AccesorioController {

    private final AccesorioRepository accesorioRepository;

    @GetMapping
    public List<Accesorio> listarActivos() {
        return accesorioRepository.findByActivoTrue();
    }

    @PostMapping
    public ResponseEntity<Accesorio> crear(@Valid @RequestBody Accesorio accesorio) {
        accesorio.setId(null);
        if (accesorio.getActivo() == null) accesorio.setActivo(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(accesorioRepository.save(accesorio));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Accesorio> ajustarStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        return accesorioRepository.findById(id).map(acc -> {
            acc.setStockActual(acc.getStockActual() + cantidad);
            return ResponseEntity.ok(accesorioRepository.save(acc));
        }).orElse(ResponseEntity.notFound().build());
    }
}

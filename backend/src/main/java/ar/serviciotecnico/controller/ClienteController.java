package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.Cliente;
import ar.serviciotecnico.repository.ClienteRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteRepository clienteRepository;

    @GetMapping
    public List<Cliente> listar(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return clienteRepository.findByNombreCompletoContainingIgnoreCaseOrDniContaining(q, q);
        }
        return clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtenerPorId(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
        cliente.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteRepository.save(cliente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(@PathVariable Long id, @Valid @RequestBody Cliente datos) {
        return clienteRepository.findById(id).map(existente -> {
            existente.setDni(datos.getDni());
            existente.setNombreCompleto(datos.getNombreCompleto());
            existente.setTelefono(datos.getTelefono());
            existente.setEmail(datos.getEmail());
            existente.setDireccion(datos.getDireccion());
            existente.setNotas(datos.getNotas());
            return ResponseEntity.ok(clienteRepository.save(existente));
        }).orElse(ResponseEntity.notFound().build());
    }
}

package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByDni(String dni);
    List<Cliente> findByNombreCompletoContainingIgnoreCaseOrDniContaining(String nombre, String dni);
}

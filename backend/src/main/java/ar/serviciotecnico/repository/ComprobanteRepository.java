package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findByNumeroComprobante(String numeroComprobante);
}

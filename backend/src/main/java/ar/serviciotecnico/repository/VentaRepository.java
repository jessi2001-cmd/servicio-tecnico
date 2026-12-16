package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    Optional<Venta> findByNumeroVenta(String numeroVenta);
}

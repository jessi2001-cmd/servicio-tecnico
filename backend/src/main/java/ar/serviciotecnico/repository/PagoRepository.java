package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByOrdenIdOrderByFechaPagoDesc(Long ordenId);
    List<Pago> findByVentaIdOrderByFechaPagoDesc(Long ventaId);
    List<Pago> findByFechaPagoBetweenOrderByFechaPagoDesc(LocalDateTime inicio, LocalDateTime fin);
}

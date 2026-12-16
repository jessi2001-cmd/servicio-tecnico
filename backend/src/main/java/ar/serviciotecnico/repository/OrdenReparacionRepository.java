package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.OrdenReparacion;
import ar.serviciotecnico.domain.enums.EstadoOrden;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrdenReparacionRepository extends JpaRepository<OrdenReparacion, Long> {
    Optional<OrdenReparacion> findByNumeroOrden(String numeroOrden);
    List<OrdenReparacion> findByEstadoOrderByFechaIngresoDesc(EstadoOrden estado);
    List<OrdenReparacion> findByClienteIdOrderByFechaIngresoDesc(Long clienteId);
}

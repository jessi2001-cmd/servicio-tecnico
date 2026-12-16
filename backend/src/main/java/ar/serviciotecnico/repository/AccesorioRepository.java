package ar.serviciotecnico.repository;

import ar.serviciotecnico.domain.entity.Accesorio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccesorioRepository extends JpaRepository<Accesorio, Long> {
    Optional<Accesorio> findByCodigo(String codigo);
    List<Accesorio> findByActivoTrue();
}

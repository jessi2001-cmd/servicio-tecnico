package ar.serviciotecnico.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record CajaResumenResponse(
        LocalDate fecha,
        BigDecimal totalIngresos,
        BigDecimal totalDevoluciones,
        BigDecimal totalNeto,
        Map<String, BigDecimal> porMetodo,
        List<MovimientoCaja> movimientos
) {
    public record MovimientoCaja(
            Long id,
            LocalDateTime fechaPago,
            String tipoPago,
            String metodoPago,
            BigDecimal monto,
            String referencia,
            String origen
    ) {}
}

package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.enums.MetodoPago;
import ar.serviciotecnico.domain.enums.TipoPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RegistrarPagoRequest(
    Long ordenId,
    Long ventaId,
    @NotNull Long usuarioId,
    @NotNull TipoPago tipoPago,
    @NotNull MetodoPago metodoPago,
    @NotNull @Positive BigDecimal monto,
    String referenciaComprobante,
    String observaciones
) {}

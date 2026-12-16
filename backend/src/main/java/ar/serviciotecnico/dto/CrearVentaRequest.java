package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.enums.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record CrearVentaRequest(
    Long clienteId,
    @NotNull Long usuarioId,
    BigDecimal descuento,
    @NotNull MetodoPago metodoPago,
    String referenciaComprobante,
    @NotEmpty @Valid List<VentaItemRequest> items
) {}

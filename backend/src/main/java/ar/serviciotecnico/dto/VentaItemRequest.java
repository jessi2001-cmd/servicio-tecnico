package ar.serviciotecnico.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VentaItemRequest(
    @NotNull Long accesorioId,
    @NotNull @Positive Integer cantidad
) {}

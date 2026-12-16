package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.entity.Venta;
import ar.serviciotecnico.domain.enums.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
    Long id,
    String numeroVenta,
    String clienteNombre,
    String vendedorNombre,
    LocalDateTime fechaVenta,
    BigDecimal subtotal,
    BigDecimal descuento,
    BigDecimal total,
    EstadoVenta estado,
    List<ItemDetalle> items
) {
    public record ItemDetalle(
        Long accesorioId,
        String codigo,
        String nombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
    ) {}

    public static VentaResponse fromEntity(Venta v) {
        List<ItemDetalle> detalles = v.getItems().stream()
            .map(i -> new ItemDetalle(
                i.getAccesorio().getId(),
                i.getAccesorio().getCodigo(),
                i.getAccesorio().getNombre(),
                i.getCantidad(),
                i.getPrecioUnitario(),
                i.getSubtotal()
            )).toList();

        return new VentaResponse(
            v.getId(),
            v.getNumeroVenta(),
            v.getCliente() != null ? v.getCliente().getNombreCompleto() : "Consumidor Final",
            v.getUsuario().getNombre(),
            v.getFechaVenta(),
            v.getSubtotal(),
            v.getDescuento(),
            v.getTotal(),
            v.getEstado(),
            detalles
        );
    }
}

package ar.serviciotecnico.service;

import ar.serviciotecnico.domain.entity.*;
import ar.serviciotecnico.domain.enums.EstadoVenta;
import ar.serviciotecnico.domain.enums.TipoPago;
import ar.serviciotecnico.dto.*;
import ar.serviciotecnico.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final AccesorioRepository accesorioRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public List<VentaResponse> listarTodas() {
        return ventaRepository.findAll().stream()
                .map(VentaResponse::fromEntity)
                .toList();
    }

    @Transactional
    public VentaResponse registrarVenta(CrearVentaRequest req) {
        Usuario usuario = usuarioRepository.findById(req.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Cliente cliente = req.clienteId() != null
                ? clienteRepository.findById(req.clienteId()).orElse(null)
                : null;

        String numeroVenta = "VTA-" + Year.now().getValue() + "-" +
                UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Venta venta = Venta.builder()
                .numeroVenta(numeroVenta)
                .cliente(cliente)
                .usuario(usuario)
                .subtotal(BigDecimal.ZERO)
                .descuento(req.descuento() != null ? req.descuento() : BigDecimal.ZERO)
                .total(BigDecimal.ZERO)
                .estado(EstadoVenta.COMPLETADA)
                .build();

        BigDecimal subtotalAcumulado = BigDecimal.ZERO;

        for (VentaItemRequest itemReq : req.items()) {
            Accesorio acc = accesorioRepository.findById(itemReq.accesorioId())
                    .orElseThrow(() -> new IllegalArgumentException("Accesorio no encontrado: " + itemReq.accesorioId()));

            if (acc.getStockActual() < itemReq.cantidad()) {
                throw new IllegalStateException("Stock insuficiente para " + acc.getNombre() +
                        " (disponible: " + acc.getStockActual() + ")");
            }

            acc.setStockActual(acc.getStockActual() - itemReq.cantidad());
            accesorioRepository.save(acc);

            BigDecimal subtotalItem = acc.getPrecioVenta().multiply(BigDecimal.valueOf(itemReq.cantidad()));
            subtotalAcumulado = subtotalAcumulado.add(subtotalItem);

            VentaItem item = VentaItem.builder()
                    .venta(venta)
                    .accesorio(acc)
                    .cantidad(itemReq.cantidad())
                    .precioUnitario(acc.getPrecioVenta())
                    .subtotal(subtotalItem)
                    .build();

            venta.getItems().add(item);
        }

        BigDecimal totalFinal = subtotalAcumulado.subtract(venta.getDescuento()).max(BigDecimal.ZERO);
        venta.setSubtotal(subtotalAcumulado);
        venta.setTotal(totalFinal);

        Venta guardada = ventaRepository.save(venta);

        Pago pago = Pago.builder()
                .venta(guardada)
                .usuario(usuario)
                .tipoPago(TipoPago.TOTAL)
                .metodoPago(req.metodoPago())
                .monto(totalFinal)
                .referenciaComprobante(req.referenciaComprobante())
                .observaciones("Pago venta " + numeroVenta)
                .build();
        pagoRepository.save(pago);

        return VentaResponse.fromEntity(guardada);
    }
}

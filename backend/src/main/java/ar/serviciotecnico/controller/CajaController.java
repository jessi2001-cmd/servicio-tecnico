package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.Pago;
import ar.serviciotecnico.dto.CajaAnualResponse;
import ar.serviciotecnico.dto.CajaAnualResponse.MesResumen;
import ar.serviciotecnico.dto.CajaResumenResponse;
import ar.serviciotecnico.dto.CajaResumenResponse.MovimientoCaja;
import ar.serviciotecnico.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/caja")
@RequiredArgsConstructor
public class CajaController {

    private final PagoRepository pagoRepository;

    private static final String[] MESES = {
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    @GetMapping("/resumen")
    @Transactional(readOnly = true)
    public CajaResumenResponse obtenerResumen(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        LocalDate dia = (fecha != null) ? fecha : LocalDate.now();
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fin = dia.atTime(LocalTime.MAX);

        List<Pago> pagos = pagoRepository.findByFechaPagoBetweenOrderByFechaPagoDesc(inicio, fin);

        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalDevoluciones = BigDecimal.ZERO;

        Map<String, BigDecimal> porMetodo = new LinkedHashMap<>();
        for (String m : List.of("EFECTIVO", "TRANSFERENCIA", "DEBITO", "CREDITO", "QR")) {
            porMetodo.put(m, BigDecimal.ZERO);
        }

        List<MovimientoCaja> movimientos = new ArrayList<>();

        for (Pago p : pagos) {
            String tipo = String.valueOf(p.getTipoPago());
            String metodo = String.valueOf(p.getMetodoPago());
            BigDecimal monto = p.getMonto() != null ? p.getMonto() : BigDecimal.ZERO;
            boolean esDevolucion = "DEVOLUCION".equals(tipo);

            BigDecimal montoConSigno = esDevolucion ? monto.negate() : monto;
            if (esDevolucion) {
                totalDevoluciones = totalDevoluciones.add(monto);
            } else {
                totalIngresos = totalIngresos.add(monto);
            }

            porMetodo.put(metodo, porMetodo.getOrDefault(metodo, BigDecimal.ZERO).add(montoConSigno));

            String origen = "-";
            if (p.getOrden() != null) {
                origen = p.getOrden().getNumeroOrden();
            } else if (p.getVenta() != null) {
                origen = "Venta #" + p.getVenta().getId();
            }

            movimientos.add(new MovimientoCaja(
                    p.getId(),
                    p.getFechaPago(),
                    tipo,
                    metodo,
                    montoConSigno,
                    p.getReferenciaComprobante(),
                    origen
            ));
        }

        BigDecimal totalNeto = totalIngresos.subtract(totalDevoluciones);

        return new CajaResumenResponse(dia, totalIngresos, totalDevoluciones, totalNeto, porMetodo, movimientos);
    }

    @GetMapping("/anual")
    @Transactional(readOnly = true)
    public CajaAnualResponse obtenerResumenAnual(@RequestParam(required = false) Integer anio) {
        int y = (anio != null) ? anio : LocalDate.now().getYear();
        LocalDateTime inicio = LocalDate.of(y, 1, 1).atStartOfDay();
        LocalDateTime fin = LocalDate.of(y, 12, 31).atTime(LocalTime.MAX);

        List<Pago> pagos = pagoRepository.findByFechaPagoBetweenOrderByFechaPagoDesc(inicio, fin);

        BigDecimal[] ingresos = new BigDecimal[12];
        BigDecimal[] devoluciones = new BigDecimal[12];
        int[] cant = new int[12];
        for (int i = 0; i < 12; i++) {
            ingresos[i] = BigDecimal.ZERO;
            devoluciones[i] = BigDecimal.ZERO;
        }

        for (Pago p : pagos) {
            if (p.getFechaPago() == null) continue;
            int idx = p.getFechaPago().getMonthValue() - 1;
            BigDecimal monto = p.getMonto() != null ? p.getMonto() : BigDecimal.ZERO;
            boolean esDevolucion = "DEVOLUCION".equals(String.valueOf(p.getTipoPago()));
            if (esDevolucion) {
                devoluciones[idx] = devoluciones[idx].add(monto);
            } else {
                ingresos[idx] = ingresos[idx].add(monto);
            }
            cant[idx]++;
        }

        BigDecimal totalIngAnio = BigDecimal.ZERO;
        BigDecimal totalDevAnio = BigDecimal.ZERO;
        String mejorMes = "Sin movimientos";
        BigDecimal mejorMonto = BigDecimal.ZERO;

        List<MesResumen> meses = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            BigDecimal neto = ingresos[i].subtract(devoluciones[i]);
            totalIngAnio = totalIngAnio.add(ingresos[i]);
            totalDevAnio = totalDevAnio.add(devoluciones[i]);

            if (neto.compareTo(mejorMonto) > 0) {
                mejorMonto = neto;
                mejorMes = MESES[i];
            }

            meses.add(new MesResumen(i + 1, MESES[i], ingresos[i], devoluciones[i], neto, cant[i]));
        }

        BigDecimal totalNetoAnio = totalIngAnio.subtract(totalDevAnio);
        return new CajaAnualResponse(y, totalIngAnio, totalDevAnio, totalNetoAnio, mejorMes, mejorMonto, meses);
    }
}

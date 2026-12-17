package ar.serviciotecnico.dto;

import java.math.BigDecimal;
import java.util.List;

public record CajaAnualResponse(
        int anio,
        BigDecimal totalIngresosAnio,
        BigDecimal totalDevolucionesAnio,
        BigDecimal totalNetoAnio,
        String mejorMes,
        BigDecimal mejorMesMonto,
        List<MesResumen> meses
) {
    public record MesResumen(
            int numeroMes,
            String nombreMes,
            BigDecimal ingresos,
            BigDecimal devoluciones,
            BigDecimal neto,
            int cantidadMovimientos
    ) {}
}

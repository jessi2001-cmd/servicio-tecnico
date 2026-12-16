package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.enums.EstadoOrden;
import java.math.BigDecimal;

public record ActualizarDiagnosticoRequest(
    String diagnosticoTecnico,
    String trabajoRealizado,
    EstadoOrden estado,
    BigDecimal presupuestoEstimado,
    Boolean presupuestoAceptado,
    BigDecimal costoFinal
) {}

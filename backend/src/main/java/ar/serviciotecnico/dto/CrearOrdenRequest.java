package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.enums.UrgenciaOrden;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearOrdenRequest(
    @NotNull Long clienteId,
    @NotNull Long usuarioReceptorId,
    Long tecnicoAsignadoId,
    @NotBlank String tipoEquipo,
    @NotBlank String marcaModelo,
    String numeroSerie,
    String claveAcceso,
    String accesoriosEntregados,
    @NotBlank String fallaReportada,
    Boolean reparadoPreviamente,
    String detalleReparacionPrevia,
    UrgenciaOrden urgencia,
    BigDecimal presupuestoEstimado,
    LocalDate fechaEntregaEstimada
) {}

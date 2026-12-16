package ar.serviciotecnico.dto;

import ar.serviciotecnico.domain.entity.OrdenReparacion;
import ar.serviciotecnico.domain.enums.EstadoOrden;
import ar.serviciotecnico.domain.enums.UrgenciaOrden;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record OrdenResponse(
    Long id,
    String numeroOrden,
    Long clienteId,
    String clienteNombre,
    String clienteDni,
    String clienteTelefono,
    String receptorNombre,
    String tecnicoNombre,
    String tipoEquipo,
    String marcaModelo,
    String numeroSerie,
    String accesoriosEntregados,
    String fallaReportada,
    Boolean reparadoPreviamente,
    String detalleReparacionPrevia,
    String diagnosticoTecnico,
    String trabajoRealizado,
    UrgenciaOrden urgencia,
    EstadoOrden estado,
    BigDecimal presupuestoEstimado,
    Boolean presupuestoAceptado,
    BigDecimal costoFinal,
    LocalDateTime fechaIngreso,
    LocalDate fechaEntregaEstimada
) {
    public static OrdenResponse fromEntity(OrdenReparacion o) {
        return new OrdenResponse(
            o.getId(),
            o.getNumeroOrden(),
            o.getCliente().getId(),
            o.getCliente().getNombreCompleto(),
            o.getCliente().getDni(),
            o.getCliente().getTelefono(),
            o.getUsuarioReceptor().getNombre(),
            o.getTecnicoAsignado() != null ? o.getTecnicoAsignado().getNombre() : null,
            o.getTipoEquipo(),
            o.getMarcaModelo(),
            o.getNumeroSerie(),
            o.getAccesoriosEntregados(),
            o.getFallaReportada(),
            o.getReparadoPreviamente(),
            o.getDetalleReparacionPrevia(),
            o.getDiagnosticoTecnico(),
            o.getTrabajoRealizado(),
            o.getUrgencia(),
            o.getEstado(),
            o.getPresupuestoEstimado(),
            o.getPresupuestoAceptado(),
            o.getCostoFinal(),
            o.getFechaIngreso(),
            o.getFechaEntregaEstimada()
        );
    }
}

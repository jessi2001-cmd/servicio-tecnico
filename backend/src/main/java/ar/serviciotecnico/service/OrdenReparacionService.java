package ar.serviciotecnico.service;

import ar.serviciotecnico.domain.entity.*;
import ar.serviciotecnico.domain.enums.EstadoOrden;
import ar.serviciotecnico.domain.enums.UrgenciaOrden;
import ar.serviciotecnico.dto.*;
import ar.serviciotecnico.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrdenReparacionService {

    private final OrdenReparacionRepository ordenRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarTodas() {
        return ordenRepository.findAll().stream()
                .map(OrdenResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorId(Long id) {
        return ordenRepository.findById(id)
                .map(OrdenResponse::fromEntity)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada: " + id));
    }

    @Transactional
    public OrdenResponse crear(CrearOrdenRequest req) {
        Cliente cliente = clienteRepository.findById(req.clienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        Usuario receptor = usuarioRepository.findById(req.usuarioReceptorId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario receptor no encontrado"));
        Usuario tecnico = req.tecnicoAsignadoId() != null
                ? usuarioRepository.findById(req.tecnicoAsignadoId()).orElse(null)
                : null;

        String numeroOrden = "ORD-" + Year.now().getValue() + "-" +
                UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        OrdenReparacion orden = OrdenReparacion.builder()
                .numeroOrden(numeroOrden)
                .cliente(cliente)
                .usuarioReceptor(receptor)
                .tecnicoAsignado(tecnico)
                .tipoEquipo(req.tipoEquipo())
                .marcaModelo(req.marcaModelo())
                .numeroSerie(req.numeroSerie())
                .claveAcceso(req.claveAcceso())
                .accesoriosEntregados(req.accesoriosEntregados())
                .fallaReportada(req.fallaReportada())
                .reparadoPreviamente(Boolean.TRUE.equals(req.reparadoPreviamente()))
                .detalleReparacionPrevia(req.detalleReparacionPrevia())
                .urgencia(req.urgencia() != null ? req.urgencia() : UrgenciaOrden.NORMAL)
                .estado(EstadoOrden.INGRESADO)
                .presupuestoEstimado(req.presupuestoEstimado())
                .presupuestoAceptado(false)
                .costoFinal(BigDecimal.ZERO)
                .fechaEntregaEstimada(req.fechaEntregaEstimada())
                .build();

        return OrdenResponse.fromEntity(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenResponse actualizarDiagnostico(Long id, ActualizarDiagnosticoRequest req) {
        OrdenReparacion orden = ordenRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada"));

        if (req.diagnosticoTecnico() != null) orden.setDiagnosticoTecnico(req.diagnosticoTecnico());
        if (req.trabajoRealizado() != null) orden.setTrabajoRealizado(req.trabajoRealizado());
        if (req.presupuestoEstimado() != null) orden.setPresupuestoEstimado(req.presupuestoEstimado());
        if (req.presupuestoAceptado() != null) orden.setPresupuestoAceptado(req.presupuestoAceptado());
        if (req.costoFinal() != null) orden.setCostoFinal(req.costoFinal());
        if (req.estado() != null) {
            orden.setEstado(req.estado());
            if (req.estado() == EstadoOrden.ENTREGADO) {
                orden.setFechaEntregaReal(LocalDateTime.now());
            }
        }

        return OrdenResponse.fromEntity(ordenRepository.save(orden));
    }

    @Transactional
    public Pago registrarPago(RegistrarPagoRequest req) {
        Usuario usuario = usuarioRepository.findById(req.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        OrdenReparacion orden = req.ordenId() != null
                ? ordenRepository.findById(req.ordenId())
                    .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada"))
                : null;

        Pago pago = Pago.builder()
                .orden(orden)
                .usuario(usuario)
                .tipoPago(req.tipoPago())
                .metodoPago(req.metodoPago())
                .monto(req.monto())
                .referenciaComprobante(req.referenciaComprobante())
                .observaciones(req.observaciones())
                .build();

        return pagoRepository.save(pago);
    }
}

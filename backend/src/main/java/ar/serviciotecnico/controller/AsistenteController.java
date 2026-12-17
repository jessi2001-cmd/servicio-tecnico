package ar.serviciotecnico.controller;

import ar.serviciotecnico.domain.entity.Accesorio;
import ar.serviciotecnico.domain.entity.OrdenReparacion;
import ar.serviciotecnico.domain.enums.EstadoOrden;
import ar.serviciotecnico.domain.enums.UrgenciaOrden;
import ar.serviciotecnico.dto.AlertaResponse;
import ar.serviciotecnico.repository.AccesorioRepository;
import ar.serviciotecnico.repository.OrdenReparacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/asistente")
@RequiredArgsConstructor
public class AsistenteController {

    private final OrdenReparacionRepository ordenRepository;
    private final AccesorioRepository accesorioRepository;

    @GetMapping("/alertas")
    @Transactional(readOnly = true)
    public AlertaResponse obtenerAlertas() {
        List<String> admin = new ArrayList<>();
        List<String> tecnico = new ArrayList<>();
        List<String> recepcion = new ArrayList<>();

        LocalDateTime ahora = LocalDateTime.now();
        LocalDate hoy = LocalDate.now();

        for (Accesorio a : accesorioRepository.findByActivoTrue()) {
            if (a.getStockActual() <= a.getStockMinimo()) {
                admin.add("Stock bajo: " + a.getNombre() + " (" + a.getCodigo() + ") - quedan " + a.getStockActual() + " u.");
            }
        }

        for (OrdenReparacion o : ordenRepository.findAll()) {
            String ref = o.getNumeroOrden() + " (" + o.getCliente().getNombreCompleto() + " - " + o.getMarcaModelo() + ")";

            if (o.getEstado() == EstadoOrden.PRESUPUESTO_RECHAZADO) {
                admin.add("Presupuesto rechazado pendiente de retiro/revisión: " + ref);
                recepcion.add("Coordinar retiro sin reparar: " + ref);
            }
            if (o.getEstado() == EstadoOrden.ESPERANDO_APROBACION && o.getFechaIngreso() != null
                    && o.getFechaIngreso().isBefore(ahora.minusHours(48))) {
                recepcion.add("Re-contactar por aprobación de presupuesto (>48hs): " + ref);
            }
            if (o.getEstado() == EstadoOrden.LISTO_ENTREGA) {
                recepcion.add("Equipo listo para avisar por WhatsApp y retirar: " + ref);
            }
            if (o.getEstado() == EstadoOrden.INGRESADO && o.getFechaIngreso() != null
                    && o.getFechaIngreso().isBefore(ahora.minusHours(24))) {
                tecnico.add("Sin diagnóstico hace >24hs: " + ref);
            }
            if ((o.getUrgencia() == UrgenciaOrden.URGENTE || o.getUrgencia() == UrgenciaOrden.CRITICA)
                    && o.getEstado() != EstadoOrden.ENTREGADO && o.getEstado() != EstadoOrden.CANCELADO) {
                tecnico.add("Prioridad " + o.getUrgencia() + ": " + ref);
            }
            if (o.getFechaEntregaEstimada() != null && o.getFechaEntregaEstimada().isBefore(hoy)
                    && o.getEstado() != EstadoOrden.ENTREGADO && o.getEstado() != EstadoOrden.CANCELADO) {
                tecnico.add("Fecha estimada vencida (" + o.getFechaEntregaEstimada() + "): " + ref);
            }
        }

        return new AlertaResponse(admin, tecnico, recepcion);
    }
}

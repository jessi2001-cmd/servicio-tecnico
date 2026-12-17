package ar.serviciotecnico.service;

import ar.serviciotecnico.domain.entity.OrdenReparacion;
import ar.serviciotecnico.domain.entity.Pago;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfComprobanteService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generarPdfOrden(OrdenReparacion orden, List<Pago> pagos) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(30, 64, 175));
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
            Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);

            Paragraph header = new Paragraph("COMPROBANTE DE SERVICIO TÉCNICO", titleFont);
            header.setAlignment(Element.ALIGN_CENTER);
            document.add(header);

            Paragraph ordenInfo = new Paragraph(
                "Orden N°: " + orden.getNumeroOrden() +
                "  |  Estado: " + orden.getEstado() +
                "  |  Urgencia: " + orden.getUrgencia(),
                labelFont
            );
            ordenInfo.setAlignment(Element.ALIGN_CENTER);
            ordenInfo.setSpacingAfter(12);
            document.add(ordenInfo);

            document.add(new Paragraph("1. DATOS DEL CLIENTE", subTitleFont));
            PdfPTable tablaCliente = new PdfPTable(2);
            tablaCliente.setWidthPercentage(100);
            tablaCliente.setSpacingBefore(4);
            tablaCliente.setSpacingAfter(10);
            agregarCelda(tablaCliente, "Cliente: " + orden.getCliente().getNombreCompleto(), textFont);
            agregarCelda(tablaCliente, "DNI: " + orden.getCliente().getDni(), textFont);
            agregarCelda(tablaCliente, "Teléfono: " + orden.getCliente().getTelefono(), textFont);
            agregarCelda(tablaCliente, "Recibido por: " + orden.getUsuarioReceptor().getNombre(), textFont);
            document.add(tablaCliente);

            document.add(new Paragraph("2. EQUIPO Y DIAGNÓSTICO", subTitleFont));
            PdfPTable tablaEquipo = new PdfPTable(1);
            tablaEquipo.setWidthPercentage(100);
            tablaEquipo.setSpacingBefore(4);
            tablaEquipo.setSpacingAfter(10);
            agregarCelda(tablaEquipo, "Equipo: " + orden.getTipoEquipo() + " - " + orden.getMarcaModelo() +
                (orden.getNumeroSerie() != null ? " (S/N: " + orden.getNumeroSerie() + ")" : ""), textFont);
            agregarCelda(tablaEquipo, "Accesorios entregados: " +
                (orden.getAccesoriosEntregados() != null ? orden.getAccesoriosEntregados() : "Ninguno"), textFont);
            agregarCelda(tablaEquipo, "Reparado previamente por terceros: " +
                (Boolean.TRUE.equals(orden.getReparadoPreviamente())
                    ? "SÍ (" + (orden.getDetalleReparacionPrevia() != null ? orden.getDetalleReparacionPrevia() : "Sin detalle") + ")"
                    : "NO"), textFont);
            agregarCelda(tablaEquipo, "Falla reportada: " + orden.getFallaReportada(), textFont);
            agregarCelda(tablaEquipo, "Diagnóstico técnico: " +
                (orden.getDiagnosticoTecnico() != null ? orden.getDiagnosticoTecnico() : "Pendiente de revisión"), textFont);
            agregarCelda(tablaEquipo, "Trabajo realizado: " +
                (orden.getTrabajoRealizado() != null ? orden.getTrabajoRealizado() : "-"), textFont);
            document.add(tablaEquipo);

            document.add(new Paragraph("3. PRESUPUESTO Y PAGOS REGISTRADOS", subTitleFont));
            BigDecimal presupuesto = orden.getCostoFinal() != null && orden.getCostoFinal().compareTo(BigDecimal.ZERO) > 0
                ? orden.getCostoFinal()
                : (orden.getPresupuestoEstimado() != null ? orden.getPresupuestoEstimado() : BigDecimal.ZERO);

            BigDecimal totalPagado = pagos.stream()
                .map(p -> "DEVOLUCION".equals(String.valueOf(p.getTipoPago())) ? p.getMonto().negate() : p.getMonto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal saldoPendiente = presupuesto.subtract(totalPagado).max(BigDecimal.ZERO);

            PdfPTable tablaPagos = new PdfPTable(3);
            tablaPagos.setWidthPercentage(100);
            tablaPagos.setSpacingBefore(4);
            tablaPagos.setSpacingAfter(10);
            agregarCelda(tablaPagos, "Presupuesto / Total: $" + presupuesto, labelFont);
            agregarCelda(tablaPagos, "Total Abonado / Seña: $" + totalPagado, labelFont);
            agregarCelda(tablaPagos, "Saldo Pendiente: $" + saldoPendiente, labelFont);

            for (Pago p : pagos) {
                agregarCelda(tablaPagos, p.getTipoPago() + " (" + p.getMetodoPago() + ")", textFont);
                agregarCelda(tablaPagos, ("DEVOLUCION".equals(String.valueOf(p.getTipoPago())) ? "Monto: -$" : "Monto: $") + p.getMonto(), textFont);
                agregarCelda(tablaPagos, p.getFechaPago() != null ? p.getFechaPago().format(FMT) : "", textFont);
            }
            document.add(tablaPagos);

            Paragraph pie = new Paragraph(
                "Documento generado automáticamente por Sistema de Servicio Técnico. Conserve este comprobante para el retiro del equipo.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY)
            );
            pie.setSpacingBefore(15);
            document.add(pie);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF de la orden", e);
        }
    }

    private void agregarCelda(PdfPTable table, String texto, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setPadding(6);
        cell.setBorderColor(Color.LIGHT_GRAY);
        table.addCell(cell);
    }
}

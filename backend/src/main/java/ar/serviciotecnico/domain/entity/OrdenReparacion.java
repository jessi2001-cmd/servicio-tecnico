package ar.serviciotecnico.domain.entity;

import ar.serviciotecnico.domain.enums.EstadoOrden;
import ar.serviciotecnico.domain.enums.UrgenciaOrden;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordenes_reparacion")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrdenReparacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_orden", nullable = false, unique = true, length = 30)
    private String numeroOrden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_receptor_id", nullable = false)
    private Usuario usuarioReceptor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_asignado_id")
    private Usuario tecnicoAsignado;

    @Column(name = "tipo_equipo", nullable = false, length = 80)
    private String tipoEquipo;

    @Column(name = "marca_modelo", nullable = false, length = 120)
    private String marcaModelo;

    @Column(name = "numero_serie", length = 100)
    private String numeroSerie;

    @Column(name = "clave_acceso", length = 100)
    private String claveAcceso;

    @Column(name = "accesorios_entregados")
    private String accesoriosEntregados;

    @Column(name = "falla_reportada", nullable = false, columnDefinition = "TEXT")
    private String fallaReportada;

    @Builder.Default
    @Column(name = "reparado_previamente", nullable = false)
    private Boolean reparadoPreviamente = false;

    @Column(name = "detalle_reparacion_previa")
    private String detalleReparacionPrevia;

    @Column(name = "diagnostico_tecnico", columnDefinition = "TEXT")
    private String diagnosticoTecnico;

    @Column(name = "trabajo_realizado", columnDefinition = "TEXT")
    private String trabajoRealizado;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgenciaOrden urgencia = UrgenciaOrden.NORMAL;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrden estado = EstadoOrden.INGRESADO;

    @Column(name = "presupuesto_estimado", precision = 12, scale = 2)
    private BigDecimal presupuestoEstimado;

    @Builder.Default
    @Column(name = "presupuesto_aceptado", nullable = false)
    private Boolean presupuestoAceptado = false;

    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Builder.Default
    @Column(name = "costo_revision", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoRevision = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "costo_final", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoFinal = BigDecimal.ZERO;

    @Column(name = "fecha_ingreso", insertable = false, updatable = false)
    private LocalDateTime fechaIngreso;

    @Column(name = "fecha_entrega_estimada")
    private LocalDate fechaEntregaEstimada;

    @Column(name = "fecha_entrega_real")
    private LocalDateTime fechaEntregaReal;
}

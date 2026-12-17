ALTER TABLE ordenes_reparacion
    MODIFY COLUMN estado ENUM(
        'INGRESADO',
        'EN_DIAGNOSTICO',
        'ESPERANDO_APROBACION',
        'PRESUPUESTO_RECHAZADO',
        'EN_REPARACION',
        'LISTO_ENTREGA',
        'ENTREGADO',
        'CANCELADO'
    ) NOT NULL DEFAULT 'INGRESADO',
    ADD COLUMN motivo_rechazo VARCHAR(255) NULL AFTER presupuesto_aceptado,
    ADD COLUMN costo_revision DECIMAL(12, 2) NOT NULL DEFAULT 0.00 AFTER motivo_rechazo;

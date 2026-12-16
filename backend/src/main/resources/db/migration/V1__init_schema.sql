CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol ENUM('ADMIN', 'TECNICO', 'RECEPCION') NOT NULL DEFAULT 'TECNICO',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE clientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(20) NOT NULL UNIQUE,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(50) NOT NULL,
    email VARCHAR(150),
    direccion VARCHAR(255),
    notas TEXT,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE accesorios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    categoria VARCHAR(80),
    descripcion TEXT,
    precio_costo DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    precio_venta DECIMAL(12, 2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 2,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE ordenes_reparacion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_orden VARCHAR(30) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL,
    usuario_receptor_id BIGINT NOT NULL,
    tecnico_asignado_id BIGINT,
    tipo_equipo VARCHAR(80) NOT NULL,
    marca_modelo VARCHAR(120) NOT NULL,
    numero_serie VARCHAR(100),
    clave_acceso VARCHAR(100),
    accesorios_entregados VARCHAR(255),
    falla_reportada TEXT NOT NULL,
    reparado_previamente BOOLEAN NOT NULL DEFAULT FALSE,
    detalle_reparacion_previa VARCHAR(255),
    diagnostico_tecnico TEXT,
    trabajo_realizado TEXT,
    urgencia ENUM('NORMAL', 'URGENTE', 'CRITICA') NOT NULL DEFAULT 'NORMAL',
    estado ENUM('INGRESADO', 'EN_DIAGNOSTICO', 'ESPERANDO_APROBACION', 'EN_REPARACION', 'LISTO_ENTREGA', 'ENTREGADO', 'CANCELADO') NOT NULL DEFAULT 'INGRESADO',
    presupuesto_estimado DECIMAL(12, 2),
    presupuesto_aceptado BOOLEAN NOT NULL DEFAULT FALSE,
    costo_final DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    fecha_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega_estimada DATE,
    fecha_entrega_real DATETIME,
    CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_orden_receptor FOREIGN KEY (usuario_receptor_id) REFERENCES usuarios(id),
    CONSTRAINT fk_orden_tecnico FOREIGN KEY (tecnico_asignado_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE ventas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_venta VARCHAR(30) NOT NULL UNIQUE,
    cliente_id BIGINT,
    usuario_id BIGINT NOT NULL,
    fecha_venta DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(12, 2) NOT NULL,
    descuento DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total DECIMAL(12, 2) NOT NULL,
    estado ENUM('COMPLETADA', 'PENDIENTE_PAGO', 'ANULADA') NOT NULL DEFAULT 'COMPLETADA',
    CONSTRAINT fk_venta_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_venta_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE venta_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    venta_id BIGINT NOT NULL,
    accesorio_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12, 2) NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_item_venta FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_accesorio FOREIGN KEY (accesorio_id) REFERENCES accesorios(id)
) ENGINE=InnoDB;

CREATE TABLE pagos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    orden_id BIGINT,
    venta_id BIGINT,
    usuario_id BIGINT NOT NULL,
    tipo_pago ENUM('SENA', 'SALDO', 'TOTAL', 'DEVOLUCION') NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'TRANSFERENCIA', 'TARJETA_DEBITO', 'TARJETA_CREDITO', 'QR') NOT NULL,
    monto DECIMAL(12, 2) NOT NULL,
    referencia_comprobante VARCHAR(100),
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones VARCHAR(255),
    CONSTRAINT fk_pago_orden FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id),
    CONSTRAINT fk_pago_venta FOREIGN KEY (venta_id) REFERENCES ventas(id),
    CONSTRAINT fk_pago_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;

CREATE TABLE comprobantes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_comprobante VARCHAR(30) NOT NULL UNIQUE,
    tipo ENUM('TICKET_INGRESO', 'PRESUPUESTO_DIAGNOSTICO', 'RECIBO_PAGO', 'FACTURA_VENTA') NOT NULL,
    orden_id BIGINT,
    venta_id BIGINT,
    pago_id BIGINT,
    ruta_pdf VARCHAR(255),
    emitido_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comp_orden FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id),
    CONSTRAINT fk_comp_venta FOREIGN KEY (venta_id) REFERENCES ventas(id),
    CONSTRAINT fk_comp_pago FOREIGN KEY (pago_id) REFERENCES pagos(id)
) ENGINE=InnoDB;
